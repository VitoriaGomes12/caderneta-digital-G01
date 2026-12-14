package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Aluno;
import ao.isptec.caderneta.util.FornecedorLigacao;
import ao.isptec.caderneta.util.NaoEncontradoException;
import ao.isptec.caderneta.util.ValidacaoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acesso à tabela "aluno" e à tabela de associação "aluno_turma".
 *
 * Os dados próprios do aluno são guardados em "aluno".
 * A turma é guardada separadamente em "aluno_turma".
 *
 * A estrutura considerada permite apenas uma turma por aluno:
 * aluno_turma deve ter aluno_id como PRIMARY KEY ou UNIQUE.
 */
public class AlunoDao implements Dao<Aluno> {

    // Colunas existentes na tabela aluno; turma_id não pertence a esta tabela.
    private static final String COLUNAS =
            "id, nome, numero_processo, data_nascimento, contacto";

    private final FornecedorLigacao ligacoes;

    public AlunoDao(FornecedorLigacao ligacoes) {
        this.ligacoes = ligacoes;
    }

    // ---------------------------------------------------------------- listar

    @Override
    public List<Aluno> listar() {
        String sql = "SELECT " + COLUNAS
                   + " FROM aluno WHERE ativo = 1 ORDER BY nome";

        try (Connection c = ligacoes.obter();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Aluno> alunos = new ArrayList<>();

            while (rs.next()) {
                alunos.add(mapear(rs));
            }

            return alunos;
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    // ---------------------------------------------------------- buscarPorId

    @Override
    public Optional<Aluno> buscarPorId(long id) {
        String sql = "SELECT " + COLUNAS
                   + " FROM aluno WHERE id = ? AND ativo = 1";

        try (Connection c = ligacoes.obter();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }

                return Optional.empty();
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    // ---------------------------------------------------------------- guardar

    @Override
    public Aluno guardar(Aluno aluno) {
        try (Connection c = ligacoes.obter()) {
            if (aluno.getId() == null) {
                inserir(c, aluno);
            } else {
                atualizar(c, aluno);
            }

            return aluno;
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    private void inserir(Connection c, Aluno aluno) throws SQLException {
        String sql = "INSERT INTO aluno "
                   + "(nome, numero_processo, data_nascimento, contacto) "
                   + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps =
                     c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preencher(ps, aluno);
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    aluno.setId(chaves.getLong(1));
                }
            }
        }
    }

    private void atualizar(Connection c, Aluno aluno) throws SQLException {
        String sql = "UPDATE aluno SET "
                   + "nome = ?, "
                   + "numero_processo = ?, "
                   + "data_nascimento = ?, "
                   + "contacto = ? "
                   + "WHERE id = ? AND ativo = 1";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, aluno);
            ps.setLong(5, aluno.getId());

            int linhas = ps.executeUpdate();

            if (linhas == 0) {
                throw new NaoEncontradoException(
                        "Aluno não encontrado ou já desactivado."
                );
            }
        }
    }

    // ------------------------------------------------ desactivação lógica

    /**
     * Desactiva o aluno sem apagar a linha nem a associação à turma.
     * Desta forma, os registos históricos podem continuar a referenciá-lo.
     */
    @Override
    public void apagar(long id) {
        String sql = "UPDATE aluno SET ativo = 0 "
                   + "WHERE id = ? AND ativo = 1";

        try (Connection c = ligacoes.obter();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);

            if (ps.executeUpdate() == 0) {
                throw new NaoEncontradoException(
                        "Aluno não encontrado ou já desactivado."
                );
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    // -------------------------------------------- associação do aluno à turma

    /**
     * Define a turma actual do aluno.
     *
     * Se o aluno ainda não tiver turma, cria a associação.
     * Se já tiver, substitui a associação anterior.
     *
     * Requer que aluno_turma tenha aluno_id como PRIMARY KEY ou UNIQUE,
     * garantindo no próprio esquema que cada aluno tem no máximo uma turma.
     */
    public void definirTurma(long alunoId, long turmaId) {
        String verificarAluno =
                "SELECT 1 FROM aluno WHERE id = ? AND ativo = 1";

        String removerAssociacao =
                "DELETE FROM aluno_turma WHERE aluno_id = ?";

        String inserirAssociacao =
                "INSERT INTO aluno_turma (aluno_id, turma_id) VALUES (?, ?)";

        try (Connection c = ligacoes.obter()) {
            boolean autoCommitOriginal = c.getAutoCommit();
            c.setAutoCommit(false);

            try {
                // Não permitir associar uma turma a um aluno inexistente/inactivo.
                try (PreparedStatement ps = c.prepareStatement(verificarAluno)) {
                    ps.setLong(1, alunoId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new NaoEncontradoException(
                                    "Aluno não encontrado ou já desactivado."
                            );
                        }
                    }
                }

                // A operação é transaccional: ou troca a turma toda, ou não troca.
                try (PreparedStatement ps = c.prepareStatement(removerAssociacao)) {
                    ps.setLong(1, alunoId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = c.prepareStatement(inserirAssociacao)) {
                    ps.setLong(1, alunoId);
                    ps.setLong(2, turmaId);
                    ps.executeUpdate();
                }

                c.commit();

            } catch (SQLException | RuntimeException e) {
                try {
                    c.rollback();
                } catch (SQLException erroRollback) {
                    e.addSuppressed(erroRollback);
                }

                if (e instanceof SQLException) {
                    throw traduzir((SQLException) e);
                }

                throw (RuntimeException) e;

            } finally {
                try {
                    c.setAutoCommit(autoCommitOriginal);
                } catch (SQLException e) {
                    throw traduzir(e);
                }
            }

        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    /**
     * Devolve o identificador da turma actual do aluno.
     * Um Optional vazio significa que o aluno ainda não tem turma associada.
     */
    public Optional<Long> buscarTurmaId(long alunoId) {
        String sql = "SELECT at.turma_id "
                   + "FROM aluno_turma at "
                   + "INNER JOIN aluno a ON a.id = at.aluno_id "
                   + "WHERE at.aluno_id = ? AND a.ativo = 1";

        try (Connection c = ligacoes.obter();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, alunoId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(rs.getLong("turma_id"));
                }

                return Optional.empty();
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    // ------------------------------------------------------ métodos de apoio

    /** Preenche os quatro parâmetros usados tanto no INSERT como no UPDATE. */
    private void preencher(PreparedStatement ps, Aluno aluno)
            throws SQLException {

        ps.setString(1, aluno.getNome());
        ps.setString(2, aluno.getNumeroProcesso());
        ps.setString(3, aluno.getDataNascimento().toString());
        ps.setString(4, aluno.getContacto());
    }

    /** Converte uma linha da tabela aluno num objecto Aluno. */
    private Aluno mapear(ResultSet rs) throws SQLException {
        return new Aluno(
                rs.getLong("id"),
                rs.getString("nome"),
                rs.getString("numero_processo"),
                LocalDate.parse(rs.getString("data_nascimento")),
                rs.getString("contacto")
        );
    }

    /**
     * Traduz erros técnicos do SQLite em mensagens compreensíveis.
     */
    private RuntimeException traduzir(SQLException e) {
        String msg = e.getMessage() == null ? "" : e.getMessage();

        if (msg.contains("UNIQUE constraint failed")) {
            return new ValidacaoException(
                    "Já existe um aluno com esse número de processo "
                  + "ou o aluno já tem uma turma associada."
            );
        }

        if (msg.contains("FOREIGN KEY constraint failed")) {
            return new ValidacaoException(
                    "Operação recusada: a turma indicada não existe "
                  + "ou existem registos associados ao aluno."
            );
        }

        return new IllegalStateException("Erro na base de dados.", e);
    }
}
