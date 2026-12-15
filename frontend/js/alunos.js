'use strict';

/* Gestão de alunos: lista, pesquisa, filtro, criação, edição e desactivação.
 * API esperada: GET/POST /api/alunos; PUT/DELETE /api/alunos/{id}; GET /api/turmas.
 * A associação turmaId é enviada no corpo quando uma turma é seleccionada.
 * Se o backend usar outro contrato, ajustar apenas montarCorpoAluno() e normalizarAluno().
 */
const URL_ALUNOS = '/api/alunos';
const URL_TURMAS = '/api/turmas';
const CAMPOS = ['nome', 'numeroProcesso', 'dataNascimento', 'contacto', 'turmaId'];
let alunos = [];
let turmas = new Map();
let editarId = null;
let temporizadorMensagem = null;
const $ = (id) => document.getElementById(id);

async function pedir(metodo, url, corpo) {
  let resposta;
  try {
    resposta = await fetch(url, {
      method: metodo,
      headers: corpo ? { 'Content-Type': 'application/json', 'Accept': 'application/json' } : { 'Accept': 'application/json' },
      body: corpo ? JSON.stringify(corpo) : undefined
    });
  } catch (_) {
    throw new Error('Não foi possível contactar o servidor. Verifique a ligação e tente novamente.');
  }
  if (resposta.status === 204) return null;
  let dados = null;
  try { dados = await resposta.json(); } catch (_) { /* resposta sem JSON */ }
  if (!resposta.ok) {
    const mensagemServidor = dados && (dados.erro || dados.mensagem || dados.message);
    const erro = new Error(mensagemServidor || mensagemHttp(resposta.status));
    erro.status = resposta.status;
    erro.dados = dados;
    throw erro;
  }
  return dados;
}

function mensagemHttp(status) {
  if (status === 400 || status === 422) return 'Alguns dados não foram aceites. Verifique os campos assinalados e corrija-os.';
  if (status === 404) return 'O registo ou recurso solicitado já não existe. Actualize a página e tente novamente.';
  if (status === 409) return 'Já existe um aluno com esse número de processo. Introduza um número diferente.';
  if (status === 401) return 'A sua sessão terminou. Inicie sessão novamente.';
  if (status === 403) return 'Não tem permissão para realizar esta operação. Contacte o administrador.';
  return 'O servidor não conseguiu concluir a operação. Tente novamente; se o problema persistir, contacte o suporte.';
}

function anunciar(texto) {
  $('mensagem').textContent = texto;
  $('mensagem').hidden = false;
  clearTimeout(temporizadorMensagem);
  temporizadorMensagem = setTimeout(() => { $('mensagem').hidden = true; }, 7000);
}
function mostrarErroGeral(texto) {
  $('erro-geral').textContent = texto;
  $('erro-geral').hidden = false;
}
function limparErroGeral() { $('erro-geral').hidden = true; $('erro-geral').textContent = ''; }
function normalizar(v) {
  return String(v ?? '').toLocaleLowerCase('pt').normalize('NFD').replace(/[\u0300-\u036f]/g, '');
}
function formatarData(iso) {
  const partes = String(iso ?? '').slice(0, 10).split('-');
  return partes.length === 3 ? `${partes[2]}/${partes[1]}/${partes[0]}` : (iso || '—');
}
function hojeISO() {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;
}

// Normaliza respostas que possam vir com nomes de propriedades alternativos.
function normalizarAluno(a) {
  const associacao = a.turmaId ?? a.turma_id ?? a.turma?.id ?? a.turma?.turmaId ?? null;
  return {
    ...a,
    id: a.id,
    nome: a.nome ?? a.nomeCompleto ?? a.nome_completo ?? '',
    numeroProcesso: a.numeroProcesso ?? a.numero_processo ?? a.numeroMatricula ?? a.numero_matricula ?? '',
    dataNascimento: String(a.dataNascimento ?? a.data_nascimento ?? '').slice(0, 10),
    contacto: a.contacto ?? a.telefone ?? '',
    turmaId: associacao == null ? null : Number(associacao),
    turmaNome: a.turmaNome ?? a.turma_nome ?? a.turma?.nome ?? null
  };
}

async function carregarTurmas() {
  const selectForm = $('turmaId');
  const selectFiltro = $('filtro-turma');
  try {
    const resposta = await pedir('GET', URL_TURMAS);
    const lista = Array.isArray(resposta) ? resposta : (resposta?.dados ?? resposta?.turmas ?? []);
    turmas.clear();
    for (const t of lista) {
      const id = t.id ?? t.turmaId;
      const nome = t.nome ?? t.designacao ?? `Turma ${id}`;
      if (id == null) continue;
      turmas.set(Number(id), nome);
      const op = document.createElement('option');
      op.value = String(id); op.textContent = nome;
      selectForm.appendChild(op);
      const opFiltro = op.cloneNode(true);
      selectFiltro.appendChild(opFiltro);
    }
  } catch (_) {
    $('aviso-turmas').hidden = false;
    selectFiltro.disabled = true;
  }
}

async function carregarAlunos() {
  try {
    const resposta = await pedir('GET', URL_ALUNOS);
    const lista = Array.isArray(resposta) ? resposta : (resposta?.dados ?? resposta?.alunos ?? []);
    alunos = lista.map(normalizarAluno).filter(a => a.ativo !== false && a.ativo !== 0 && a.estado !== 'Inativo');
    limparErroGeral();
    desenharTabela();
  } catch (e) {
    alunos = [];
    desenharTabela();
    mostrarErroGeral(e.message);
  }
}

function botaoAcao(texto, classe, rotulo, callback) {
  const b = document.createElement('button');
  b.type = 'button'; b.className = `btn btn-sm ${classe}`;
  b.textContent = texto; b.setAttribute('aria-label', rotulo);
  b.addEventListener('click', callback);
  return b;
}
/**
 * Plano B: desenha as linhas da tabela quando "window.TabelaReutilizavel.renderizar"
 * não existe (o tabela.js actual só oferece criarTabela, que traz a sua própria
 * pesquisa e filtros). Cada coluna é { valor: fn } (texto) ou { render: fn } (elemento).
 * Quando o D oferecer "renderizar", esta função deixa de ser usada.
 */
function renderizarCorpoLocal({ corpo, colunas, linhas, mensagemVazia }) {
  corpo.replaceChildren();
  // Rótulos das colunas (vêm do <thead>) para o CSS de cartões no telemóvel (data-label).
  const rotulos = [...(corpo.closest('table')?.querySelectorAll('thead th') ?? [])]
    .map(th => th.textContent.trim());
  if (linhas.length === 0) {
    const tr = document.createElement('tr');
    const td = document.createElement('td');
    td.colSpan = colunas.length;
    td.textContent = mensagemVazia;
    tr.appendChild(td);
    corpo.appendChild(tr);
    return;
  }
  for (const linha of linhas) {
    const tr = document.createElement('tr');
    colunas.forEach((coluna, i) => {
      const td = document.createElement('td');
      if (coluna.classe) td.className = coluna.classe;
      if (rotulos[i]) td.setAttribute('data-label', rotulos[i]);
      if (coluna.render) td.appendChild(coluna.render(linha));
      else td.textContent = coluna.valor(linha);   // textContent: nunca innerHTML
      tr.appendChild(td);
    });
    corpo.appendChild(tr);
  }
}

function desenharTabela() {
  const termo = normalizar($('pesquisa').value.trim());
  const turmaEscolhida = $('filtro-turma').value;
  const filtrados = alunos.filter(a => {
    const correspondeTexto = normalizar(a.nome).includes(termo) || normalizar(a.numeroProcesso).includes(termo);
    const correspondeTurma = !turmaEscolhida || String(a.turmaId ?? '') === turmaEscolhida;
    return correspondeTexto && correspondeTurma;
  });
  const colunas = [
    { valor: a => a.numeroProcesso },
    { valor: a => a.nome },
    { valor: a => formatarData(a.dataNascimento) },
    { valor: a => a.contacto || '—' },
    { valor: a => a.turmaNome || (a.turmaId == null ? '—' : turmas.get(a.turmaId) || `Turma ${a.turmaId}`) },
    { classe: 'text-nowrap', render: a => {
      const grupo = document.createElement('div'); grupo.className = 'd-flex flex-wrap gap-2';
      grupo.appendChild(botaoAcao('Editar', 'btn-outline-primary', `Editar aluno ${a.nome}`, () => abrirFormulario(a)));
      grupo.appendChild(botaoAcao('Apagar', 'btn-outline-danger', `Desactivar aluno ${a.nome}`, () => apagarAluno(a)));
      return grupo;
    }}
  ];
  const mensagem = alunos.length === 0 ? 'Ainda não há alunos activos registados.' : 'Nenhum aluno corresponde aos critérios de pesquisa e filtro.';
  // Usa a tabela reutilizável se ela oferecer "renderizar"; senão, o plano B local.
  const renderizar = window.TabelaReutilizavel?.renderizar ?? renderizarCorpoLocal;
  renderizar({ corpo: $('corpo-tabela'), colunas, linhas: filtrados, mensagemVazia: mensagem });
  $('contador-resultados').textContent = `${filtrados.length} aluno(s) encontrado(s).`;
}

function limparErrosCampos() {
  for (const campo of CAMPOS) {
    $(campo).classList.remove('is-invalid');
    $(campo).removeAttribute('aria-invalid');
    const erro = $('erro-' + campo);
    if (erro) erro.textContent = '';
  }
  $('erro-form').hidden = true; $('erro-form').textContent = '';
}
function erroNoCampo(campo, texto) {
  $(campo).classList.add('is-invalid');
  $(campo).setAttribute('aria-invalid', 'true');
  $('erro-' + campo).textContent = texto;
}
function abrirFormulario(aluno = null) {
  limparErrosCampos(); limparErroGeral();
  editarId = aluno ? aluno.id : null;
  $('titulo-form').textContent = aluno ? 'Editar aluno' : 'Novo aluno';
  $('btn-guardar').textContent = aluno ? 'Guardar alterações' : 'Guardar';
  $('nome').value = aluno?.nome ?? '';
  $('numeroProcesso').value = aluno?.numeroProcesso ?? '';
  $('dataNascimento').value = aluno?.dataNascimento ?? '';
  $('contacto').value = aluno?.contacto ?? '';
  $('turmaId').value = aluno?.turmaId == null ? '' : String(aluno.turmaId);
  $('painel-form').hidden = false;
  $('painel-form').scrollIntoView({ block: 'nearest', behavior: 'smooth' });
  $('nome').focus();
}
function fecharFormulario() {
  $('painel-form').hidden = true; editarId = null;
  $('form-aluno').reset(); limparErrosCampos(); $('btn-novo').focus();
}
function validar() {
  limparErrosCampos(); let primeiroErro = null;
  const falha = (campo, mensagem) => { erroNoCampo(campo, mensagem); primeiroErro ??= campo; };
  const nome = $('nome').value.trim();
  const numero = $('numeroProcesso').value.trim();
  const data = $('dataNascimento').value;
  const contacto = $('contacto').value.trim();
  if (!nome) falha('nome', 'Introduza o nome completo do aluno.');
  else if (nome.length > 150) falha('nome', 'Reduza o nome para, no máximo, 150 caracteres.');
  if (!numero) falha('numeroProcesso', 'Introduza o número de processo do aluno.');
  else if (numero.length > 20) falha('numeroProcesso', 'O número deve ter até 20 caracteres. Remova os caracteres excedentes.');
  if (!data) falha('dataNascimento', 'Seleccione a data de nascimento do aluno.');
  else if (data > hojeISO()) falha('dataNascimento', 'Seleccione uma data igual ou anterior à data de hoje.');
  if (contacto.length > 30) falha('contacto', 'Introduza um contacto com até 30 caracteres.');
  const turma = $('turmaId').value;
  if (turma && !turmas.has(Number(turma))) falha('turmaId', 'Seleccione uma turma disponível na lista.');
  if (primeiroErro) $(primeiroErro).focus();
  return primeiroErro === null;
}

// Mantém o contrato usado pelo frontend original: turmaId é opcional.
// Se o backend separar a associação em /api/alunos/{id}/turma, adaptar esta função e guardarAluno.
function montarCorpoAluno() {
  const turma = $('turmaId').value;
  return {
    nome: $('nome').value.trim(),
    numeroProcesso: $('numeroProcesso').value.trim(),
    dataNascimento: $('dataNascimento').value,
    contacto: $('contacto').value.trim() || null,
    turmaId: turma === '' ? null : Number(turma)
  };
}
function mensagemErroFormulario(erro) {
  const texto = normalizar(erro.message);
  if (erro.status === 409 || texto.includes('duplic') || texto.includes('unique')) {
    erroNoCampo('numeroProcesso', 'Este número de processo já está registado. Introduza um número diferente.');
    $('numeroProcesso').focus();
    return;
  }
  if (texto.includes('turma')) {
    erroNoCampo('turmaId', 'A turma não foi aceite. Actualize a lista ou seleccione outra turma.');
    $('turmaId').focus();
    return;
  }
  $('erro-form').textContent = erro.message;
  $('erro-form').hidden = false;
  $('erro-form').focus?.();
}
async function guardarAluno(evento) {
  evento.preventDefault();
  if (!validar()) return;
  const corpo = montarCorpoAluno();
  const botao = $('btn-guardar');
  botao.disabled = true;
  try {
    const eraNovo = editarId === null;
    await pedir(eraNovo ? 'POST' : 'PUT', eraNovo ? URL_ALUNOS : `${URL_ALUNOS}/${encodeURIComponent(editarId)}`, corpo);
    fecharFormulario();
    await carregarAlunos();
    anunciar(eraNovo ? 'Aluno registado com sucesso.' : 'Dados do aluno actualizados com sucesso.');
  } catch (e) {
    mensagemErroFormulario(e);
  } finally { botao.disabled = false; }
}
async function apagarAluno(aluno) {
  const confirmar = confirm(`Pretende desactivar o aluno ${aluno.nome}? O registo histórico será preservado, se o backend implementar eliminação lógica.`);
  if (!confirmar) return;
  try {
    await pedir('DELETE', `${URL_ALUNOS}/${encodeURIComponent(aluno.id)}`);
    await carregarAlunos();
    anunciar('Operação concluída. A lista foi actualizada.');
    $('pesquisa').focus();
  } catch (e) { mostrarErroGeral(e.message); }
}

document.addEventListener('DOMContentLoaded', async () => {
  $('dataNascimento').max = hojeISO();
  $('btn-novo').addEventListener('click', () => abrirFormulario());
  $('btn-cancelar').addEventListener('click', fecharFormulario);
  $('form-aluno').addEventListener('submit', guardarAluno);
  $('pesquisa').addEventListener('input', desenharTabela);
  $('filtro-turma').addEventListener('change', desenharTabela);
  await carregarTurmas();
  await carregarAlunos();
});
