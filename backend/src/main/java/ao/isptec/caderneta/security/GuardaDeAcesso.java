package ao.isptec.caderneta.security;

import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.util.AcessoNegadoException;
import ao.isptec.caderneta.util.ErroHttp;
import ao.isptec.caderneta.util.Http;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.util.Optional;

public class GuardaDeAcesso {

    private final PoliticaAcesso politica;
    private final Autenticacao autenticacao;

    public GuardaDeAcesso(PoliticaAcesso politica, Autenticacao autenticacao) {
        this.politica = politica;
        this.autenticacao = autenticacao;
    }

    /** Regista uma rota da API já protegida pela política e com tratamento de erros. */
    public void registar(HttpServer servidor, String caminho, HttpHandler tratador) {
        servidor.createContext(caminho, Http.seguro(proteger(tratador)));
    }

    private HttpHandler proteger(HttpHandler tratador) {
        return troca -> {
            String caminho = troca.getRequestURI().getPath();
            Optional<Perfil> perfil = autenticacao.sessaoDe(troca).map(Sessao::perfil);

            switch (politica.avaliar(caminho, troca.getRequestMethod(), perfil)) {
                case NAO_AUTENTICADO -> throw new ErroHttp(401, "Tem de iniciar sessão.");
                case PROIBIDO -> throw new AcessoNegadoException("Não tem permissão para esta acção.");
                case PERMITIDO -> tratador.handle(troca);
            }
        };
    }
}
