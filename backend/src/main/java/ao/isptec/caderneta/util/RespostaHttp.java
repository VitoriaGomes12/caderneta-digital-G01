package ao.isptec.caderneta.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Map;

/**
 * Funções de apoio para falar HTTP com o servidor Java puro
 * (com.sun.net.httpserver, que já vem no JDK).
 *
 * Aqui ficam as duas tarefas repetitivas de qualquer rota:
 *   - ler o JSON do pedido e transformá-lo num objecto Java;
 *   - escrever a resposta em JSON, com o código HTTP certo.
 *
 * O JSON é tratado pela biblioteca Jackson (a do guia).
 * NOTA: se o grupo já tem uma classe assim, usa a dela.
 */
public final class RespostaHttp {

    // Um único ObjectMapper para todo o programa (é caro de criar).
    // FAIL_ON_UNKNOWN_PROPERTIES = false: se o frontend enviar um campo
    // a mais, ignoramos em vez de dar erro.
    private static final ObjectMapper JSON = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private static final int MAX_CORPO_BYTES = 100_000;   // 100 KB chegam e sobram

    private RespostaHttp() { }   // só métodos estáticos: ninguém cria objectos desta classe

    /** Lê o corpo do pedido (JSON) e converte-o para o tipo pedido. */
    public static <T> T lerCorpo(HttpExchange troca, Class<T> tipo) throws IOException {
        byte[] bytes = troca.getRequestBody().readAllBytes();
        if (bytes.length == 0) {
            throw new ValidacaoException("O pedido não tem dados.");
        }
        if (bytes.length > MAX_CORPO_BYTES) {
            throw new ValidacaoException("O pedido é demasiado grande.");
        }
        try {
            return JSON.readValue(bytes, tipo);
        } catch (JsonProcessingException e) {
            // JSON mal escrito: erro do cliente (400), sem expor detalhes internos.
            throw new ValidacaoException("JSON inválido.");
        }
    }

    /** Responde com um objecto convertido em JSON. */
    public static void enviarJson(HttpExchange troca, int estado, Object objecto) throws IOException {
        byte[] corpo = JSON.writeValueAsBytes(objecto);
        troca.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        troca.sendResponseHeaders(estado, corpo.length);   // primeiro cabeçalhos, depois corpo
        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(corpo);
        }
    }

    /** Responde só com o código (por exemplo 204: sem conteúdo). */
    public static void enviarVazio(HttpExchange troca, int estado) throws IOException {
        troca.sendResponseHeaders(estado, -1);   // -1 = sem corpo
        troca.close();
    }

    /** Responde com { "erro": "mensagem" }. */
    public static void enviarErro(HttpExchange troca, int estado, String mensagem) throws IOException {
        enviarJson(troca, estado, Map.of("erro", mensagem));
    }
}
