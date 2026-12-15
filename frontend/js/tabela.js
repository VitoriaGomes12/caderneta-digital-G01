/**
 * Tabela reutilizável com pesquisa, filtros e acções.
 * Em ecrãs pequenos (< 576 px), cada linha é apresentada como cartão (RNF16).
 *
 * Uso:
 * criarTabela({
 *   contentor: document.getElementById('tabela-alunos'),
 *   titulo: 'Lista de alunos',
 *   colunas: [{ chave: 'nome', rotulo: 'Nome completo' }],
 *   linhas: alunos,
 *   filtros: ['curso', 'classe'],
 *   aoEditar: editarAluno,
 *   aoEliminar: eliminarAluno
 * });
 */


let contadorTabelas = 0;

function normalizar(texto) {
  return String(texto ?? '').toLowerCase().normalize('NFD').replace(/\p{Diacritic}/gu, '');
}

function criar(tag, texto, classe) {
  const el = document.createElement(tag);
  if (texto !== undefined) el.textContent = texto;
  if (classe) el.className = classe;
  return el;
}

const ESTILO_TABELA = `
.tabela-regiao:focus-visible { outline: 3px solid #0a58ca; outline-offset: 2px; }
.acoes-tabela { white-space: nowrap; }

@media (max-width: 575.98px) {
  .tabela-regiao table, .tabela-regiao tbody, .tabela-regiao tr, .tabela-regiao td {
    display: block;
    width: 100%;
  }
  .tabela-regiao caption { display: block; }
  .tabela-regiao thead {
    position: absolute;
    width: 1px;
    height: 1px;
    overflow: hidden;
    clip: rect(0 0 0 0);
    white-space: nowrap;
  }
  .tabela-regiao tr {
    border: 1px solid #adb5bd;
    border-radius: .5rem;
    margin-bottom: .75rem;
    padding: .25rem .75rem;
  }
  .tabela-regiao td {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 1rem;
    border: 0;
    padding: .35rem 0;
    text-align: right;
    box-shadow: none;
    background: transparent;
  }
  .tabela-regiao td::before {
    content: attr(data-label);
    font-weight: 600;
    text-align: left;
  }
  .tabela-regiao td.acoes-tabela {
    justify-content: flex-end;
    flex-wrap: wrap;
  }
}`;

function criarTabela({ contentor, titulo, colunas, linhas, filtros = [], aoEditar = null, aoEliminar = null }) {
  if (!contentor) throw new Error('O contentor da tabela não foi encontrado.');
  if (!Array.isArray(colunas) || !Array.isArray(linhas)) {
    throw new Error('As colunas e as linhas devem ser listas.');
  }

  const n = ++contadorTabelas;
  const temAcoes = typeof aoEditar === 'function' || typeof aoEliminar === 'function';

  if (!document.getElementById('estilo-tabela')) {
    const estilo = document.createElement('style');
    estilo.id = 'estilo-tabela';
    estilo.textContent = ESTILO_TABELA;
    document.head.append(estilo);
  }

  contentor.replaceChildren();

  // Pesquisa e filtros
  const barra = criar('div', undefined, 'row g-2 mb-3 align-items-end');
  const colPesquisa = criar('div', undefined, 'col-12 col-md-4');
  const lblPesquisa = criar('label', 'Pesquisar', 'form-label');
  lblPesquisa.htmlFor = `pesquisa-${n}`;

  const campoPesquisa = criar('input', undefined, 'form-control');
  campoPesquisa.type = 'search';
  campoPesquisa.id = `pesquisa-${n}`;
  campoPesquisa.placeholder = 'Escreva para pesquisar';

  colPesquisa.append(lblPesquisa, campoPesquisa);
  barra.append(colPesquisa);

  const selects = {};

  filtros.forEach((chave) => {
    const coluna = colunas.find((c) => c.chave === chave);
    if (!coluna) return;

    const col = criar('div', undefined, 'col-6 col-md-2');
    const lbl = criar('label', coluna.rotulo, 'form-label');
    lbl.htmlFor = `filtro-${n}-${chave}`;

    const sel = criar('select', undefined, 'form-select');
    sel.id = `filtro-${n}-${chave}`;
    sel.append(new Option('Todos', ''));

    [...new Set(linhas.map((l) => l[chave]))]
      .filter((v) => v !== null && v !== undefined && v !== '')
      .sort((a, b) => String(a).localeCompare(String(b), 'pt'))
      .forEach((v) => sel.append(new Option(v, v)));

    selects[chave] = sel;
    col.append(lbl, sel);
    barra.append(col);
  });

  const colLimpar = criar('div', undefined, 'col-12 col-md-auto');
  const botaoLimpar = criar('button', 'Limpar', 'btn btn-outline-secondary');
  botaoLimpar.type = 'button';
  colLimpar.append(botaoLimpar);
  barra.append(colLimpar);

  // Estrutura da tabela
  const estado = criar('p', undefined, 'text-body mb-2');
  estado.setAttribute('aria-live', 'polite');

  const envolucro = criar('div', undefined, 'table-responsive tabela-regiao');
  envolucro.tabIndex = 0;
  envolucro.setAttribute('role', 'region');
  envolucro.setAttribute('aria-label', `${titulo} (use as setas para ver mais colunas)`);

  const tabela = criar('table', undefined, 'table table-striped table-hover');
  tabela.setAttribute('role', 'table');
  tabela.append(criar('caption', titulo));

  const thead = criar('thead');
  thead.setAttribute('role', 'rowgroup');

  const trCab = criar('tr');
  trCab.setAttribute('role', 'row');

  colunas.forEach((c) => {
    const th = criar('th', c.rotulo);
    th.scope = 'col';
    th.setAttribute('role', 'columnheader');
    trCab.append(th);
  });

  if (temAcoes) {
    const th = criar('th', 'Acções');
    th.scope = 'col';
    th.setAttribute('role', 'columnheader');
    trCab.append(th);
  }

  thead.append(trCab);

  const tbody = criar('tbody');
  tbody.setAttribute('role', 'rowgroup');
  tabela.append(thead, tbody);
  envolucro.append(tabela);
  contentor.append(barra, estado, envolucro);

  // Botões de acção
  function criarBotoesAcoes(linha) {
    const td = criar('td', undefined, 'acoes-tabela');
    td.dataset.label = 'Acções';
    td.setAttribute('role', 'cell');

    if (typeof aoEditar === 'function') {
      const botaoEditar = criar('button', 'Editar', 'btn btn-sm btn-primary me-2');
      botaoEditar.type = 'button';
      botaoEditar.setAttribute('aria-label', `Editar ${linha.nome || linha.codigo || linha.id || 'registo'}`);
      botaoEditar.addEventListener('click', () => aoEditar(linha));
      td.append(botaoEditar);
    }

    if (typeof aoEliminar === 'function') {
      const botaoEliminar = criar('button', 'Eliminar', 'btn btn-sm btn-danger');
      botaoEliminar.type = 'button';
      botaoEliminar.setAttribute('aria-label', `Eliminar ${linha.nome || linha.codigo || linha.id || 'registo'}`);
      botaoEliminar.addEventListener('click', () => aoEliminar(linha));
      td.append(botaoEliminar);
    }

    return td;
  }

  // Pesquisa, filtros e actualização
  function atualizar() {
    const termo = normalizar(campoPesquisa.value.trim());

    const visiveis = linhas.filter((linha) => {
      const passaFiltros = filtros.every((chave) =>
        !selects[chave] || selects[chave].value === '' ||
        String(linha[chave]) === selects[chave].value
      );

      const passaPesquisa = termo === '' || colunas.some((c) =>
        normalizar(linha[c.chave]).includes(termo)
      );

      return passaFiltros && passaPesquisa;
    });

    tbody.replaceChildren();

    if (visiveis.length === 0) {
      const tr = criar('tr');
      tr.setAttribute('role', 'row');

      const td = criar('td', 'Nenhum resultado. Altere a pesquisa ou limpe os filtros.');
      td.colSpan = colunas.length + (temAcoes ? 1 : 0);
      td.setAttribute('role', 'cell');

      tr.append(td);
      tbody.append(tr);
    } else {
      visiveis.forEach((linha) => {
        const tr = criar('tr');
        tr.setAttribute('role', 'row');

        colunas.forEach((c) => {
          const td = criar('td', linha[c.chave] ?? '');
          td.setAttribute('role', 'cell');
          td.dataset.label = c.rotulo;
          tr.append(td);
        });

        if (temAcoes) tr.append(criarBotoesAcoes(linha));
        tbody.append(tr);
      });
    }

    estado.textContent = `A mostrar ${visiveis.length} de ${linhas.length} registos.`;
  }

  campoPesquisa.addEventListener('input', atualizar);
  Object.values(selects).forEach((s) => s.addEventListener('change', atualizar));

  botaoLimpar.addEventListener('click', () => {
    campoPesquisa.value = '';
    Object.values(selects).forEach((s) => s.value = '');
    atualizar();
    campoPesquisa.focus();
  });

  atualizar();
}
