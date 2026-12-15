package ao.isptec.caderneta.dto;

import ao.isptec.caderneta.model.Aluno;

/**
 * DTO (Data Transfer Object): o "formato" do aluno quando viaja em JSON
 * entre o frontend e a API. Não é a entidade Aluno porque:
 *  - a data viaja como texto "AAAA-MM-DD" (mais simples em JSON);
 *  - a API não fica presa à forma como guardamos o aluno na BD.
 *
 * "record" (Java 17): classe só para guardar dados. O Java cria sozinho
 * o construtor e os métodos nome(), id()...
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

    /** Converte a entidade Aluno (vinda da BD) neste formato para enviar ao frontend. */
    public static AlunoDto de(Aluno a) {
        return new AlunoDto(
                a.getId(),
                a.getNome(),
                a.getNumeroProcesso(),
                a.getDataNascimento().toString(),   // LocalDate -> "AAAA-MM-DD"
                a.getContacto(),
                a.getTurmaId());
    }
}
