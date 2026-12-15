package ao.isptec.caderneta.security;

import ao.isptec.caderneta.model.Utilizador;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class GestorSessoes {

    private static final int TAMANHO_TOKEN = 32;   // bytes = 256 bits

    private final Duration duracao;
    private final Map<String, Sessao> sessoes = new ConcurrentHashMap<>();
    private final SecureRandom aleatorio = new SecureRandom();

    public GestorSessoes() {
        this(Duration.ofHours(2));
    }

    public GestorSessoes(Duration duracao) {
        if (duracao == null || duracao.isZero() || duracao.isNegative()) {
            throw new IllegalArgumentException("A duração da sessão tem de ser positiva.");
        }
        this.duracao = duracao;
    }

    /** Cria uma sessão nova para o utilizador. Cada login gera um token novo. */
    public Sessao criar(Utilizador utilizador) {
        if (utilizador == null) {
            throw new IllegalArgumentException("O utilizador é obrigatório.");
        }

        byte[] bytes = new byte[TAMANHO_TOKEN];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        Sessao sessao = new Sessao(token,
                utilizador.getId(),
                utilizador.getUsername(),
                utilizador.getPerfil(),
                Instant.now().plus(duracao));

        sessoes.put(token, sessao);
        return sessao;
    }

    /** Devolve a sessão se o token existir e ainda for válido. */
    public Optional<Sessao> obter(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        Sessao sessao = sessoes.get(token);
        if (sessao == null) {
            return Optional.empty();
        }
        if (sessao.expirou()) {
            sessoes.remove(token, sessao);
            return Optional.empty();
        }
        return Optional.of(sessao);
    }

    /** Termina a sessão (logout). Se o token não existir, não faz nada. */
    public void terminar(String token) {
        if (token != null) {
            sessoes.remove(token);
        }
    }

    /** Termina todas as sessões de um utilizador (por exemplo, ao desactivá-lo). */
    public void terminarDoUtilizador(long utilizadorId) {
        sessoes.values().removeIf(s -> s.utilizadorId() == utilizadorId);
    }

    /** Remove as sessões expiradas e devolve quantas foram removidas. */
    public int limparExpiradas() {
        int antes = sessoes.size();
        sessoes.values().removeIf(Sessao::expirou);
        return antes - sessoes.size();
    }

    /** Duração em segundos, útil para o atributo Max-Age do cookie. */
    public long duracaoEmSegundos() {
        return duracao.toSeconds();
    }
}