
package ao.isptec.caderneta.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Funções de apoio para comunicar com o servidor HTTP.
 *
 * Responsabilidades:
 * - Ler o JSON recebido e transformá-lo num objecto Java.
 * - Converter objectos Java em JSON para enviar ao frontend.
 * - Enviar respostas HTTP com o código de estado adequado.
 *
 * O JSON é tratado pela biblioteca Gson.
 */
public final class RespostaHttp {

    // Uma única instância de Gson para todo o programa.
    // serializeNulls() permite incluir campos com valor null no JSON.
    private static final Gson GSON = new GsonBuilder()
            .serializeNulls()
            .create();

    private static final int MAX_CORPO_BYTES = 100_000; // 100 KB

    // Impede a criação de objectos desta classe.
    private RespostaHttp() { }

    /**
     * Lê o corpo do pedido e converte o JSON para o tipo Java indicado.
     */
    public static <T> T lerCorpo(HttpExchange troca, Class<T> tipo)
            throws IOException {

        byte[] bytes = troca.getRequestBody().readAllBytes();

        if (bytes.length == 0) {
            throw new ValidacaoException(
                    "O pedido veio sem dados. Preenche os campos e tenta de novo."
            );
        }

        if (bytes.length > MAX_CORPO_BYTES) {
            throw new ValidacaoException(
                    "Os dados enviados são demasiado grandes. Reduz o texto e tenta de novo."
            );
        }

        try {
            T objecto = GSON.fromJson(
                    new String(bytes, StandardCharsets.UTF_8),
                    tipo
            );

            if (objecto == null) {
                throw new ValidacaoException(
                        "O pedido veio sem dados. Preenche os campos e tenta de novo."
                );
            }

            return objecto;

        } catch (JsonParseException e) {
            throw new ValidacaoException(
                    "Os dados enviados não estão num formato válido. Atualiza a página e tenta de novo."
            );
        }
    }

    /**
     * Converte um objecto Java em JSON e envia a resposta.
     */
    public static void enviarJson(
            HttpExchange troca,
            int estado,
            Object objecto
    ) throws IOException {

        byte[] corpo = GSON.toJson(objecto)
                .getBytes(StandardCharsets.UTF_8);

        troca.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=utf-8"
        );

        troca.sendResponseHeaders(estado, corpo.length);

        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(corpo);
        }
    }

    /**
     * Envia uma resposta sem conteúdo.
     */
    public static void enviarVazio(HttpExchange troca, int estado)
            throws IOException {

        troca.sendResponseHeaders(estado, -1);
        troca.close();
    }

    /**
     * Envia uma mensagem de erro em formato JSON.
     */
    public static void enviarErro(
            HttpExchange troca,
            int estado,
            String mensagem
    ) throws IOException {

        enviarJson(troca, estado, Map.of("erro", mensagem));
    }
}
