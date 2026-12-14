package ao.isptec.caderneta.dao;

import java.util.List;
import java.util.Optional;

/**
 * Interface genérica (INTERFACES E GENÉRICOS): o contrato que todos os
 * DAOs cumprem. O "T" é o tipo da entidade: Dao<Aluno>, Dao<Turma>...
 *
 * DAO = Data Access Object: a classe que fala com a base de dados,
 * para o resto do programa não ter SQL espalhado.
 *
 * NOTA: se o grupo já criou esta interface, usa a que existe
 * e adapta o AlunoDao aos nomes dos métodos dela.
 */
public interface Dao<T> {

    List<T> listar();

    // Optional: "talvez exista". Evita devolver null quando não se encontra.
    Optional<T> buscarPorId(long id);

    // Cria (se não tem id) ou atualiza (se já tem id). Devolve o objecto guardado.
    T guardar(T entidade);

    void apagar(long id);
}
