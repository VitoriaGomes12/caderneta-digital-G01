'use strict';

/*
 * Página de alunos: lista, pesquisa, criar, editar e apagar.
 *
 * Fala com a API do backend:
 *   GET /api/alunos, POST /api/alunos, PUT /api/alunos/{id}, DELETE /api/alunos/{id}
 *
 * Regras de segurança e acessibilidade seguidas aqui:
 *  - NUNCA usamos innerHTML com dados vindos da API. Usamos textContent,
 *    que trata tudo como texto (protege contra XSS).
 *  - Mensagens de erro ligadas a cada campo (aria-describedby / aria-invalid).
 *  - Foco do teclado movido para onde faz sentido ao abrir/fechar o formulário.
 *  - A validação feita aqui é só uma ajuda ao utilizador; quem manda é o servidor.
 */

const URL_ALUNOS = '/api/alunos';
const URL_TURMAS = '/api/turmas';   // AJUSTAR ao endpoint real das turmas do B

// ----------------------------------------------------------------- estado
let alunos = [];          // lista completa vinda da API
let turmas = new Map();   // id da turma -> nome da turma
let editarId = null;      // null = a criar um aluno novo; número = a editar esse aluno

// Atalho para document.getElementById
const $ = (id) => document.getElementById(id);

// Campos do formulário que têm mensagem de erro própria
const CAMPOS = ['nome', 'numeroProcesso', 'dataNascimento', 'contacto'];

// ------------------------------------------------------------ pedidos HTTP
/**
 * Faz um pedido à API e devolve o JSON da resposta (ou null se vier vazia).
 * Se algo correr mal, lança um Error com uma mensagem pronta a mostrar.
 * NOTA: se o B já tem um api.js com uma função assim, usa a dele.
 */
async function pedir(metodo, url, corpo) {
  let resposta;
  try {
    resposta = await fetch(url, {
      method: metodo,
      headers: corpo ? { 'Content-Type': 'application/json' } : {},
      body: corpo ? JSON.stringify(corpo) : undefined,
    });
  } catch (e) {
    // fetch só falha assim quando não há ligação ao servidor
    throw new Error('Não foi possível contactar o servidor.');
  }
  if (resposta.status === 204) return null;      // apagar: sem conteúdo
  let dados = null;
  try { dados = await resposta.json(); } catch (e) { /* resposta sem JSON */ }
  if (!resposta.ok) {
    // O backend responde { "erro": "mensagem" } nos erros 400 e 404.
    // TODO(A): quando houver login, tratar aqui o 401 (ir para o login) e o 403.
    throw new Error(dados && dados.erro ? dados.erro : 'Ocorreu um erro (código ' + resposta.status + ').');
  }
  return dados;
}

// --------------------------------------------------------------- mensagens
let temporizador = null;

/** Mostra uma mensagem de sucesso durante uns segundos (anunciada por leitores de ecrã). */
function anunciar(texto) {
  const caixa = $('mensagem');
  caixa.textContent = texto;
  caixa.hidden = false;
  clearTimeout(temporizador);
  temporizador = setTimeout(() => { caixa.hidden = true; }, 6000);
}

function mostrarErroGeral(texto) {
  $('erro-geral').textContent = texto;
  $('erro-geral').hidden = false;
}

function limparErroGeral() {
  $('erro-geral').hidden = true;
}

// ------------------------------------------------------------------ dados
async function carregarTurmas() {
  const select = $('turmaId');
  try {
    const lista = await pedir('GET', URL_TURMAS);
    for (const t of lista) {
      turmas.set(t.id, t.nome);
      const opcao = document.createElement('option');
      opcao.value = String(t.id);
      opcao.textContent = t.nome;          // textContent: nunca innerHTML
      select.appendChild(opcao);
    }
  } catch (e) {
    // As turmas são do B e podem ainda não existir: a página continua a
    // funcionar, só sem escolher turma.
    $('aviso-turmas').hidden = false;
  }
}

async function carregarAlunos() {
  try {
    alunos = await pedir('GET', URL_ALUNOS);
    limparErroGeral();
  } catch (e) {
    alunos = [];
    mostrarErroGeral(e.message);
  }
  desenharTabela();
}

// ----------------------------------------------------------------- tabela
/** Tira acentos e maiúsculas, para pesquisar "joao" e encontrar "João". */
function normalizar(texto) {
  return String(texto).toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
}

/** "2010-05-14" -> "14/05/2010" (sem usar Date, para não haver problemas de fuso horário). */
function formatarData(iso) {
  const partes = String(iso).split('-');
  return partes.length === 3 ? partes[2] + '/' + partes[1] + '/' + partes[0] : String(iso);
}

function criarCelula(texto) {
  const td = document.createElement('td');
  td.textContent = texto;
  return td;
}

function criarBotao(texto, classe, rotulo, aoClicar) {
  const b = document.createElement('button');
  b.type = 'button';
  b.className = 'btn btn-sm ' + classe;
  b.textContent = texto;
  // aria-label: o leitor de ecrã lê "Editar aluno Maria" em vez de só "Editar"
  b.setAttribute('aria-label', rotulo);
  b.addEventListener('click', aoClicar);
  return b;
}

function desenharTabela() {
  const corpo = $('corpo-tabela');
  corpo.replaceChildren();                       // limpa as linhas antigas

  const termo = normalizar($('pesquisa').value.trim());
  const visiveis = alunos.filter((a) =>
    normalizar(a.nome).includes(termo) || normalizar(a.numeroProcesso).includes(termo));

  if (visiveis.length === 0) {
    const tr = document.createElement('tr');
    const td = criarCelula(alunos.length === 0
      ? 'Ainda não há alunos registados.'
      : 'Nenhum aluno corresponde à pesquisa.');
    td.colSpan = 6;
    tr.appendChild(td);
    corpo.appendChild(tr);
    return;
  }

  for (const a of visiveis) {
    const tr = document.createElement('tr');
    tr.appendChild(criarCelula(a.numeroProcesso));
    tr.appendChild(criarCelula(a.nome));
    tr.appendChild(criarCelula(formatarData(a.dataNascimento)));
    tr.appendChild(criarCelula(a.contacto || '—'));
    // Mostra o nome da turma se o conhecermos; senão o número; senão "—"
    tr.appendChild(criarCelula(a.turmaId == null ? '—' : (turmas.get(a.turmaId) || 'Turma ' + a.turmaId)));

    const acoes = document.createElement('td');
    acoes.className = 'text-nowrap';
    acoes.appendChild(criarBotao('Editar', 'btn-outline-primary me-2',
      'Editar aluno ' + a.nome, () => abrirFormulario(a)));
    acoes.appendChild(criarBotao('Apagar', 'btn-outline-danger',
      'Apagar aluno ' + a.nome, () => apagarAluno(a)));
    tr.appendChild(acoes);
    corpo.appendChild(tr);
  }
}

// ------------------------------------------------------------- formulário
function limparErrosCampos() {
  for (const campo of CAMPOS) {
    $(campo).classList.remove('is-invalid');
    $(campo).removeAttribute('aria-invalid');
    $('erro-' + campo).textContent = '';
  }
  $('erro-form').hidden = true;
}

function erroNoCampo(campo, texto) {
  $(campo).classList.add('is-invalid');          // borda vermelha do Bootstrap
  $(campo).setAttribute('aria-invalid', 'true'); // diz ao leitor de ecrã que está inválido
  $('erro-' + campo).textContent = texto;        // a mensagem está ligada via aria-describedby
}

/** Abre o formulário vazio (aluno = null) ou preenchido para editar. */
function abrirFormulario(aluno) {
  limparErrosCampos();
  limparErroGeral();
  editarId = aluno ? aluno.id : null;
  $('titulo-form').textContent = aluno ? 'Editar aluno' : 'Novo aluno';
  $('nome').value = aluno ? aluno.nome : '';
  $('numeroProcesso').value = aluno ? aluno.numeroProcesso : '';
  $('dataNascimento').value = aluno ? aluno.dataNascimento : '';
  $('contacto').value = aluno && aluno.contacto ? aluno.contacto : '';
  $('turmaId').value = aluno && aluno.turmaId != null ? String(aluno.turmaId) : '';
  $('painel-form').hidden = false;
  $('painel-form').scrollIntoView({ block: 'nearest' });
  $('nome').focus();                             // o teclado começa logo no primeiro campo
}

function fecharFormulario() {
  $('painel-form').hidden = true;
  editarId = null;
  $('btn-novo').focus();                         // devolve o foco ao botão que abriu
}

/** Data de hoje no formato AAAA-MM-DD (hora local). */
function hojeISO() {
  const d = new Date();
  const mes = String(d.getMonth() + 1).padStart(2, '0');
  const dia = String(d.getDate()).padStart(2, '0');
  return d.getFullYear() + '-' + mes + '-' + dia;
}

/** Valida os campos. Devolve true se estiver tudo bem. Mostra os erros junto a cada campo. */
function validar() {
  limparErrosCampos();
  let primeiroErro = null;
  const falha = (campo, texto) => {
    erroNoCampo(campo, texto);
    if (!primeiroErro) primeiroErro = campo;
  };

  const nome = $('nome').value.trim();
  if (nome === '') falha('nome', 'O nome é obrigatório.');
  else if (nome.length > 100) falha('nome', 'O nome não pode ter mais de 100 caracteres.');

  const proc = $('numeroProcesso').value.trim();
  if (proc === '') falha('numeroProcesso', 'O número de processo é obrigatório.');
  else if (proc.length > 20) falha('numeroProcesso', 'O número de processo não pode ter mais de 20 caracteres.');

  const data = $('dataNascimento').value;
  if (data === '') falha('dataNascimento', 'A data de nascimento é obrigatória.');
  else if (data > hojeISO()) falha('dataNascimento', 'A data de nascimento não pode estar no futuro.');

  if ($('contacto').value.trim().length > 30) falha('contacto', 'O contacto não pode ter mais de 30 caracteres.');

  if (primeiroErro) $(primeiroErro).focus();     // leva o teclado ao primeiro erro
  return primeiroErro === null;
}

async function guardarAluno(evento) {
  evento.preventDefault();                       // impede o browser de recarregar a página
  if (!validar()) return;

  const turma = $('turmaId').value;
  // O PUT substitui o aluno todo, por isso enviamos SEMPRE todos os campos.
  const corpo = {
    nome: $('nome').value.trim(),
    numeroProcesso: $('numeroProcesso').value.trim(),
    dataNascimento: $('dataNascimento').value,
    contacto: $('contacto').value.trim() || null,
    turmaId: turma === '' ? null : Number(turma),
  };

  const botao = $('btn-guardar');
  botao.disabled = true;                         // evita cliques duplos
  try {
    if (editarId === null) await pedir('POST', URL_ALUNOS, corpo);
    else await pedir('PUT', URL_ALUNOS + '/' + editarId, corpo);
    const eraNovo = editarId === null;
    fecharFormulario();
    await carregarAlunos();
    anunciar(eraNovo ? 'Aluno criado com sucesso.' : 'Aluno atualizado com sucesso.');
  } catch (e) {
    // Erro vindo do servidor (duplicado, turma inexistente...): mostrado no topo do formulário.
    $('erro-form').textContent = e.message;
    $('erro-form').hidden = false;
  } finally {
    botao.disabled = false;
  }
}

async function apagarAluno(aluno) {
  // Confirmação antes de apagar (não se pode desfazer).
  if (!confirm('Apagar o aluno ' + aluno.nome + '? Esta ação não pode ser desfeita.')) return;
  try {
    await pedir('DELETE', URL_ALUNOS + '/' + aluno.id);
    await carregarAlunos();
    anunciar('Aluno apagado.');
  } catch (e) {
    mostrarErroGeral(e.message);
  }
  $('titulo-pagina').focus();                    // o foco não fica num botão que desapareceu
}

// ------------------------------------------------------------------ arranque
document.addEventListener('DOMContentLoaded', async () => {
  $('dataNascimento').max = hojeISO();           // o calendário não deixa escolher o futuro
  $('btn-novo').addEventListener('click', () => abrirFormulario(null));
  $('btn-cancelar').addEventListener('click', fecharFormulario);
  $('form-aluno').addEventListener('submit', guardarAluno);
  $('pesquisa').addEventListener('input', desenharTabela);   // filtra enquanto se escreve
  await carregarTurmas();
  await carregarAlunos();
});
