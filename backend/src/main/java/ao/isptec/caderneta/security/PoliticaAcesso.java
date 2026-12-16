package ao.isptec.caderneta.security;

import ao.isptec.caderneta.model.Perfil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class PoliticaAcesso {

    public enum Decisao { PERMITIDO, NAO_AUTENTICADO, PROIBIDO }

    private record Regra(String prefixo, Set<String> metodos, Set<Perfil> perfis, boolean publica) {

        boolean cobre(String caminho, String metodo) {
            boolean caminhoCerto = caminho.equals(prefixo) || caminho.startsWith(prefixo + "/");
            return caminhoCerto && (metodos.isEmpty() || metodos.contains(metodo));
        }
    }

    private final List<Regra> regras = new ArrayList<>();

    /** Rota que qualquer pessoa pode usar, mesmo sem sessão. */
    public PoliticaAcesso publica(String prefixo) {
        regras.add(new Regra(prefixo, Set.of(), Set.of(), true));
        return this;
    }

    /** Estes perfis podem usar a rota, com qualquer método. */
    public PoliticaAcesso permitir(String prefixo, Perfil... perfis) {
        return permitir(prefixo, Set.of(), perfis);
    }

    /** Estes perfis podem usar a rota, só com estes métodos. */
    public PoliticaAcesso permitir(String prefixo, Set<String> metodos, Perfil... perfis) {
        regras.add(new Regra(prefixo, metodos, Set.copyOf(Arrays.asList(perfis)), false));
        return this;
    }

    /**
     * Decide se o pedido passa. Aplicam-se as regras do prefixo mais específico.
     * Rota sem nenhuma regra: negada (401 sem sessão, 403 com sessão).
     */
    public Decisao avaliar(String caminho, String metodo, Optional<Perfil> perfil) {
        int maisLongo = -1;
        List<Regra> aplicaveis = new ArrayList<>();

        for (Regra regra : regras) {
            if (!regra.cobre(caminho, metodo)) {
                continue;
            }
            if (regra.prefixo().length() > maisLongo) {
                maisLongo = regra.prefixo().length();
                aplicaveis.clear();
            }
            if (regra.prefixo().length() == maisLongo) {
                aplicaveis.add(regra);
            }
        }

        if (aplicaveis.stream().anyMatch(Regra::publica)) {
            return Decisao.PERMITIDO;
        }
        if (perfil.isEmpty()) {
            return Decisao.NAO_AUTENTICADO;
        }
        if (aplicaveis.stream().anyMatch(r -> r.perfis().contains(perfil.get()))) {
            return Decisao.PERMITIDO;
        }
        return Decisao.PROIBIDO;
    }

    /**
     * As regras do projecto. PROPOSTA a confirmar com o grupo:
     * ADMIN gere utilizadores; COORDENADOR regista e gere; DIRECCAO só consulta.
     */
    public static PoliticaAcesso padrao() {
        Set<String> leitura = Set.of("GET");

        PoliticaAcesso p = new PoliticaAcesso()
                .publica("/api/saude")
                .publica("/api/login")
                .publica("/api/logout")
                .permitir("/api/eu", Perfil.values())
                .permitir("/api/menu", Perfil.values())
                .permitir("/api/utilizadores", Perfil.ADMIN)
                .permitir("/api/bd", Perfil.ADMIN)
                .permitir("/api/tabelas", Perfil.ADMIN);

        // Estrutura escolar e alunos: ADMIN e COORDENADOR gerem, DIRECCAO consulta
        for (String rota : List.of("/api/cursos", "/api/turnos", "/api/classes",
                "/api/turmas", "/api/alunos")) {
            p.permitir(rota, Perfil.ADMIN, Perfil.COORDENADOR);
            p.permitir(rota, leitura, Perfil.DIRECCAO);
        }

        // Ocorrências e medidas: só o COORDENADOR regista, os outros consultam
        for (String rota : List.of("/api/ocorrencias", "/api/medidas", "/api/intervenientes")) {
            p.permitir(rota, Perfil.COORDENADOR);
            p.permitir(rota, leitura, Perfil.ADMIN, Perfil.DIRECCAO);
        }

        // Histórico do aluno e relatórios: só consulta
        p.permitir("/api/historico", leitura, Perfil.values());
        p.permitir("/api/relatorios", leitura, Perfil.COORDENADOR, Perfil.DIRECCAO);

        return p;
    }
}
