package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.database.ConexaoBD;
import ao.isptec.caderneta.model.Medida;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MedidaDao {

    public void guardar(Medida m) throws SQLException {
        String sql = "INSERT INTO medida (ocorrencia_id, aluno_id, tipo, descricao, "
                + "data_aplicacao, prazo, estado, data_cumprimento, coordenador_id, observacoes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexaoBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, m.getOcorrenciaId());
            ps.setInt(2, m.getAlunoId());
            ps.setString(3, m.getTipo());
            ps.setString(4, m.getDescricao());
            ps.setString(5, paraTexto(m.getDataAplicacao()));
            ps.setString(6, paraTexto(m.getPrazo()));
            ps.setString(7, m.getEstado() == null ? "PENDENTE" : m.getEstado());
            ps.setString(8, paraTexto(m.getDataCumprimento()));
            ps.setInt(9, m.getCoordenadorId());
            ps.setString(10, m.getObservacoes());
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    m.setId(chaves.getInt(1));
                }
            }
        }
    }

    public List<Medida> listarPorOcorrencia(int ocorrenciaId) throws SQLException {
        String sql = "SELECT * FROM medida WHERE ocorrencia_id = ? ORDER BY data_aplicacao";
        List<Medida> medidas = new ArrayList<>();

        try (Connection con = ConexaoBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ocorrenciaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    medidas.add(new Medida(
                            rs.getInt("id"),
                            rs.getInt("ocorrencia_id"),
                            rs.getInt("aluno_id"),
                            rs.getString("tipo"),
                            rs.getString("descricao"),
                            paraData(rs.getString("data_aplicacao")),
                            paraData(rs.getString("prazo")),
                            rs.getString("estado"),
                            paraData(rs.getString("data_cumprimento")),
                            rs.getInt("coordenador_id"),
                            rs.getString("observacoes")));
                }
            }
        }
        return medidas;
    }

    private String paraTexto(LocalDate data) {
        return data == null ? null : data.toString();
    }

    private LocalDate paraData(String texto) {
        return texto == null ? null : LocalDate.parse(texto);
    }
}