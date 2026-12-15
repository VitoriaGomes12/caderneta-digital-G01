package ao.isptec.caderneta.security;

import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.util.AcessoNegadoException;
import ao.isptec.caderneta.util.ErroHttp;
import ao.isptec.caderneta.util.Http;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Arrays;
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

    /** Exige sessão válida e um dos perfis indicados. Lança 401 (sem sessão) ou 403 (sem permissão). */
    public Sessao exigirPerfil(HttpExchange troca, Perfil... permitidos) {
        Sessao sessao = sessaoDe(troca)
                .orElseThrow(() -> new ErroHttp(401, "Tem de iniciar sessão."));
        if (!Arrays.asList(permitidos).contains(sessao.perfil())) {
            throw new AcessoNegadoException("Não tem permissão para esta acção.");
        }
        return sessao;
    }
}