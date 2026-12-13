package ao.isptec.caderneta.model;

public class Utilizador
 {

    private final long id;
    private final String nome;
    private final String username;
    private final String hashPalavraPasse;
    private final Perfil perfil;
    private boolean activo;

    public Utilizador(long id, String nome, String username,
                      String hashPalavraPasse, Perfil perfil) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("O nome de utilizador é obrigatório.");
        }
        if (hashPalavraPasse == null || hashPalavraPasse.isBlank()) {
            throw new IllegalArgumentException("O hash da palavra-passe é obrigatório.");
        }
        if (perfil == null) {
            throw new IllegalArgumentException("O perfil é obrigatório.");
        }

        this.id = id;
        this.nome = nome;
        this.username = username;
        this.hashPalavraPasse = hashPalavraPasse;
        this.perfil = perfil;
        this.activo = true;
    }

    /** Cópia com outro id (usado pelo repositório ao atribuir o id a um utilizador novo). */
    public Utilizador comId(long novoId) {
        Utilizador copia = new Utilizador(novoId, nome, username, hashPalavraPasse, perfil);
        copia.activo = activo;
        return copia;
    }

    /** Cópia com dados novos, mantendo o id e o estado activo. */
    public Utilizador comDados(String novoNome, String novoUsername,
                               String novoHash, Perfil novoPerfil) {
        Utilizador copia = new Utilizador(id, novoNome, novoUsername, novoHash, novoPerfil);
        copia.activo = activo;
        return copia;
    }

    public long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getUsername() {
        return username;
    }

    public String getHashPalavraPasse() {
        return hashPalavraPasse;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public boolean isActivo() {
        return activo;
    }

    public void desactivar() {
        this.activo = false;
    }

    public void activar() {
        this.activo = true;
    }
}