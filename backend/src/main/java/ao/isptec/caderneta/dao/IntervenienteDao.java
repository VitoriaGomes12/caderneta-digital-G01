package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.database.ConexaoBD;
import ao.isptec.caderneta.model.Interveniente;
import java.sql.*;
import java.util.*;

/** Acesso à tabela interveniente. Todas as entradas SQL usam PreparedStatement. */
public class IntervenienteDao implements Dao<Interveniente> {

    @Override
    public List<Interveniente> listar() { return listar(null); }

    public List<Interveniente> listar(Long ocorrenciaId) {
        String sql = "SELECT * FROM interveniente" +
                (ocorrenciaId == null ? " ORDER BY id" : " WHERE ocorrencia_id=? ORDER BY id");
        try (Connection c = ConexaoBD.conectar(); PreparedStatement p = c.prepareStatement(sql)) {
            if (ocorrenciaId != null) p.setLong(1, ocorrenciaId);
            try (ResultSet r = p.executeQuery()) {
                List<Interveniente> resultado = new ArrayList<>();
                while (r.next()) resultado.add(mapear(r));
                return resultado;
            }
        } catch (SQLException e) { throw new IllegalStateException("Não foi possível listar intervenientes.", e); }
    }

    @Override
    public Optional<Interveniente> buscarPorId(long id) {
        try (Connection c = ConexaoBD.conectar(); PreparedStatement p = c.prepareStatement(
                "SELECT * FROM interveniente WHERE id=?")) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) { return r.next() ? Optional.of(mapear(r)) : Optional.empty(); }
        } catch (SQLException e) { throw new IllegalStateException("Não foi possível consultar interveniente.", e); }
    }

    @Override
    public Interveniente guardar(Interveniente i) {
        boolean novo = i.getId() == null;
        String sql = novo
                ? "INSERT INTO interveniente (ocorrencia_id,nome,tipo,observacao) VALUES (?,?,?,?)"
                : "UPDATE interveniente SET ocorrencia_id=?,nome=?,tipo=?,observacao=? WHERE id=?";
        try (Connection c = ConexaoBD.conectar();
             PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setLong(1, i.getOcorrenciaId());
            p.setString(2, i.getNome());
            p.setString(3, i.getTipo().name());
            p.setString(4, i.getObservacao());
            if (!novo) p.setLong(5, i.getId());
            if (p.executeUpdate() == 0) return null;
            if (novo) try (ResultSet chaves = p.getGeneratedKeys()) {
                if (chaves.next()) i.setId(chaves.getLong(1));
            }
            return i;
        } catch (SQLException e) { throw new IllegalStateException("Não foi possível guardar o interveniente.", e); }
    }

    @Override
    public void apagar(long id) { remover(id); }

    public boolean remover(long id) {
        try (Connection c = ConexaoBD.conectar(); PreparedStatement p = c.prepareStatement(
                "DELETE FROM interveniente WHERE id=?")) {
            p.setLong(1, id);
            return p.executeUpdate() > 0;
        } catch (SQLException e) { throw new IllegalStateException("Não foi possível remover interveniente.", e); }
    }

    /** Verifica a ocorrência quando a tabela do módulo B já estiver integrada. */
    public boolean ocorrenciaExiste(long ocorrenciaId) {
        try (Connection c = ConexaoBD.conectar()) {
            boolean tabelaExiste;
            try (PreparedStatement tabela = c.prepareStatement(
                    "SELECT 1 FROM sqlite_master WHERE type='table' AND name=?")) {
                tabela.setString(1, "ocorrencia");
                try (ResultSet r = tabela.executeQuery()) { tabelaExiste = r.next(); }
            }
            if (!tabelaExiste) {
                throw new IllegalStateException("O módulo de ocorrências ainda não criou a tabela 'ocorrencia'.");
            }
            try (PreparedStatement p = c.prepareStatement("SELECT 1 FROM ocorrencia WHERE id=?")) {
                p.setLong(1, ocorrenciaId);
                try (ResultSet r = p.executeQuery()) { return r.next(); }
            }
        } catch (SQLException e) { throw new IllegalStateException("Não foi possível verificar a ocorrência.", e); }
    }

    private Interveniente mapear(ResultSet r) throws SQLException {
        return new Interveniente(r.getLong("id"), r.getLong("ocorrencia_id"),
                r.getString("nome"), r.getString("tipo"), r.getString("observacao"));
    }
}
