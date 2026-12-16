package ao.isptec.caderneta;

import ao.isptec.caderneta.controller.AuthController;
import ao.isptec.caderneta.controller.IntervenienteController;
import ao.isptec.caderneta.dao.IntervenienteDao;
import ao.isptec.caderneta.service.IntervenienteService;
import ao.isptec.caderneta.controller.MenuController;
import ao.isptec.caderneta.controller.UtilizadorController;
import ao.isptec.caderneta.dao.CursoDAO;
import ao.isptec.caderneta.dao.UtilizadorDao;
import ao.isptec.caderneta.dao.UtilizadorDaoMemoria;
import ao.isptec.caderneta.database.ConexaoBD;
import ao.isptec.caderneta.database.InicializadorBD;
import ao.isptec.caderneta.model.Curso;
import ao.isptec.caderneta.security.Autenticacao;
import ao.isptec.caderneta.security.GestorSessoes;
import ao.isptec.caderneta.security.GuardaDeAcesso;
import ao.isptec.caderneta.security.PoliticaAcesso;
import ao.isptec.caderneta.service.UtilizadorServico;
import ao.isptec.caderneta.util.Http;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.List;
import java.util.Map;

public class App {

    private static final int PORTA = 7070;

    private static final Map<String, String> TIPOS = Map.of(
            "html", "text/html; charset=UTF-8",
            "css", "text/css; charset=UTF-8",
            "js", "text/javascript; charset=UTF-8",
            "json", "application/json; charset=UTF-8",
            "png", "image/png",
            "jpg", "image/jpeg",
            "svg", "image/svg+xml",
            "ico", "image/x-icon"
    );

    private static final Gson gson = new Gson();
    private static final CursoDAO cursoDAO = new CursoDAO();

    public static void main(String[] args) throws IOException {

        InicializadorBD.inicializar();

        Path pasta = Files.exists(Path.of("frontend"))
                ? Path.of("frontend")
                : Path.of("../frontend");

        Path raiz = pasta.toAbsolutePath().normalize();

        HttpServer servidor = HttpServer.create(
                new InetSocketAddress(PORTA), 0
        );

        // SESSÕES E POLÍTICA DE ACESSO: uma só tabela de regras para toda a API.
        // Quem acrescentar uma rota nova usa guarda.registar(...) e põe a regra
        // em PoliticaAcesso.padrao(). Rota sem regra é negada.
        GestorSessoes sessoes = new GestorSessoes();
        Autenticacao autenticacao = new Autenticacao(sessoes);
        GuardaDeAcesso guarda = new GuardaDeAcesso(PoliticaAcesso.padrao(), autenticacao);

        // LOGIN, UTILIZADORES E MENU
        UtilizadorDao utilizadores = UtilizadorDaoMemoria.comDadosDeTeste();
        new AuthController(utilizadores, sessoes).registar(servidor, guarda);
        new UtilizadorController(new UtilizadorServico(utilizadores, sessoes), autenticacao)
                .registar(servidor, guarda);
        new MenuController(autenticacao).registar(servidor, guarda);

        // API DE INTERVENIENTES (associação à ocorrência será integrada com o módulo de ocorrências)
        new IntervenienteController(new IntervenienteService(new IntervenienteDao()))
                .registar(servidor, guarda);

        // API DE CURSOS: GET, POST, PUT E DELETE
        guarda.registar(servidor, "/api/cursos", troca -> {

            String metodo = troca.getRequestMethod();
            String caminho = troca.getRequestURI().getPath();
            String sufixo = caminho.substring("/api/cursos".length());

            try {

                // GET: listar cursos
                if (metodo.equals("GET")
                        && (sufixo.isEmpty() || sufixo.equals("/"))) {

                    List<Curso> cursos = cursoDAO.listarTodos();

                    responder(troca, 200, "application/json; charset=UTF-8",
                            gson.toJson(cursos).getBytes(StandardCharsets.UTF_8));

                // POST: cadastrar curso
                } else if (metodo.equals("POST")
                        && (sufixo.isEmpty() || sufixo.equals("/"))) {

                    String corpo = new String(
                            troca.getRequestBody().readAllBytes(),
                            StandardCharsets.UTF_8
                    );

                    JsonObject dados = gson.fromJson(corpo, JsonObject.class);

                    if (dados == null || !dados.has("nome")
                            || dados.get("nome").isJsonNull()) {
                        responder(troca, 400, "application/json; charset=UTF-8",
                                gson.toJson(Map.of("erro", "O nome do curso é obrigatório."))
                                        .getBytes(StandardCharsets.UTF_8));
                        return;
                    }

                    String nome = dados.get("nome").getAsString().trim();

                    if (nome.isEmpty()) {
                        responder(troca, 400, "application/json; charset=UTF-8",
                                gson.toJson(Map.of("erro", "O nome do curso é obrigatório."))
                                        .getBytes(StandardCharsets.UTF_8));
                        return;
                    }

                    int id = cursoDAO.cadastrar(new Curso(nome));

                    responder(troca, 201, "application/json; charset=UTF-8",
                            gson.toJson(Map.of(
                                    "id", id,
                                    "mensagem", "Curso cadastrado com sucesso!"
                            )).getBytes(StandardCharsets.UTF_8));

                // PUT: actualizar curso
                } else if (metodo.equals("PUT")
                        && !sufixo.isEmpty() && !sufixo.equals("/")) {

                    int id = Integer.parseInt(sufixo.replace("/", ""));

                    String corpo = new String(
                            troca.getRequestBody().readAllBytes(),
                            StandardCharsets.UTF_8
                    );

                    JsonObject dados = gson.fromJson(corpo, JsonObject.class);

                    if (dados == null || !dados.has("nome")
                            || dados.get("nome").isJsonNull()) {
                        responder(troca, 400, "application/json; charset=UTF-8",
                                gson.toJson(Map.of("erro", "O nome do curso é obrigatório."))
                                        .getBytes(StandardCharsets.UTF_8));
                        return;
                    }

                    String nome = dados.get("nome").getAsString().trim();

                    if (nome.isEmpty()) {
                        responder(troca, 400, "application/json; charset=UTF-8",
                                gson.toJson(Map.of("erro", "O nome do curso é obrigatório."))
                                        .getBytes(StandardCharsets.UTF_8));
                        return;
                    }

                    boolean atualizado = cursoDAO.atualizar(
                            new Curso(id, nome)
                    );

                    if (atualizado) {
                        responder(troca, 200, "application/json; charset=UTF-8",
                                gson.toJson(Map.of("mensagem", "Curso actualizado com sucesso!"))
                                        .getBytes(StandardCharsets.UTF_8));
                    } else {
                        responder(troca, 404, "application/json; charset=UTF-8",
                                gson.toJson(Map.of("erro", "Curso não encontrado."))
                                        .getBytes(StandardCharsets.UTF_8));
                    }

                // DELETE: eliminar curso
                } else if (metodo.equals("DELETE")
                        && !sufixo.isEmpty() && !sufixo.equals("/")) {

                    int id = Integer.parseInt(sufixo.replace("/", ""));

                    boolean eliminado = cursoDAO.eliminar(id);

                    if (eliminado) {
                        responder(troca, 200, "application/json; charset=UTF-8",
                                gson.toJson(Map.of("mensagem", "Curso eliminado com sucesso!"))
                                        .getBytes(StandardCharsets.UTF_8));
                    } else {
                        responder(troca, 404, "application/json; charset=UTF-8",
                                gson.toJson(Map.of("erro", "Curso não encontrado."))
                                        .getBytes(StandardCharsets.UTF_8));
                    }

                } else {
                    responder(troca, 405, "application/json; charset=UTF-8",
                            gson.toJson(Map.of("erro", "Método ou endereço não permitido."))
                                    .getBytes(StandardCharsets.UTF_8));
                }

            } catch (NumberFormatException e) {

                responder(troca, 400, "application/json; charset=UTF-8",
                        gson.toJson(Map.of("erro", "ID inválido."))
                                .getBytes(StandardCharsets.UTF_8));

            } catch (SQLException e) {

                responder(troca, 500, "application/json; charset=UTF-8",
                        gson.toJson(Map.of("erro", e.getMessage()))
                                .getBytes(StandardCharsets.UTF_8));

            } catch (Exception e) {

                responder(troca, 400, "application/json; charset=UTF-8",
                        gson.toJson(Map.of("erro", "Pedido inválido."))
                                .getBytes(StandardCharsets.UTF_8));
            }
        });

        // ROTA DE SAÚDE (pública)
        guarda.registar(servidor, "/api/saude", troca ->
                responder(troca, 200, "text/plain; charset=UTF-8",
                        "ok".getBytes(StandardCharsets.UTF_8))
        );

        // TESTAR LIGAÇÃO À BASE DE DADOS (só ADMIN)
        guarda.registar(servidor, "/api/bd", troca -> {

            try (Connection conexao = ConexaoBD.conectar()) {

                responder(troca, 200, "text/plain; charset=UTF-8",
                        "Ligação à base de dados estabelecida com sucesso!"
                                .getBytes(StandardCharsets.UTF_8));

            } catch (SQLException e) {

                responder(troca, 500, "text/plain; charset=UTF-8",
                        ("Erro na ligação à base de dados: " + e.getMessage())
                                .getBytes(StandardCharsets.UTF_8));
            }
        });

        // LISTAR TABELAS DA BASE DE DADOS (só ADMIN)
        guarda.registar(servidor, "/api/tabelas", troca -> {

            String sql = """
                    SELECT name
                    FROM sqlite_master
                    WHERE type = 'table'
                    AND name NOT LIKE 'sqlite_%'
                    ORDER BY name
                    """;

            try (Connection conexao = ConexaoBD.conectar();
                 PreparedStatement stmt = conexao.prepareStatement(sql);
                 ResultSet resultado = stmt.executeQuery()) {

                StringBuilder tabelas = new StringBuilder();

                while (resultado.next()) {
                    tabelas.append(resultado.getString("name")).append("\n");
                }

                responder(troca, 200, "text/plain; charset=UTF-8",
                        tabelas.toString().getBytes(StandardCharsets.UTF_8));

            } catch (SQLException e) {

                responder(troca, 500, "text/plain; charset=UTF-8",
                        e.getMessage().getBytes(StandardCharsets.UTF_8));
            }
        });

        // SERVIR FICHEIROS DO FRONTEND
        servidor.createContext("/", Http.seguro(troca -> servirFicheiro(troca, raiz)));

        servidor.start();

        System.out.println("Servidor a correr em http://localhost:" + PORTA);
        System.out.println("A servir ficheiros de: " + raiz);
    }

    private static void servirFicheiro(HttpExchange troca, Path raiz)
            throws IOException {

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

        if (!ficheiro.startsWith(raiz) || !Files.isRegularFile(ficheiro)) {
            naoEncontrado(troca);
            return;
        }

        String nome = ficheiro.getFileName().toString();
        String extensao = nome.substring(nome.lastIndexOf('.') + 1).toLowerCase();
        String tipo = TIPOS.getOrDefault(extensao, "application/octet-stream");

        responder(troca, 200, tipo, Files.readAllBytes(ficheiro));
    }

    private static void naoEncontrado(HttpExchange troca)
            throws IOException {

        responder(troca, 404, "text/plain; charset=UTF-8",
                "Página não encontrada".getBytes(StandardCharsets.UTF_8));
    }

    private static void responder(
            HttpExchange troca,
            int codigo,
            String tipo,
            byte[] corpo
    ) throws IOException {

        troca.getResponseHeaders().set("Content-Type", tipo);
        troca.sendResponseHeaders(codigo, corpo.length);

        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(corpo);
        }
    }
}