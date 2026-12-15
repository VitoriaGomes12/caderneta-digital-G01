package ao.isptec.caderneta.util;

/**
 * Excepção própria: lançada quando os dados enviados são inválidos
 * (nome vazio, data no futuro, nº de processo repetido...).
 * A camada da API converte-a numa resposta HTTP 400.
 *
 * NOTA: o B (tratamento de erros) pode já ter criado esta classe.
 * Se existir, usa a dele e apaga esta.
 */
public class ValidacaoException extends RuntimeException {
    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
