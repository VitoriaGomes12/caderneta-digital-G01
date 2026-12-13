package ao.isptec.caderneta.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

public final class HashSenha {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACOES = 600_000;
    private static final int TAMANHO_SALT = 16;    // bytes
    private static final int TAMANHO_HASH = 256;   // bits

    private HashSenha() 
    {

    }

    public static String gerar(String senha) {
        if (senha == null || senha.isEmpty()) {
            throw new IllegalArgumentException("A palavra-passe é obrigatória.");
        }

        byte[] salt = new byte[TAMANHO_SALT];
        new SecureRandom().nextBytes(salt);

        byte[] hash = calcular(senha.toCharArray(), salt, ITERACOES);

        return ITERACOES + ":"
                + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verificar(String senha, String guardado) {
        if (senha == null || guardado == null) {
            return false;
        }

        String[] partes = guardado.split(":");
        if (partes.length != 3) {
            return false;
        }

        try {
            int iteracoes = Integer.parseInt(partes[0]);
            byte[] salt = Base64.getDecoder().decode(partes[1]);
            byte[] esperado = Base64.getDecoder().decode(partes[2]);

            byte[] calculado = calcular(senha.toCharArray(), salt, iteracoes);

            // Comparação em tempo constante (não pára no primeiro byte diferente)
            return MessageDigest.isEqual(esperado, calculado);
        } catch (IllegalArgumentException e) {
            // texto guardado estragado: nunca deve fazer o servidor rebentar
            return false;
        }
    }

    private static byte[] calcular(char[] senha, byte[] salt, int iteracoes) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha, salt, iteracoes, TAMANHO_HASH);
            SecretKeyFactory fabrica = SecretKeyFactory.getInstance(ALGORITMO);
            return fabrica.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Não foi possível calcular o hash.", e);
        }
    }
}
