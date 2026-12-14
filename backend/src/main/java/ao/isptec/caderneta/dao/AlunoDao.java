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
 * Acesso à tabela "aluno". É a única classe que tem SQL de alunos.
 *
 * SEGURANÇA: usamos sempre PreparedStatement com "?" em vez de juntar
 * texto ao SQL. Assim o valor nunca é interpretado como SQL e fica
 * protegido contra SQL injection.
 *
 * Cada método abre a sua ligação e fecha-a no fim (try-with-resources:
 * o que está dentro dos parênteses do "try" é fechado automaticamente).
 */
public class AlunoDao implements Dao<Aluno> {

    // Colunas da tabela, sempre pela mesma ordem, para o mapear() ler certo.
    private static final String COLUNAS =
            "id, nome, numero_processo, data_nascimento, contacto, turma_id";

    private final FornecedorLigacao ligacoes;

    public AlunoDao(FornecedorLigacao ligacoes) {
        this.ligacoes = ligacoes;
    }

    // ---------------------------------------------------------------- listar
    @Override
    public List<Aluno> listar() {
        String sql = "SELECT " + COLUNAS + " FROM aluno WHERE ativo = 1 ORDER BY nome";
        try (Connection c = ligacoes.obter();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Aluno> alunos = new ArrayList<>();
            while (rs.next()) {              // avança linha a linha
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
        String sql = "SELECT " + COLUNAS + " FROM aluno WHERE id = ? AND ativo = 1";
        try (Connection c = ligacoes.obter();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);               // 1 = primeiro "?" do SQL
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();     // não encontrou
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    // --------------------------------------------------------------- guardar
    @Override
    public Aluno guardar(Aluno aluno) {
        try (Connection c = ligacoes.obter()) {
            if (aluno.getId() == null) {
                inserir(c, aluno);           // sem id: é um aluno novo
            } else {
                atualizar(c, aluno);         // com id: já existe, atualiza
            }
            return aluno;
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    private void inserir(Connection c, Aluno aluno) throws SQLException {
        String sql = "INSERT INTO aluno (nome, numero_processo, data_nascimento, contacto, turma_id) "
                   + "VALUES (?, ?, ?, ?, ?)";
        // RETURN_GENERATED_KEYS: pede à BD o id que ela acabou de criar.
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, aluno);
            ps.executeUpdate();              // executa o INSERT
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    aluno.setId(chaves.getLong(1));
                }
            }
        }
    }

    private void atualizar(Connection c, Aluno aluno) throws SQLException {
        String sql = "UPDATE aluno SET nome = ?, numero_processo = ?, data_nascimento = ?, "
                   + "contacto = ?, turma_id = ? WHERE id = ? AND ativo = 1";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, aluno);
            ps.setLong(6, aluno.getId());    // o 6.º "?" é o id do WHERE
            int linhas = ps.executeUpdate(); // devolve quantas linhas mudaram
            if (linhas == 0) {
                throw new NaoEncontradoException("Aluno não encontrado.");
            }
        }
    }

    // ------------------------------------------------ desactivação lógica
    // Mantém a linha na BD para preservar associações e histórico do aluno.
    @Override
    public void apagar(long id) {
        String sql = "UPDATE aluno SET ativo = 0 WHERE id = ? AND ativo = 1";
        try (Connection c = ligacoes.obter();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) {
                throw new NaoEncontradoException("Aluno não encontrado ou já desactivado.");
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    // ------------------------------------------------------ métodos de apoio

    /** Põe os 5 primeiros valores do aluno nos "?" (igual no INSERT e no UPDATE). */
    private void preencher(PreparedStatement ps, Aluno a) throws SQLException {
        ps.setString(1, a.getNome());
        ps.setString(2, a.getNumeroProcesso());
        // O SQLite não tem tipo "data": guardamos como texto AAAA-MM-DD.
        ps.setString(3, a.getDataNascimento().toString());
        ps.setString(4, a.getContacto());    // pode ser null
        if (a.getTurmaId() == null) {
            ps.setNull(5, java.sql.Types.INTEGER);
        } else {
            ps.setLong(5, a.getTurmaId());
        }
    }

    /** Converte a linha atual do ResultSet num objecto Aluno. */
    private Aluno mapear(ResultSet rs) throws SQLException {
        long turma = rs.getLong("turma_id");
        Long turmaId = rs.wasNull() ? null : turma;   // wasNull: a coluna era NULL?
        return new Aluno(
                rs.getLong("id"),
                rs.getString("nome"),
                rs.getString("numero_processo"),
                LocalDate.parse(rs.getString("data_nascimento")),
                rs.getString("contacto"),
                turmaId);
    }

    /**
     * Transforma erros técnicos do SQLite em erros que a API percebe.
     * O utilizador nunca vê o erro interno (regra de segurança do guia).
     */
    private RuntimeException traduzir(SQLException e) {
        String msg = e.getMessage() == null ? "" : e.getMessage();
        if (msg.contains("UNIQUE constraint failed")) {
            return new ValidacaoException("Já existe um aluno com esse número de processo.");
        }
        if (msg.contains("FOREIGN KEY constraint failed")) {
            return new ValidacaoException(
                    "Operação recusada: a turma indicada não existe, "
                  + "ou o aluno tem registos associados (por exemplo, ocorrências).");
        }
        // Qualquer outro erro: "erro de base de dados" (a API devolve 500 sem detalhes).
        return new IllegalStateException("Erro na base de dados.", e);
    }
}
