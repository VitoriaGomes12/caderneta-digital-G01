'use strict';

const API_INTERVENIENTES = '/api/intervenientes';
const $ = (id) => document.getElementById(id);
let contadorLinhas = 0;

function mostrarMensagem(texto, tipo = 'info') {
  const caixa = $('mensagem');
  caixa.className = `alert alert-${tipo}`;
  caixa.textContent = texto;
  caixa.hidden = false;
}

async function pedir(url, opcoes = {}) {
  const resposta = await fetch(url, {
    ...opcoes,
    headers: { 'Content-Type': 'application/json', ...opcoes.headers }
  });
  const tipo = resposta.headers.get('content-type') || '';
  const dados = tipo.includes('application/json') ? await resposta.json() : null;
  if (!resposta.ok) {
    const erro = new Error(dados?.erro || `Não foi possível concluir a operação (HTTP ${resposta.status}).`);
    erro.status = resposta.status;
    throw erro;
  }
  return dados;
}

function limparErro(campo) {
  campo.classList.remove('is-invalid');
  campo.removeAttribute('aria-invalid');
  const erro = campo.parentElement.querySelector('.invalid-feedback');
  if (erro) erro.textContent = '';
}

function marcarErro(campo, mensagem) {
  campo.classList.add('is-invalid');
  campo.setAttribute('aria-invalid', 'true');
  const erro = campo.parentElement.querySelector('.invalid-feedback');
  if (erro) erro.textContent = mensagem;
}

function adicionarLinha() {
  const numero = ++contadorLinhas;
  const bloco = document.createElement('fieldset');
  bloco.className = 'border rounded p-3';
  bloco.dataset.linha = String(numero);

  const legenda = document.createElement('legend');
  legenda.className = 'float-none w-auto px-2 fs-6 fw-semibold';
  legenda.textContent = `Pessoa ${numero}`;
  bloco.appendChild(legenda);

  const grelha = document.createElement('div');
  grelha.className = 'row g-3';

  const nomeCol = document.createElement('div');
  nomeCol.className = 'col-12 col-md-5';
  const nomeLabel = document.createElement('label');
  nomeLabel.className = 'form-label'; nomeLabel.htmlFor = `nome-${numero}`; nomeLabel.textContent = 'Nome *';
  const nome = document.createElement('input');
  nome.type = 'text'; nome.id = `nome-${numero}`; nome.maxLength = 150; nome.required = true;
  nome.className = 'form-control'; nome.autocomplete = 'name';
  const nomeErro = document.createElement('div'); nomeErro.className = 'invalid-feedback';
  nomeCol.append(nomeLabel, nome, nomeErro);

  const tipoCol = document.createElement('div'); tipoCol.className = 'col-12 col-md-3';
  const tipoLabel = document.createElement('label'); tipoLabel.className = 'form-label';
  tipoLabel.htmlFor = `tipo-${numero}`; tipoLabel.textContent = 'Tipo *';
  const tipo = document.createElement('select'); tipo.id = `tipo-${numero}`; tipo.required = true; tipo.className = 'form-select';
  const vazio = document.createElement('option'); vazio.value = ''; vazio.textContent = 'Seleccione...';
  tipo.appendChild(vazio);
  for (const valor of ['testemunha', 'professor', 'funcionário']) {
    const opcao = document.createElement('option'); opcao.value = valor;
    opcao.textContent = valor.charAt(0).toLocaleUpperCase('pt') + valor.slice(1);
    tipo.appendChild(opcao);
  }
  const tipoErro = document.createElement('div'); tipoErro.className = 'invalid-feedback';
  tipoCol.append(tipoLabel, tipo, tipoErro);

  const obsCol = document.createElement('div'); obsCol.className = 'col-12 col-md-3';
  const obsLabel = document.createElement('label'); obsLabel.className = 'form-label';
  obsLabel.htmlFor = `observacao-${numero}`; obsLabel.textContent = 'Observação (opcional)';
  const observacao = document.createElement('textarea'); observacao.id = `observacao-${numero}`;
  observacao.maxLength = 1000; observacao.rows = 2; observacao.className = 'form-control';
  obsCol.append(obsLabel, observacao);

  const accaoCol = document.createElement('div'); accaoCol.className = 'col-12 col-md-1 d-flex align-items-end';
  const remover = document.createElement('button'); remover.type = 'button';
  remover.className = 'btn btn-outline-danger w-100'; remover.textContent = 'Remover';
  remover.setAttribute('aria-label', `Remover pessoa ${numero}`);
  remover.addEventListener('click', () => {
    bloco.remove();
    if (!$('linhas-intervenientes').children.length) adicionarLinha();
  });
  accaoCol.appendChild(remover);

  grelha.append(nomeCol, tipoCol, obsCol, accaoCol);
  bloco.appendChild(grelha);
  $('linhas-intervenientes').appendChild(bloco);
  nome.focus();
}

function obterOcorrenciaId() {
  const campo = $('ocorrenciaId');
  limparErro(campo);
  const id = Number(campo.value);
  if (!Number.isInteger(id) || id <= 0) {
    marcarErro(campo, 'Introduza um número de ocorrência válido.');
    campo.focus();
    return null;
  }
  return id;
}

async function carregarIntervenientes() {
  const ocorrenciaId = obterOcorrenciaId();
  if (ocorrenciaId === null) return;
  try {
    const lista = await pedir(`${API_INTERVENIENTES}?ocorrenciaId=${encodeURIComponent(ocorrenciaId)}`);
    const ul = $('lista-intervenientes');
    ul.replaceChildren();
    if (!Array.isArray(lista) || lista.length === 0) {
      const vazio = document.createElement('li'); vazio.className = 'list-group-item text-body-secondary';
      vazio.textContent = 'Esta ocorrência ainda não tem intervenientes.'; ul.appendChild(vazio);
    } else {
      for (const pessoa of lista) {
        const item = document.createElement('li'); item.className = 'list-group-item d-flex flex-column flex-sm-row justify-content-between gap-2';
        const texto = document.createElement('div');
        const nome = document.createElement('strong'); nome.textContent = pessoa.nome || '';
        const detalhe = document.createElement('div'); detalhe.className = 'small text-body-secondary';
        detalhe.textContent = `${pessoa.tipo || ''}${pessoa.observacao ? ` — ${pessoa.observacao}` : ''}`;
        texto.append(nome, detalhe);
        const botao = document.createElement('button'); botao.type = 'button'; botao.className = 'btn btn-sm btn-outline-danger align-self-start';
        botao.textContent = 'Remover'; botao.setAttribute('aria-label', `Remover ${pessoa.nome || 'interveniente'}`);
        botao.addEventListener('click', () => removerInterveniente(pessoa.id));
        item.append(texto, botao); ul.appendChild(item);
      }
    }
    mostrarMensagem('Lista de intervenientes actualizada.', 'success');
  } catch (erro) { mostrarMensagem(erro.message, 'danger'); }
}

async function removerInterveniente(id) {
  if (!confirm('Pretende remover este interveniente?')) return;
  try {
    await pedir(`${API_INTERVENIENTES}/${encodeURIComponent(id)}`, { method: 'DELETE' });
    await carregarIntervenientes();
    mostrarMensagem('Interveniente removido.', 'success');
  } catch (erro) { mostrarMensagem(erro.message, 'danger'); }
}

async function guardarIntervenientes(evento) {
  evento.preventDefault();
  const ocorrenciaId = obterOcorrenciaId();
  if (ocorrenciaId === null) return;
  const blocos = [...$('linhas-intervenientes').querySelectorAll('fieldset')];
  let primeiroCampoComErro = null;
  const registos = [];
  for (const bloco of blocos) {
    const nome = bloco.querySelector('input');
    const tipo = bloco.querySelector('select');
    const observacao = bloco.querySelector('textarea');
    limparErro(nome); limparErro(tipo);
    let valido = true;
    if (!nome.value.trim()) { marcarErro(nome, 'Introduza o nome desta pessoa.'); valido = false; primeiroCampoComErro ||= nome; }
    if (!tipo.value) { marcarErro(tipo, 'Seleccione testemunha, professor ou funcionário.'); valido = false; primeiroCampoComErro ||= tipo; }
    if (valido) registos.push({ ocorrenciaId, nome: nome.value.trim(), tipo: tipo.value, observacao: observacao.value.trim() || null });
  }
  if (primeiroCampoComErro) { primeiroCampoComErro.focus(); return; }
  if (registos.length === 0) { mostrarMensagem('Adicione pelo menos uma pessoa antes de guardar.', 'warning'); return; }

  const botao = $('btn-guardar'); botao.disabled = true;
  try {
    for (const registo of registos) {
      await pedir(API_INTERVENIENTES, { method: 'POST', body: JSON.stringify(registo) });
    }
    $('linhas-intervenientes').replaceChildren(); adicionarLinha();
    await carregarIntervenientes();
    mostrarMensagem(`${registos.length} interveniente(s) registado(s).`, 'success');
  } catch (erro) {
    mostrarMensagem(erro.message, 'danger');
  } finally { botao.disabled = false; }
}

$('btn-adicionar').addEventListener('click', adicionarLinha);
$('btn-carregar').addEventListener('click', carregarIntervenientes);
$('form-intervenientes').addEventListener('submit', guardarIntervenientes);
adicionarLinha();
