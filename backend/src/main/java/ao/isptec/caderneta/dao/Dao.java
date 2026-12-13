package ao.isptec.caderneta.dao;

import java.util.List;
import java.util.Optional;

public interface Dao<T> {

    List<T> listar();

    Optional<T> buscarPorId(long id);

    T guardar(T entidade);

    void apagar(long id);
}
