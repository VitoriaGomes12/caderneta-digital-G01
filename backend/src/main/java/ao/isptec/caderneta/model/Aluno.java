package ao.isptec.caderneta.model;

import ao.isptec.caderneta.util.ValidacaoException;

import java.time.LocalDate;

/**
 * Entidade Aluno: representa os dados próprios de um aluno.
 *
 * A associação à turma não é guardada nesta classe. É gerida pela tabela
 * aluno_turma, através do AlunoDao, mantendo separadas as responsabilidades.
 *
 * Todos os dados de teste dos alunos devem ser fictícios.
 */
public class Aluno extends Pessoa {

    // Fica null antes da inserção; a base de dados gera o identificador.
    private Long id;

    private String numeroProcesso;
    private LocalDate dataNascimento;

    public Aluno(Long id, String nome, String numeroProcesso,
                 LocalDate dataNascimento, String contacto) {
        this.id = id;
        setNome(nome);
        setNumeroProcesso(numeroProcesso);
        setDataNascimento(dataNascimento);
        setContacto(contacto);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroProcesso() {
        return numeroProcesso;
    }

    public void setNumeroProcesso(String numeroProcesso) {
        if (numeroProcesso == null || numeroProcesso.isBlank()) {
            throw new ValidacaoException(
                    "O número de processo é obrigatório."
            );
        }

        String limpo = numeroProcesso.trim();

        if (limpo.length() > 20) {
            throw new ValidacaoException(
                    "O número de processo não pode ter mais de 20 caracteres."
            );
        }

        this.numeroProcesso = limpo;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        if (dataNascimento == null) {
            throw new ValidacaoException(
                    "A data de nascimento é obrigatória."
            );
        }

        if (dataNascimento.isAfter(LocalDate.now())) {
            throw new ValidacaoException(
                    "A data de nascimento não pode estar no futuro."
            );
        }

        this.dataNascimento = dataNascimento;
    }
}
