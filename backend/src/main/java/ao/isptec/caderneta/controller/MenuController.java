package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.security.Autenticacao;
import ao.isptec.caderneta.security.GuardaDeAcesso;
import ao.isptec.caderneta.security.Sessao;
import ao.isptec.caderneta.util.ErroHttp;
import ao.isptec.caderneta.util.Http;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class MenuController {

    private record Item(String id, String titulo, String caminho, Set<Perfil> perfis) {
    }

    private static final Set<Perfil> TODOS = EnumSet.allOf(Perfil.class);

    private static final List<Item> ITENS = List.of(
            new Item("painel", "Painel", "/painel.html", TODOS),
            new Item("utilizadores", "Utilizadores", "/admin-utilizadores.html",
                    EnumSet.of(Perfil.ADMIN)),
            new Item("turmas", "Turmas e alunos", "/turmas.html", TODOS),
            new Item("ocorrencias", "Ocorrências", "/ocorrencias.html", TODOS),
            new Item("medidas", "Medidas", "/medidas.html", TODOS),
            new Item("historico", "Histórico do aluno", "/historico.html", TODOS),
            new Item("relatorios", "Relatórios e indicadores", "/relatorios.html",
                    EnumSet.of(Perfil.COORDENADOR, Perfil.DIRECCAO)));

    private final Autenticacao autenticacao;

    public MenuController(Autenticacao autenticacao) {
        this.autenticacao = autenticacao;
    }

    public void registar(HttpServer servidor, GuardaDeAcesso guarda) {
        guarda.registar(servidor, "/api/menu", this::menu);
    }

    private void menu(HttpExchange troca) throws IOException {
        if (!Http.metodoPermitido(troca, "GET")) {
            return;
        }
        Sessao sessao = autenticacao.sessaoDe(troca)
                .orElseThrow(() -> new ErroHttp(401, "Tem de iniciar sessão."));

        String json = ITENS.stream()
                .filter(item -> item.perfis().contains(sessao.perfil()))
                .map(MenuController::json)
                .collect(Collectors.joining(",", "[", "]"));
        Http.json(troca, 200, json);
    }

    private static String json(Item item) {
        return "{\"id\":" + Http.aspas(item.id())
                + ",\"titulo\":" + Http.aspas(item.titulo())
                + ",\"caminho\":" + Http.aspas(item.caminho()) + "}";
    }
}