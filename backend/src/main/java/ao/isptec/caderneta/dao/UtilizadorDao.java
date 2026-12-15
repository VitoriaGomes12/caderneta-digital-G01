package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Utilizador;

import java.util.Optional;

public interface UtilizadorDao extends Dao<Utilizador> {

    Optional<Utilizador> buscarPorUsername(String username);
}