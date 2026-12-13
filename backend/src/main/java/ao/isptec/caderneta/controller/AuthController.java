package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.security.GuardaDeAcesso;
import ao.isptec.caderneta.dao.UtilizadorDao;
import ao.isptec.caderneta.model.Utilizador;
import ao.isptec.caderneta.security.Autenticacao;
import ao.isptec.caderneta.security.GestorSessoes;
import ao.isptec.caderneta.security.HashSenha;
import ao.isptec.caderneta.security.Sessao;
import ao.isptec.caderneta.util.Http;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

public class AuthController {

    private static final String MSG_CREDENCIAIS = "Utilizador ou palavra-passe incorrectos.";

    // Hash de uma palavra-passe que ninguém usa. Serve para o login demorar o mesmo
    // tempo quando o utilizador não existe, para não revelar quais utilizadores existem.
    private static final String HASH_FALSO = HashSenha.gerar("palavra-passe-que-ninguem-usa");

    private final UtilizadorDao utilizadores;
    private final GestorSessoes sessoes;
    private final Autenticacao autenticacao;

    public AuthController(UtilizadorDao utilizadores, GestorSessoes sessoes) {
        this.utilizadores = utilizadores;
        this.sessoes = sessoes;
        this.autenticacao = new Autenticacao(sessoes);
    }

    public void registar(HttpServer servidor) {
        servidor.createContext("/api/login", Http.seguro(this::login));
        servidor.createContext("/api/logout", Http.seguro(this::logout));
        servidor.createContext("/api/eu", Http.seguro(this::eu));
    }

    private void login(HttpExchange troca) throws IOException {
        if (!Http.metodoPermitido(troca, "POST")) {
            return;
        }

        Map<String, String> campos;
        try {
            campos = Http.lerFormulario(Http.lerCorpo(troca));
        } catch (IllegalArgumentException e) {
            Http.erro(troca, 400, "Pedido inválido.");
            return;
        }

        String username = campos.getOrDefault("username", "").trim();
        String senha = campos.getOrDefault("senha", "");

        if (username.isEmpty() || senha.isEmpty()) {
            Http.erro(troca, 400, "Indique o nome de utilizador e a palavra-passe.");
            return;
        }

        Optional<Utilizador> encontrado = utilizadores.buscarPorUsername(username);

        boolean senhaCerta;
        if (encontrado.isPresent()) {
            senhaCerta = HashSenha.verificar(senha, encontrado.get().getHashPalavraPasse());
        } else {
            HashSenha.verificar(senha, HASH_FALSO);
            senhaCerta = false;
        }

        // Mesma mensagem para utilizador inexistente, palavra-passe errada ou conta desactivada
        if (!senhaCerta || !encontrado.get().isActivo()) {
            Http.erro(troca, 401, MSG_CREDENCIAIS);
            return;
        }

        Sessao sessao = sessoes.criar(encontrado.get());
        troca.getResponseHeaders().add("Set-Cookie",
                Autenticacao.COOKIE + "=" + sessao.token()
                        + "; Path=/; HttpOnly; SameSite=Strict; Max-Age="
                        + sessoes.duracaoEmSegundos());
        Http.json(troca, 200, json(sessao));
    }

    private void logout(HttpExchange troca) throws IOException {
        if (!Http.metodoPermitido(troca, "POST")) {
            return;
        }
        sessoes.terminar(Http.lerCookie(troca, Autenticacao.COOKIE));
        troca.getResponseHeaders().add("Set-Cookie",
                Autenticacao.COOKIE + "=; Path=/; HttpOnly; SameSite=Strict; Max-Age=0");
        Http.json(troca, 200, "{\"mensagem\":\"Sessão terminada.\"}");
    }

    /** Rota protegida de exemplo: diz quem está autenticado. */
    private void eu(HttpExchange troca) throws IOException {
        if (!Http.metodoPermitido(troca, "GET")) {
            return;
        }
        Optional<Sessao> sessao = autenticacao.exigir(troca);
        if (sessao.isEmpty()) {
            return;
        }
        Http.json(troca, 200, json(sessao.get()));
    }

    private static String json(Sessao s) {
        return "{\"id\":" + s.utilizadorId()
                + ",\"username\":" + Http.aspas(s.username())
                + ",\"perfil\":" + Http.aspas(s.perfil().name()) + "}";
    }

     public void registar(HttpServer servidor, GuardaDeAcesso guarda) {
        guarda.registar(servidor, "/api/login", this::login);
        guarda.registar(servidor, "/api/logout", this::logout);
        guarda.registar(servidor, "/api/eu", this::eu);
    }
}
