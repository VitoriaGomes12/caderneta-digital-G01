package ao.isptec.caderneta;

import ao.isptec.caderneta.controller.AuthController;
import ao.isptec.caderneta.controller.MenuController;
import ao.isptec.caderneta.controller.UtilizadorController;
import ao.isptec.caderneta.dao.UtilizadorDao;
import ao.isptec.caderneta.dao.UtilizadorDaoMemoria;
import ao.isptec.caderneta.security.Autenticacao;
import ao.isptec.caderneta.security.GestorSessoes;
import ao.isptec.caderneta.security.GuardaDeAcesso;
import ao.isptec.caderneta.security.PoliticaAcesso;
import ao.isptec.caderneta.service.UtilizadorServico;
import ao.isptec.caderneta.util.Http;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Map;

public class App {

    private static final int PORTA = 7070;

    // Tipo de conteúdo por extensão, para o navegador interpretar cada ficheiro
    private static final Map<String, String> TIPOS = Map.of(
            "html", "text/html; charset=UTF-8",
            "css", "text/css; charset=UTF-8",
            "js", "text/javascript; charset=UTF-8",
            "json", "application/json; charset=UTF-8",
            "png", "image/png",
            "jpg", "image/jpeg",
            "svg", "image/svg+xml",
            "ico", "image/x-icon");

    public static void main(String[] args) throws IOException {
        // Descobre onde está a pasta frontend, quer corras a partir
        // da raiz do repo, quer a partir de backend/
        Path pasta = Files.exists(Path.of("frontend"))
                ? Path.of("frontend")
                : Path.of("../frontend");
        Path raiz = pasta.toAbsolutePath().normalize();

        HttpServer servidor = HttpServer.create(new InetSocketAddress(PORTA), 0);

        // Sessões e política de acesso: uma só tabela de regras para toda a API
        GestorSessoes sessoes = new GestorSessoes();
        Autenticacao autenticacao = new Autenticacao(sessoes);
        GuardaDeAcesso guarda = new GuardaDeAcesso(PoliticaAcesso.padrao(), autenticacao);

        // Rota de teste da API: confirma que o backend responde
        guarda.registar(servidor, "/api/saude", troca ->
                responder(troca, 200, "text/plain; charset=UTF-8",
                        "ok".getBytes(StandardCharsets.UTF_8)));

        // Controladores da API
        UtilizadorDao utilizadores = UtilizadorDaoMemoria.comDadosDeTeste();
        new AuthController(utilizadores, sessoes).registar(servidor, guarda);
        new UtilizadorController(new UtilizadorServico(utilizadores, sessoes), autenticacao)
                .registar(servidor, guarda);
        new MenuController(autenticacao).registar(servidor, guarda);

        // Todas as outras rotas servem ficheiros da pasta frontend/
        servidor.createContext("/", Http.seguro(troca -> servirFicheiro(troca, raiz)));

        servidor.start();
        System.out.println("Servidor a correr em http://localhost:" + PORTA);
        System.out.println("A servir ficheiros de: " + raiz);
    }

    private static void servirFicheiro(HttpExchange troca, Path raiz) throws IOException {
        String caminho = troca.getRequestURI().getPath();
        if (caminho.equals("/")) {
            caminho = "/index.html";
        }

        Path ficheiro;
        try {
            ficheiro = raiz.resolve(caminho.substring(1)).normalize();
        } catch (InvalidPathException e) {
            naoEncontrado(troca);
            return;
        }

        // Segurança: o ficheiro tem de estar dentro de frontend/ (impede "../")
        if (!ficheiro.startsWith(raiz) || !Files.isRegularFile(ficheiro)) {
            naoEncontrado(troca);
            return;
        }

        String nome = ficheiro.getFileName().toString();
        String extensao = nome.substring(nome.lastIndexOf('.') + 1).toLowerCase();
        String tipo = TIPOS.getOrDefault(extensao, "application/octet-stream");

        responder(troca, 200, tipo, Files.readAllBytes(ficheiro));
    }

    private static void naoEncontrado(HttpExchange troca) throws IOException {
        responder(troca, 404, "text/plain; charset=UTF-8",
                "Página não encontrada".getBytes(StandardCharsets.UTF_8));
    }

    private static void responder(HttpExchange troca, int codigo, String tipo, byte[] corpo)
            throws IOException {
        troca.getResponseHeaders().set("Content-Type", tipo);
        troca.sendResponseHeaders(codigo, corpo.length);
        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(corpo);
        }
    }
}