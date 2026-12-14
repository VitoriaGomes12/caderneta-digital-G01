'use strict';

/**
 * Componente reutilizável de tabela.
 * Recebe colunas e linhas e cria todo o conteúdo através de APIs DOM seguras.
 * Uso: TabelaReutilizavel.renderizar({ corpo, colunas, linhas, mensagemVazia });
 */
window.TabelaReutilizavel = {
  renderizar({ corpo, colunas, linhas, mensagemVazia = 'Não existem registos.' }) {
    corpo.replaceChildren();
    if (!linhas.length) {
      const tr = document.createElement('tr');
      const td = document.createElement('td');
      td.colSpan = colunas.length;
      td.textContent = mensagemVazia;
      td.className = 'text-center text-body-secondary py-4';
      tr.appendChild(td);
      corpo.appendChild(tr);
      return;
    }

    for (const linha of linhas) {
      const tr = document.createElement('tr');
      for (const coluna of colunas) {
        const td = document.createElement('td');
        if (typeof coluna.render === 'function') {
          const conteudo = coluna.render(linha);
          if (conteudo instanceof Node) td.appendChild(conteudo);
          else td.textContent = conteudo == null ? '—' : String(conteudo);
        } else {
          const valor = coluna.valor ? coluna.valor(linha) : linha[coluna.campo];
          td.textContent = valor == null || valor === '' ? '—' : String(valor);
        }
        if (coluna.classe) td.className = coluna.classe;
        tr.appendChild(td);
      }
      corpo.appendChild(tr);
    }
  }
};
