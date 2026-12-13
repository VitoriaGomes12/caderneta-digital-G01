package ao.isptec.caderneta.model;

public class Utilizador {
    private final long id;
    private final String nome;
    private final String username;
    private final String hashPalavraPasse;
    private final Perfil perfil;
    private boolean activo;

    public Utilizador(long id, String nome, String username, String hashPalavraPasse, Perfil perfil)
    {
        if(nome == null || nome.isBlank())
        {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        if(username == null || username.isBlank())
        {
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
}
