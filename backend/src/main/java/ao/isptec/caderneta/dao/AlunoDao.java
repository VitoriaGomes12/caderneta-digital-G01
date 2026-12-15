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
 * É a única classe que tem SQL de alunos.
 *
 * COMO A TURMA É GUARDADA (decisão do schema.sql do grupo):
 *   - os dados próprios do aluno ficam em "aluno" (não há coluna turma_id lá);
 *   - a turma fica em "aluno_turma" (aluno_id, turma_id).
 * Para o resto do programa nada muda: o objecto Aluno continua a ter um
 * "turmaId" (pode ser null = aluno sem turma). É ESTE DAO que traduz
 * entre o turmaId do Aluno e a tabela aluno_turma.
 *
 * Cada aluno tem no máximo UMA turma: ao guardar, a associação anterior
 * é apagada e a nova é inserida, tudo na mesma transacção.
 * (NOTA: o schema.sql actual tem PRIMARY KEY (aluno_id, turma_id), que por si
 * só permitiria várias turmas. Quem garante "uma só" é este DAO. Se o grupo
 * quiser que a própria BD o garanta, aluno_id deve ser PRIMARY KEY ou UNIQUE.)
 *
 * SEGURANÇA: usamos sempre PreparedStatement com "?" em vez de juntar
 * texto ao SQL, o que protege contra SQL injection.
 */
public class AlunoDao implements Dao<Aluno> {

    // O SELECT base. A turma vem de uma subconsulta a aluno_turma:
    // se o aluno não tiver turma, o resultado é NULL (e o Aluno fica com turmaId null).
    // Usar uma subconsulta (e não um JOIN) garante UMA linha por aluno.
    private static final String SELECT_ALUNO =
            "SELECT a.id, a.nome, a.numero_processo, a.data_nascimento, a.contacto, "
          + "(SELECT t.turma_id FROM aluno_turma t WHERE t.aluno_id = a.id LIMIT 1) AS turma_id "
          + "FROM aluno a ";

    private final FornecedorLigacao ligacoes;

    public AlunoDao(FornecedorLigacao ligacoes) {
        this.ligacoes = ligacoes;
    }

    // ---------------------------------------------------------------- listar
    @Override
    public List<Aluno> listar() {
        // ativo = 1: os alunos desactivados ("apagados") não aparecem.
        String sql = SELECT_ALUNO + "WHERE a.ativo = 1 ORDER BY a.nome";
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
        String sql = SELECT_ALUNO + "WHERE a.id = ? AND a.ativo = 1";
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
    /**
     * Cria (sem id) ou atualiza (com id) o aluno E a sua turma,
     * numa única transacção: ou grava tudo, ou não grava nada.
     * Exemplo: se a turma não existir, o aluno também não é criado.
     */
    @Override
    public Aluno guardar(Aluno aluno) {
        Long idOriginal = aluno.getId();     // para o repor se algo correr mal
        try (Connection c = ligacoes.obter()) {
            boolean autoCommitOriginal = c.getAutoCommit();
            c.setAutoCommit(false);          // inicia a transacção
            try {
                if (aluno.getId() == null) {
                    inserir(c, aluno);       // sem id: é um aluno novo
                } else {
                    atualizar(c, aluno);     // com id: já existe, atualiza
                }
                substituirTurma(c, aluno.getId(), aluno.getTurmaId());
                c.commit();                  // tudo correu bem: confirma
                return aluno;
            } catch (SQLException | RuntimeException e) {
                aluno.setId(idOriginal);     // o aluno não chegou a existir na BD
                try {
                    c.rollback();            // desfaz tudo o que tinha sido feito
                } catch (SQLException erroRollback) {
                    e.addSuppressed(erroRollback);
                }
                if (e instanceof SQLException) {
                    throw traduzir((SQLException) e);
                }
                throw (RuntimeException) e;  // ex.: NaoEncontradoException
            } finally {
                c.setAutoCommit(autoCommitOriginal);
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    private void inserir(Connection c, Aluno aluno) throws SQLException {
        String sql = "INSERT INTO aluno (nome, numero_processo, data_nascimento, contacto) "
                   + "VALUES (?, ?, ?, ?)";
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
                   + "contacto = ? WHERE id = ? AND ativo = 1";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, aluno);
            ps.setLong(5, aluno.getId());    // o 5.º "?" é o id do WHERE
            int linhas = ps.executeUpdate(); // devolve quantas linhas mudaram
            if (linhas == 0) {
                throw new NaoEncontradoException(MSG_NAO_ENCONTRADO);
            }
        }
    }

    // ------------------------------------------------ desactivação lógica
    /**
     * "Apagar" = desactivar (ativo = 0). A linha e a turma ficam na BD
     * para os registos históricos (ocorrências, medidas) continuarem a
     * referenciar o aluno.
     */
    @Override
    public void apagar(long id) {
        String sql = "UPDATE aluno SET ativo = 0 WHERE id = ? AND ativo = 1";
        try (Connection c = ligacoes.obter();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) {
                throw new NaoEncontradoException(MSG_NAO_ENCONTRADO);
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    // -------------------------------------------- associação do aluno à turma

    /**
     * Define a turma actual de um aluno que já existe (sem mexer nos outros dados).
     * Se já tinha turma, substitui-a. Útil para "Associar alunos a turmas".
     */
    public void definirTurma(long alunoId, long turmaId) {
        try (Connection c = ligacoes.obter()) {
            boolean autoCommitOriginal = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                // Não permitir associar uma turma a um aluno inexistente ou desactivado.
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT 1 FROM aluno WHERE id = ? AND ativo = 1")) {
                    ps.setLong(1, alunoId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new NaoEncontradoException(MSG_NAO_ENCONTRADO);
                        }
                    }
                }
                substituirTurma(c, alunoId, turmaId);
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
                c.setAutoCommit(autoCommitOriginal);
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    /**
     * Devolve a turma actual do aluno. Optional vazio = o aluno não tem turma.
     */
    public Optional<Long> buscarTurmaId(long alunoId) {
        String sql = "SELECT t.turma_id FROM aluno_turma t "
                   + "INNER JOIN aluno a ON a.id = t.aluno_id "
                   + "WHERE t.aluno_id = ? AND a.ativo = 1";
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

    /**
     * Troca a turma do aluno DENTRO de uma transacção já aberta:
     * apaga a associação antiga e, se houver turma nova, insere-a.
     * turmaId null = aluno sem turma (só apaga).
     */
    private void substituirTurma(Connection c, long alunoId, Long turmaId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "DELETE FROM aluno_turma WHERE aluno_id = ?")) {
            ps.setLong(1, alunoId);
            ps.executeUpdate();
        }
        if (turmaId != null) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO aluno_turma (aluno_id, turma_id) VALUES (?, ?)")) {
                ps.setLong(1, alunoId);
                ps.setLong(2, turmaId);
                ps.executeUpdate();          // falha com FOREIGN KEY se a turma não existir
            }
        }
    }

    // ------------------------------------------------------ métodos de apoio

    private static final String MSG_NAO_ENCONTRADO =
            "Aluno não encontrado. Pode já ter sido apagado: atualiza a página e tenta de novo.";

    /** Preenche os 4 parâmetros comuns ao INSERT e ao UPDATE. */
    private void preencher(PreparedStatement ps, Aluno a) throws SQLException {
        ps.setString(1, a.getNome());
        ps.setString(2, a.getNumeroProcesso());
        // O SQLite não tem tipo "data": guardamos como texto AAAA-MM-DD.
        ps.setString(3, a.getDataNascimento().toString());
        ps.setString(4, a.getContacto());    // pode ser null
    }

    /** Converte a linha atual do ResultSet num objecto Aluno (com a turma, se tiver). */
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
            return new ValidacaoException(
                    "Já existe um aluno com esse número de processo. Confirma o número ou usa outro.");
        }
        if (msg.contains("FOREIGN KEY constraint failed")) {
            return new ValidacaoException(
                    "A turma escolhida não existe. Escolhe uma turma da lista ou deixa o campo em branco.");
        }
        // Qualquer outro erro: "erro de base de dados" (a API devolve 500 sem detalhes).
        return new IllegalStateException("Erro na base de dados.", e);
    }
}
