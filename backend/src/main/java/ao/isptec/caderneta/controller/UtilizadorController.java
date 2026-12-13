package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.security.GuardaDeAcesso;
import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.model.Utilizador;
import ao.isptec.caderneta.security.Autenticacao;
import ao.isptec.caderneta.security.Sessao;
import ao.isptec.caderneta.service.UtilizadorServico;
import ao.isptec.caderneta.util.ErroHttp;
import ao.isptec.caderneta.util.Http;
import ao.isptec.caderneta.util.NaoEncontradoException;
import ao.isptec.caderneta.util.ValidacaoException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class UtilizadorController {

    private static final String BASE = "/api/utilizadores";

    private final UtilizadorServico servico;
    private final Autenticacao autenticacao;

    public UtilizadorController(UtilizadorServico servico, Autenticacao autenticacao) {
        this.servico = servico;
        this.autenticacao = autenticacao;
    }

    public void registar(HttpServer servidor) {
        servidor.createContext(BASE, Http.seguro(this::tratar));
    }

    private void tratar(HttpExchange troca) throws IOException {
        // Só o perfil ADMIN passa daqui (401 sem sessão, 403 com outro perfil)
        Sessao admin = autenticacao.exigirPerfil(troca, Perfil.ADMIN);

        String resto = troca.getRequestURI().getPath().substring(BASE.length());
        String metodo = troca.getRequestMethod();

        if (resto.isEmpty() || resto.equals("/")) {
            colecao(troca, metodo);
        } else if (resto.startsWith("/")) {
            item(troca, metodo, lerId(resto.substring(1)), admin.utilizadorId());
        } else {
            throw new NaoEncontradoException("Recurso não encontrado.");
        }
    }

    private void colecao(HttpExchange troca, String metodo) throws IOException {
        switch (metodo) {
            case "GET" -> Http.json(troca, 200, jsonLista(servico.listar()));
            case "POST" -> {
                Map<String, String> c = campos(troca);
                Utilizador criado = servico.criar(
                        c.get("nome"), c.get("username"), c.get("senha"), c.get("perfil"));
                Http.json(troca, 201, json(criado));
            }
            default -> naoPermitido(troca, "GET, POST");
        }
    }

    private void item(HttpExchange troca, String metodo, long id, long idDoAdmin)
            throws IOException {
        switch (metodo) {
            case "GET" -> Http.json(troca, 200, json(servico.obter(id)));
            case "PUT" -> {
                Map<String, String> c = campos(troca);
                Utilizador editado = servico.editar(id, c.get("nome"), c.get("username"),
                        c.get("senha"), c.get("perfil"), c.get("activo"), idDoAdmin);
                Http.json(troca, 200, json(editado));
            }
            case "DELETE" -> Http.json(troca, 200, json(servico.desactivar(id, idDoAdmin)));
            default -> naoPermitido(troca, "GET, PUT, DELETE");
        }
    }

    private static long lerId(String texto) {
        try {
            return Long.parseLong(texto);
        } catch (NumberFormatException e) {
            throw new NaoEncontradoException("Utilizador não encontrado.");
        }
    }

    private static Map<String, String> campos(HttpExchange troca) throws IOException {
        try {
            return Http.lerFormulario(Http.lerCorpo(troca));
        } catch (IllegalArgumentException e) {
            throw new ValidacaoException("Pedido inválido.");
        }
    }

    private static void naoPermitido(HttpExchange troca, String permitidos) {
        troca.getResponseHeaders().set("Allow", permitidos);
        throw new ErroHttp(405, "Método não permitido.");
    }

    /** Nunca inclui o hash da palavra-passe. */
    private static String json(Utilizador u) {
        return "{\"id\":" + u.getId()
                + ",\"nome\":" + Http.aspas(u.getNome())
                + ",\"username\":" + Http.aspas(u.getUsername())
                + ",\"perfil\":" + Http.aspas(u.getPerfil().name())
                + ",\"activo\":" + u.isActivo() + "}";
    }

    private static String jsonLista(List<Utilizador> lista) {
        return lista.stream().map(UtilizadorController::json)
                .collect(Collectors.joining(",", "[", "]"));
    }

    public void registar(HttpServer servidor, GuardaDeAcesso guarda) {
        guarda.registar(servidor, BASE, this::tratar);
    }
}