package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.model.Utilizador;
import ao.isptec.caderneta.security.HashSenha;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class UtilizadorDaoMemoria implements UtilizadorDao {

    private final Map<Long, Utilizador> utilizadores = new LinkedHashMap<>();

    /**
     * Cria o repositório com um utilizador de teste por perfil.
     * Todos os dados são fictícios (Lei n.º 22/11).
     * Estas contas servem só para desenvolvimento e demonstração.
     */
    public static UtilizadorDaoMemoria comDadosDeTeste() {
        UtilizadorDaoMemoria dao = new UtilizadorDaoMemoria();
        dao.guardar(new Utilizador(1, "Administrador Teste", "admin",
                HashSenha.gerar("Admin#2026"), Perfil.ADMIN));
        dao.guardar(new Utilizador(2, "Coordenador Teste", "coordenador",
                HashSenha.gerar("Coord#2026"), Perfil.COORDENADOR));
        dao.guardar(new Utilizador(3, "Direcção Teste", "direccao",
                HashSenha.gerar("Direc#2026"), Perfil.DIRECCAO));
        return dao;
    }

    @Override
    public synchronized List<Utilizador> listar() {
        return new ArrayList<>(utilizadores.values());
    }

    @Override
    public synchronized Optional<Utilizador> buscarPorId(long id) {
        return Optional.ofNullable(utilizadores.get(id));
    }

    @Override
    public synchronized Optional<Utilizador> buscarPorUsername(String username) {
        if (username == null) {
            return Optional.empty();
        }
        return utilizadores.values().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username.trim()))
                .findFirst();
    }

    @Override
    public synchronized Utilizador guardar(Utilizador utilizador) {
        if (utilizador == null) {
            throw new IllegalArgumentException("O utilizador é obrigatório.");
        }
        utilizadores.put(utilizador.getId(), utilizador);
        return utilizador;
    }

    @Override
    public synchronized void apagar(long id) {
        utilizadores.remove(id);
    }
}
