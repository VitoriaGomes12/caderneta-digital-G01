package ao.isptec.caderneta.util;

public class NaoEncontradoException extends ErroHttp {

    public NaoEncontradoException(String mensagem) {
        super(404, mensagem);
    }
}
