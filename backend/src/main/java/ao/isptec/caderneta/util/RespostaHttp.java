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
 * Funções de apoio para falar HTTP com o servidor Java puro
 * (com.sun.net.httpserver, que já vem no JDK).
 *
 * Aqui ficam as duas tarefas repetitivas de qualquer rota:
 *   - ler o JSON do pedido e transformá-lo num objecto Java;
 *   - escrever a resposta em JSON, com o código HTTP certo.
 *
 * O JSON é tratado pela biblioteca Gson, a mesma que o App.java já usa
 * para os cursos (por isso não é preciso acrescentar dependências ao pom.xml).
 */
public final class RespostaHttp {

    // Um único Gson para todo o programa.
    // serializeNulls(): os campos vazios saem como "campo": null no JSON
    // (por defeito o Gson omitia-os), para o frontend receber sempre os mesmos campos.
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    private static final int MAX_CORPO_BYTES = 100_000;   // 100 KB chegam e sobram

    private RespostaHttp() { }   // só métodos estáticos: ninguém cria objectos desta classe

    /** Lê o corpo do pedido (JSON) e converte-o para o tipo pedido. */
    public static <T> T lerCorpo(HttpExchange troca, Class<T> tipo) throws IOException {
        byte[] bytes = troca.getRequestBody().readAllBytes();
        if (bytes.length == 0) {
            throw new ValidacaoException("O pedido veio sem dados. Preenche os campos e tenta de novo.");
        }
        if (bytes.length > MAX_CORPO_BYTES) {
            throw new ValidacaoException("Os dados enviados são demasiado grandes. Reduz o texto e tenta de novo.");
        }
        try {
            T objecto = GSON.fromJson(new String(bytes, StandardCharsets.UTF_8), tipo);
            if (objecto == null) {   // por exemplo, o corpo era apenas "null"
                throw new ValidacaoException("O pedido veio sem dados. Preenche os campos e tenta de novo.");
            }
            return objecto;
        } catch (JsonParseException e) {
            // JSON mal escrito ou com tipos errados (ex.: "turmaId": "abc"):
            // erro do cliente (400), sem expor detalhes internos.
            throw new ValidacaoException(
                    "Os dados enviados não estão num formato válido. Atualiza a página e tenta de novo.");
        }
    }

    /** Responde com um objecto convertido em JSON. */
    public static void enviarJson(HttpExchange troca, int estado, Object objecto) throws IOException {
        byte[] corpo = GSON.toJson(objecto).getBytes(StandardCharsets.UTF_8);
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
