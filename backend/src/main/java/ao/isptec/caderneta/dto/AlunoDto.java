package ao.isptec.caderneta.dto;

import ao.isptec.caderneta.model.Aluno;

/**
 * DTO (Data Transfer Object): o "formato" do aluno quando viaja em JSON
 * entre o frontend e a API. Não é a entidade Aluno porque:
 *  - a data viaja como texto "AAAA-MM-DD" (mais simples em JSON);
 *  - a turma não faz parte do Aluno: fica na tabela aluno_turma, gerida pelo AlunoDao;
 *  - a API não fica presa à forma como guardamos o aluno na BD.
 *
 * Exemplo do JSON que o frontend envia ao criar um aluno:
 * {
 *   "nome": "Aluno Teste",
 *   "numeroProcesso": "2026-001",
 *   "dataNascimento": "2010-05-14",
 *   "contacto": "900000000",
 *   "turmaId": null
 * }
 */
public record AlunoDto(
        Long id,
        String nome,
        String numeroProcesso,
        String dataNascimento,
        String contacto,
        Long turmaId) {

    /** Converte a entidade Aluno e a sua turma (pode ser null) no formato enviado ao frontend. */
    public static AlunoDto de(Aluno a, Long turmaId) {
        return new AlunoDto(
                a.getId(),
                a.getNome(),
                a.getNumeroProcesso(),
                a.getDataNascimento().toString(),   // LocalDate -> "AAAA-MM-DD"
                a.getContacto(),
                turmaId);
    }

    /** Versão sem turma, mantida para não partir quem já a usava. */
    public static AlunoDto de(Aluno a) {
        return de(a, null);
    }
}