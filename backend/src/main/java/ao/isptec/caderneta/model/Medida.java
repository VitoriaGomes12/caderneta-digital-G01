package ao.isptec.caderneta.model;

import java.time.LocalDate;

public class Medida {

    private int id;
    private int ocorrenciaId;
    private int alunoId;
    private String tipo;
    private String descricao;
    private LocalDate dataAplicacao;
    private LocalDate prazo;
    private String estado;
    private LocalDate dataCumprimento;
    private int coordenadorId;
    private String observacoes;

    public Medida() {
    }

    public Medida(int id, int ocorrenciaId, int alunoId, String tipo,
                  String descricao, LocalDate dataAplicacao, LocalDate prazo,
                  String estado, LocalDate dataCumprimento,
                  int coordenadorId, String observacoes) {
        this.id = id;
        this.ocorrenciaId = ocorrenciaId;
        this.alunoId = alunoId;
        this.tipo = tipo;
        this.descricao = descricao;
        this.dataAplicacao = dataAplicacao;
        this.prazo = prazo;
        this.estado = estado;
        this.dataCumprimento = dataCumprimento;
        this.coordenadorId = coordenadorId;
        this.observacoes = observacoes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOcorrenciaId() {
        return ocorrenciaId;
    }

    public void setOcorrenciaId(int ocorrenciaId) {
        this.ocorrenciaId = ocorrenciaId;
    }

    public int getAlunoId() {
        return alunoId;
    }

    public void setAlunoId(int alunoId) {
        this.alunoId = alunoId;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public LocalDate getDataAplicacao() {
        return dataAplicacao;
    }

    public void setDataAplicacao(LocalDate dataAplicacao) {
        this.dataAplicacao = dataAplicacao;
    }

    public LocalDate getPrazo() {
        return prazo;
    }

    public void setPrazo(LocalDate prazo) {
        this.prazo = prazo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDate getDataCumprimento() {
        return dataCumprimento;
    }

    public void setDataCumprimento(LocalDate dataCumprimento) {
        this.dataCumprimento = dataCumprimento;
    }

    public int getCoordenadorId() {
        return coordenadorId;
    }

    public void setCoordenadorId(int coordenadorId) {
        this.coordenadorId = coordenadorId;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }
}