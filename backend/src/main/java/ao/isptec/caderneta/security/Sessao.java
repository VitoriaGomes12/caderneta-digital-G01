package ao.isptec.caderneta.security;

import ao.isptec.caderneta.model.Perfil;

import java.time.Instant;

public record Sessao(String token,
                     long utilizadorId,
                     String username,
                     Perfil perfil,
                     Instant expiraEm) {

    public boolean expirou() {
        return Instant.now().isAfter(expiraEm);
    }
}