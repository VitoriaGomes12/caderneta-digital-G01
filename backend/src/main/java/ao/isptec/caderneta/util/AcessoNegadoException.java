package ao.isptec.caderneta.util;

public class AcessoNegadoException extends ErroHttp {

    public AcessoNegadoException(String mensagem) {
        super(403, mensagem);
    }
}