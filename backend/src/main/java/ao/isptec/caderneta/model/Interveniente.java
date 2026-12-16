package ao.isptec.caderneta.model;

import ao.isptec.caderneta.util.ValidacaoException;

/** Pessoa que interveio numa ocorrência. */
public class Interveniente {
    private Long id;
    private long ocorrenciaId;
    private String nome;
    private TipoInterveniente tipo;
    private String observacao;

    public Interveniente(Long id, long ocorrenciaId, String nome, String tipo, String observacao) {
        if (ocorrenciaId <= 0) throw new ValidacaoException("O ID da ocorrência é obrigatório e deve ser positivo.");
        this.id = id;
        this.ocorrenciaId = ocorrenciaId;
        setNome(nome);
        setTipo(tipo);
        setObservacao(observacao);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public long getOcorrenciaId() { return ocorrenciaId; }
    public String getNome() { return nome; }
    public TipoInterveniente getTipo() { return tipo; }
    public String getObservacao() { return observacao; }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) throw new ValidacaoException("O nome do interveniente é obrigatório.");
        if (nome.trim().length() > 150) throw new ValidacaoException("O nome não pode exceder 150 caracteres.");
        this.nome = nome.trim();
    }
    public void setTipo(String tipo) { this.tipo = TipoInterveniente.de(tipo); }
    public void setObservacao(String observacao) {
        if (observacao != null && observacao.length() > 1000)
            throw new ValidacaoException("A observação não pode exceder 1000 caracteres.");
        this.observacao = observacao == null || observacao.isBlank() ? null : observacao.trim();
    }
}
