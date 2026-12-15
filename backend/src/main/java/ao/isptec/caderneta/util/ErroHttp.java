package ao.isptec.caderneta.util;

/** Erro que o servidor converte numa resposta HTTP com este código e esta mensagem. */
public class ErroHttp extends RuntimeException {

    private final int codigo;

    public ErroHttp(int codigo, String mensagem) {
        super(mensagem);
        this.codigo = codigo;
    }

    public int getCodigo() {
        return codigo;
    }
}