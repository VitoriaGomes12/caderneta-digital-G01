package ao.isptec.caderneta.util;

/**
 * Excepção própria: lançada quando pedimos algo que não existe
 * (por exemplo, um aluno com um id que não está na base de dados).
 * A camada da API converte-a numa resposta HTTP 404.
 *
 * Estende RuntimeException para não sermos obrigados a escrever
 * "throws ..." em todos os métodos.
 *
 * NOTA: o B (tratamento de erros) pode já ter criado esta classe.
 * Se existir, usa a dele e apaga esta.
 */
public class NaoEncontradoException extends RuntimeException {
    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
