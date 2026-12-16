package ao.isptec.caderneta.dto;

import ao.isptec.caderneta.model.Interveniente;

public record IntervenienteDto(Long id, long ocorrenciaId, String nome, String tipo, String observacao) {
    public static IntervenienteDto de(Interveniente i) {
        return new IntervenienteDto(i.getId(), i.getOcorrenciaId(), i.getNome(), i.getTipo().name(), i.getObservacao());
    }
}
