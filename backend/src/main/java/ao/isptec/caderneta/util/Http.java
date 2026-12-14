package ao.isptec.caderneta.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Http {

    private static final int MAX_CORPO = 10_000;   // bytes

    private Http() {
    }

    /** Envolve um tratador: ErroHttp vira a resposta com o seu código; o resto vira 500. */
    public static HttpHandler seguro(HttpHandler tratador) {
        return troca -> {
            try {
                tratador.handle(troca);
            } catch (ErroHttp e) {
                try {
                    erro(troca, e.getCodigo(), e.getMessage());
                } catch (IOException ignorada) {
                    // a resposta já tinha sido iniciada
                }
            } catch (Exception e) {
                System.err.println("Erro em " + troca.getRequestURI().getPath() + ": " + e);
                try {
                    erro(troca, 500, "Erro interno do servidor.");
                } catch (IOException ignorada) {
                    // a resposta já tinha sido iniciada
                }
            } finally {
                troca.close();
            }
        };
    }

    /** Devolve true se o método HTTP é o esperado; senão responde 405. */
    public static boolean metodoPermitido(HttpExchange troca, String metodo) throws IOException {
        if (metodo.equals(troca.getRequestMethod())) {
            return true;
        }
        troca.getResponseHeaders().set("Allow", metodo);
        erro(troca, 405, "Método não permitido.");
        return false;
    }

    public static String lerCorpo(HttpExchange troca) throws IOException {
        byte[] bytes = troca.getRequestBody().readNBytes(MAX_CORPO + 1);
        if (bytes.length > MAX_CORPO) {
            throw new IllegalArgumentException("Pedido demasiado grande.");
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /** Lê "a=1&b=2" (formulário) para um mapa, já descodificado. */
    public static Map<String, String> lerFormulario(String corpo) {
        Map<String, String> campos = new HashMap<>();
        if (corpo == null || corpo.isBlank()) {
            return campos;
        }
        for (String par : corpo.split("&")) {
            int i = par.indexOf('=');
            String chave = i < 0 ? par : par.substring(0, i);
            String valor = i < 0 ? "" : par.substring(i + 1);
            campos.put(URLDecoder.decode(chave, StandardCharsets.UTF_8),
                       URLDecoder.decode(valor, StandardCharsets.UTF_8));
        }
        return campos;
    }

    /**
     * Lê os campos do pedido, quer venham em JSON (Content-Type: application/json)
     * quer em formulário (campo=valor&campo=valor). Só aceita valores simples.
     * Lança IllegalArgumentException se o corpo for inválido ou grande demais.
     */
    public static Map<String, String> lerCampos(HttpExchange troca) throws IOException {
        String corpo = lerCorpo(troca);
        String tipo = troca.getRequestHeaders().getFirst("Content-Type");

        if (tipo == null || !tipo.toLowerCase().contains("application/json")) {
            return lerFormulario(corpo);
        }

        Map<String, String> campos = new HashMap<>();
        try {
            JsonElement raiz = JsonParser.parseString(corpo);
            if (!raiz.isJsonObject()) {
                throw new IllegalArgumentException("O corpo JSON tem de ser um objecto.");
            }
            for (Map.Entry<String, JsonElement> entrada : raiz.getAsJsonObject().entrySet()) {
                if (entrada.getValue().isJsonPrimitive()) {
                    campos.put(entrada.getKey(), entrada.getValue().getAsString());
                }
            }
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("JSON inválido.");
        }
        return campos;
    }

    public static String lerCookie(HttpExchange troca, String nome) {
        List<String> cabecalhos = troca.getRequestHeaders().get("Cookie");
        if (cabecalhos == null) {
            return null;
        }
        for (String cabecalho : cabecalhos) {
            for (String parte : cabecalho.split(";")) {
                String p = parte.trim();
                int i = p.indexOf('=');
                if (i > 0 && p.substring(0, i).equals(nome)) {
                    return p.substring(i + 1);
                }
            }
        }
        return null;
    }

    public static void enviar(HttpExchange troca, int codigo, String tipo, String corpo)
            throws IOException {
        byte[] bytes = corpo.getBytes(StandardCharsets.UTF_8);
        troca.getResponseHeaders().set("Content-Type", tipo);
        troca.getResponseHeaders().set("Cache-Control", "no-store");
        troca.sendResponseHeaders(codigo, bytes.length);
        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(bytes);
        }
    }

    public static void json(HttpExchange troca, int codigo, String json) throws IOException {
        enviar(troca, codigo, "application/json; charset=UTF-8", json);
    }

    public static void erro(HttpExchange troca, int codigo, String mensagem) throws IOException {
        json(troca, codigo, "{\"erro\":" + aspas(mensagem) + "}");
    }

    /** Põe um texto entre aspas para JSON, escapando os caracteres especiais. */
    public static String aspas(String texto) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : texto.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }
}