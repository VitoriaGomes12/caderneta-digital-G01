package ao.isptec.caderneta.util;

public class ValidacaoException extends ErroHttp {

    public ValidacaoException(String mensagem) {
        super(400, mensagem);
    }
}