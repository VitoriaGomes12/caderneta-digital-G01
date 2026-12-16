package ao.isptec.caderneta.model;

/** Tipos de pessoas que podem estar associadas a uma ocorrência. */
public enum TipoInterveniente {
    testemunha,
    professor,
    funcionário;

    public static TipoInterveniente de(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ao.isptec.caderneta.util.ValidacaoException("O tipo do interveniente é obrigatório.");
        }
        try {
            return TipoInterveniente.valueOf(valor.trim().toLowerCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ao.isptec.caderneta.util.ValidacaoException(
                    "Tipo inválido. Escolha testemunha, professor ou funcionário.");
        }
    }
}
