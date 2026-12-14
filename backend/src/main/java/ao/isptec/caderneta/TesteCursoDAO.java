
package ao.isptec.caderneta;

import ao.isptec.caderneta.dao.CursoDAO;
import ao.isptec.caderneta.model.Curso;

public class TesteCursoDAO {

    public static void main(String[] args) {

        CursoDAO dao = new CursoDAO();

        try {
            // 1. Cadastrar um curso
          int id = -1;

        for (Curso c : dao.listarTodos()) {
            if (c.getNome().equals("Engenharia Informática")
                    || c.getNome().equals("Engenharia Informática e Sistemas")) {
                id = c.getId();
                break;
            }
        }

if (id == -1) {
    System.out.println("Curso não encontrado!");
    return;
}

System.out.println("Curso encontrado com ID: " + id);

            System.out.println("Curso cadastrado com ID: " + id);

            // 2. Listar cursos
            System.out.println("\nLista de cursos:");

            for (Curso c : dao.listarTodos()) {
                System.out.println(c.getId() + " - " + c.getNome());
            }

            // 3. Actualizar curso
            Curso cursoAtualizado = new Curso(
                id, "Engenharia Informática e Sistemas"
            );

            boolean atualizado = dao.atualizar(cursoAtualizado);

            if (atualizado) {
                System.out.println("\nCurso actualizado com sucesso!");
            } else {
                System.out.println("\nNão foi possível actualizar o curso.");
            }

            // 4. Listar novamente
            System.out.println("\nLista após actualização:");

            for (Curso c : dao.listarTodos()) {
                System.out.println(c.getId() + " - " + c.getNome());
            }

                        // 5. Eliminar curso
            boolean eliminado = dao.eliminar(id);

            if (eliminado) {
                System.out.println("\nCurso eliminado com sucesso!");
            } else {
                System.out.println("\nNão foi possível eliminar o curso.");
            }

            // 6. Listar novamente
            System.out.println("\nLista após eliminação:");

            for (Curso c : dao.listarTodos()) {
                System.out.println(c.getId() + " - " + c.getNome());
            }

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}
