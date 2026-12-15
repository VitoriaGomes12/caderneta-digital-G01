package ao.isptec.caderneta.model;

import ao.isptec.caderneta.util.ValidacaoException;

import java.time.LocalDate;

/**
 * Entidade Aluno: representa uma linha da tabela "aluno".
 * Herda nome e contacto da Pessoa e acrescenta o que é só do aluno.
 *
 * Todos os dados dos alunos são FICTÍCIOS (Lei n.º 22/11).
 */
public class Aluno extends Pessoa {

    // Long (e não long) porque, antes de guardar na BD, o aluno ainda
    // não tem id: fica null. A BD é que gera o número.
    private Long id;
    private String numeroProcesso;
    private LocalDate dataNascimento;
    // Também pode ser null: o aluno pode existir sem turma.
    // (A ligação às turmas é a tarefa "Associar alunos a turmas", 13-14 Dez.)
    private Long turmaId;

    /**
     * Construtor: cria o aluno já com os valores validados.
     * Usamos os setters lá dentro para a validação ficar num só sítio.
     */
    public Aluno(Long id, String nome, String numeroProcesso,
                 LocalDate dataNascimento, String contacto, Long turmaId) {
        this.id = id;
        setNome(nome);                       // validação herdada da Pessoa
        setNumeroProcesso(numeroProcesso);
        setDataNascimento(dataNascimento);
        setContacto(contacto);               // validação herdada da Pessoa
        setTurmaId(turmaId);
    }

    public Long getId() {
        return id;
    }

    // O id só é definido depois de a BD o gerar (ver AlunoDao.guardar).
    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroProcesso() {
        return numeroProcesso;
    }

    public void setNumeroProcesso(String numeroProcesso) {
        if (numeroProcesso == null || numeroProcesso.isBlank()) {
            throw new ValidacaoException("O número de processo é obrigatório.");
        }
        String limpo = numeroProcesso.trim();
        if (limpo.length() > 20) {
            throw new ValidacaoException("O número de processo não pode ter mais de 20 caracteres.");
        }
        this.numeroProcesso = limpo;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        if (dataNascimento == null) {
            throw new ValidacaoException("A data de nascimento é obrigatória.");
        }
        if (dataNascimento.isAfter(LocalDate.now())) {
            throw new ValidacaoException("A data de nascimento não pode estar no futuro.");
        }
        this.dataNascimento = dataNascimento;
    }

    public Long getTurmaId() {
        return turmaId;
    }

    public void setTurmaId(Long turmaId) {
        if (turmaId != null && turmaId <= 0) {
            throw new ValidacaoException("A turma indicada é inválida.");
        }
        this.turmaId = turmaId;
    }
}
