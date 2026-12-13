package ao.isptec.caderneta.security;

import ao.isptec.caderneta.util.Http;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Optional;

public class Autenticacao {

    public static final String COOKIE = "sessao";

    private final GestorSessoes sessoes;

    public Autenticacao(GestorSessoes sessoes) {
        this.sessoes = sessoes;
    }

    /** Devolve a sessão do pedido, se houver uma válida. */
    public Optional<Sessao> sessaoDe(HttpExchange troca) {
        return sessoes.obter(Http.lerCookie(troca, COOKIE));
    }

    /** Devolve a sessão; se não existir, já responde 401 e devolve vazio. */
    public Optional<Sessao> exigir(HttpExchange troca) throws IOException {
        Optional<Sessao> sessao = sessaoDe(troca);
        if (sessao.isEmpty()) {
            Http.erro(troca, 401, "Tem de iniciar sessão.");
        }
        return sessao;
    }
}