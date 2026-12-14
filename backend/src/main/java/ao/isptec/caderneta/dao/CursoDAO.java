
package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.database.ConexaoBD;
import ao.isptec.caderneta.model.Curso;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CursoDAO {

    // 1. CADASTRAR CURSO
    public int cadastrar(Curso curso) throws SQLException {

        String sql = "INSERT INTO curso (nome) VALUES (?)";

        try (Connection conexao = ConexaoBD.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, curso.getNome());
            stmt.executeUpdate();

            try (PreparedStatement consulta = conexao.prepareStatement(
                    "SELECT last_insert_rowid()");
                 ResultSet resultado = consulta.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt(1);
                }
            }
        }

        return -1;
    }

    // 2. LISTAR TODOS OS CURSOS
    public List<Curso> listarTodos() throws SQLException {

        List<Curso> cursos = new ArrayList<>();

        String sql = "SELECT id, nome FROM curso ORDER BY nome";

        try (Connection conexao = ConexaoBD.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet resultado = stmt.executeQuery()) {

            while (resultado.next()) {

                Curso curso = new Curso(
                        resultado.getInt("id"),
                        resultado.getString("nome")
                );

                cursos.add(curso);
            }
        }

        return cursos;
    }

    // 3. ACTUALIZAR CURSO
    public boolean atualizar(Curso curso) throws SQLException {

        String sql = "UPDATE curso SET nome = ? WHERE id = ?";

        try (Connection conexao = ConexaoBD.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, curso.getNome());
            stmt.setInt(2, curso.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    // 4. ELIMINAR CURSO
    public boolean eliminar(int id) throws SQLException {

        String sql = "DELETE FROM curso WHERE id = ?";

        try (Connection conexao = ConexaoBD.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);

            return stmt.executeUpdate() > 0;
        }
    }
}
