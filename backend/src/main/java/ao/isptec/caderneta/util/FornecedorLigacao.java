package ao.isptec.caderneta.util;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * "Fornecedor de ligações": uma interface com um único método que devolve
 * uma ligação (Connection) à base de dados SQLite.
 *
 * Porque existe? Para o AlunoDao não precisar de saber COMO se abre a ligação.
 * Quem sabe isso é a classe de ligação do B. Assim, só há UMA linha para
 * adaptar quando juntarmos tudo (ver README_aluno.md):
 *
 *     new AlunoDao(MinhaClasseDeLigacao::obter)
 *
 * (o "::" é uma referência a um método; o Java trata-a como esta interface).
 */
@FunctionalInterface
public interface FornecedorLigacao {
    Connection obter() throws SQLException;
}
