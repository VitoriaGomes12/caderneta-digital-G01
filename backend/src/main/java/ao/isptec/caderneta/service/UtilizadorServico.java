package ao.isptec.caderneta.service;

import ao.isptec.caderneta.dao.UtilizadorDao;
import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.model.Utilizador;
import ao.isptec.caderneta.security.GestorSessoes;
import ao.isptec.caderneta.security.HashSenha;
import ao.isptec.caderneta.util.ErroHttp;
import ao.isptec.caderneta.util.NaoEncontradoException;
import ao.isptec.caderneta.util.ValidacaoException;

import java.util.List;
import java.util.regex.Pattern;

public class UtilizadorServico {

    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9._-]{3,30}");
    private static final int SENHA_MIN = 8;
    private static final int SENHA_MAX = 128;

    private final UtilizadorDao dao;
    private final GestorSessoes sessoes;

    public UtilizadorServico(UtilizadorDao dao, GestorSessoes sessoes) {
        this.dao = dao;
        this.sessoes = sessoes;
    }

    public List<Utilizador> listar() {
        return dao.listar();
    }

    public Utilizador obter(long id) {
        return dao.buscarPorId(id)
                .orElseThrow(() -> new NaoEncontradoException("Utilizador não encontrado."));
    }

    public Utilizador criar(String nome, String username, String senha, String perfil) {
        String nomeValido = validarNome(nome);
        String usernameValido = validarUsername(username);
        validarSenha(senha);
        Perfil perfilValido = validarPerfil(perfil);

        Utilizador novo = new Utilizador(0, nomeValido, usernameValido,
                HashSenha.gerar(senha), perfilValido);
        try {
            return dao.guardar(novo);
        } catch (IllegalStateException e) {
            throw new ErroHttp(409, e.getMessage());
        }
    }

    public Utilizador editar(long id, String nome, String username, String senha,
                             String perfil, String activo, long idDoAdmin) {
        Utilizador atual = obter(id);

        String novoNome = validarNome(nome);
        String novoUsername = validarUsername(username);
        Perfil novoPerfil = validarPerfil(perfil);
        boolean novoActivo = lerActivo(activo, atual.isActivo());

        if (id == idDoAdmin && (novoPerfil != atual.getPerfil() || !novoActivo)) {
            throw new ValidacaoException(
                    "Não pode alterar o seu próprio perfil nem desactivar a sua conta.");
        }

        boolean trocouSenha = senha != null && !senha.isEmpty();
        String hash = atual.getHashPalavraPasse();
        if (trocouSenha) {
            validarSenha(senha);
            hash = HashSenha.gerar(senha);
        }

        Utilizador actualizado = atual.comDados(novoNome, novoUsername, hash, novoPerfil);
        if (novoActivo) {
            actualizado.activar();
        } else {
            actualizado.desactivar();
        }

        try {
            dao.guardar(actualizado);
        } catch (IllegalStateException e) {
            throw new ErroHttp(409, e.getMessage());
        }

        // Se mudou o acesso de outra pessoa, as sessões dela deixam de valer
        boolean mudouAcesso = trocouSenha || novoPerfil != atual.getPerfil() || !novoActivo;
        if (mudouAcesso && id != idDoAdmin) {
            sessoes.terminarDoUtilizador(id);
        }
        return actualizado;
    }

    /** Desactiva a conta (não a apaga) e termina as sessões dessa pessoa. */
    public Utilizador desactivar(long id, long idDoAdmin) {
        if (id == idDoAdmin) {
            throw new ValidacaoException("Não pode desactivar a sua própria conta.");
        }
        Utilizador utilizador = obter(id);
        utilizador.desactivar();
        dao.guardar(utilizador);
        sessoes.terminarDoUtilizador(id);
        return utilizador;
    }

    private static String validarNome(String nome) {
        String n = nome == null ? "" : nome.trim();
        if (n.length() < 2 || n.length() > 100) {
            throw new ValidacaoException("O nome deve ter entre 2 e 100 caracteres.");
        }
        return n;
    }

    private static String validarUsername(String username) {
        String u = username == null ? "" : username.trim();
        if (!USERNAME.matcher(u).matches()) {
            throw new ValidacaoException("O nome de utilizador deve ter entre 3 e 30 caracteres: "
                    + "letras, números, ponto, hífen ou sublinhado.");
        }
        return u;
    }

    private static void validarSenha(String senha) {
        if (senha == null || senha.length() < SENHA_MIN || senha.length() > SENHA_MAX) {
            throw new ValidacaoException("A palavra-passe deve ter entre "
                    + SENHA_MIN + " e " + SENHA_MAX + " caracteres.");
        }
    }

    private static Perfil validarPerfil(String perfil) {
        try {
            return Perfil.valueOf(perfil == null ? "" : perfil.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidacaoException("Perfil inválido. Use ADMIN, COORDENADOR ou DIRECCAO.");
        }
    }

    private static boolean lerActivo(String texto, boolean porOmissao) {
        if (texto == null || texto.isBlank()) {
            return porOmissao;
        }
        if (texto.equalsIgnoreCase("true")) {
            return true;
        }
        if (texto.equalsIgnoreCase("false")) {
            return false;
        }
        throw new ValidacaoException("O campo 'activo' deve ser true ou false.");
    }
}
