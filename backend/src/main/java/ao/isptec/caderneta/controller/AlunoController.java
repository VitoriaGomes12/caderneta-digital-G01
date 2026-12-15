package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.dto.AlunoDto;
import ao.isptec.caderneta.service.AlunoService;
import ao.isptec.caderneta.util.NaoEncontradoException;
import ao.isptec.caderneta.util.RespostaHttp;
import ao.isptec.caderneta.util.ValidacaoException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;

/**
 * Rotas (endpoints) da API de alunos, em Java puro (com.sun.net.httpserver).
 * Só trata de HTTP e JSON: lê o pedido, chama o serviço e devolve a resposta.
 *
 *   GET    /api/alunos        -> lista todos            (200)
 *   GET    /api/alunos/{id}   -> um aluno               (200 ou 404)
 *   POST   /api/alunos        -> cria                   (201 ou 400)
 *   PUT    /api/alunos/{id}   -> atualiza               (200, 400 ou 404)
 *   DELETE /api/alunos/{id}   -> desactiva logicamente  (204 ou 404)
 *
 * COMO FUNCIONA o servidor Java puro: não tem "rotas com {id}" como o
 * Javalin. Registamos UM "contexto" no caminho /api/alunos, que recebe
 * tudo o que começa por isso, e nós separamos à mão o método (GET, POST...)
 * e o id.
 *
 * Os erros são convertidos aqui em respostas HTTP:
 *   ValidacaoException -> 400 | NaoEncontradoException -> 404 | outros -> 500
 */
public class AlunoController {

    private static final String BASE = "/api/alunos";

    private final AlunoService servico;

    public AlunoController(AlunoService servico) {
        this.servico = servico;
    }

    /** Liga a rota ao servidor. Chama-se uma vez no arranque (Main). */
    public void registar(HttpServer servidor) {
        // TODO(A): quando existir o filtro de perfis (13-14 Dez), verificar
        // aqui, antes de tratar() (a sessão vem do cookie do pedido).
        servidor.createContext(BASE, this::tratar);
    }

    /** Ponto de entrada de todos os pedidos a /api/alunos... */
    private void tratar(HttpExchange troca) throws IOException {
        try {
            despachar(troca);
        } catch (ValidacaoException e) {
            RespostaHttp.enviarErro(troca, 400, e.getMessage());
        } catch (NaoEncontradoException e) {
            RespostaHttp.enviarErro(troca, 404, e.getMessage());
        } catch (Exception e) {
            // Erro inesperado: guardamos o detalhe no log do servidor,
            // mas ao utilizador só dizemos algo genérico (segurança).
            e.printStackTrace();
            RespostaHttp.enviarErro(troca, 500, "Erro interno do servidor.");
        } finally {
            troca.close();   // garante que a ligação fecha sempre
        }
    }

    /** Decide o que fazer conforme o método HTTP e o caminho. */
    private void despachar(HttpExchange troca) throws IOException {
        String metodo = troca.getRequestMethod();
        // Tudo o que vem depois de /api/alunos: "" ou "/5" ou "/5/"
        String resto = troca.getRequestURI().getPath().substring(BASE.length());
        if (resto.endsWith("/")) {
            resto = resto.substring(0, resto.length() - 1);   // aceita barra final
        }

        if (resto.isEmpty()) {                       // /api/alunos
            switch (metodo) {
                case "GET" -> RespostaHttp.enviarJson(troca, 200, servico.listar());
                case "POST" -> {
                    AlunoDto criado = servico.criar(RespostaHttp.lerCorpo(troca, AlunoDto.class));
                    RespostaHttp.enviarJson(troca, 201, criado);        // 201 = Created
                }
                default -> metodoNaoPermitido(troca);
            }
        } else if (resto.startsWith("/")) {          // /api/alunos/{id}
            long id = lerId(resto.substring(1));
            switch (metodo) {
                case "GET" -> RespostaHttp.enviarJson(troca, 200, servico.obter(id));
                case "PUT" -> RespostaHttp.enviarJson(troca, 200,
                        servico.atualizar(id, RespostaHttp.lerCorpo(troca, AlunoDto.class)));
                case "DELETE" -> {
                    servico.apagar(id); // UPDATE ativo=0; não remove a linha nem o histórico
                    RespostaHttp.enviarVazio(troca, 204);               // 204 = sem conteúdo
                }
                default -> metodoNaoPermitido(troca);
            }
        } else {                                     // ex.: /api/alunosXYZ
            throw new NaoEncontradoException("Rota não encontrada.");
        }
    }

    private void metodoNaoPermitido(HttpExchange troca) throws IOException {
        RespostaHttp.enviarErro(troca, 405, "Método não permitido.");
    }

    /** Garante que o id do endereço é um número. */
    private long lerId(String texto) {
        try {
            return Long.parseLong(texto);
        } catch (NumberFormatException e) {
            throw new ValidacaoException("O id tem de ser um número.");
        }
    }
}
