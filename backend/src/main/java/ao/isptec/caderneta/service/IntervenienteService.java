package ao.isptec.caderneta.service;

import ao.isptec.caderneta.dao.IntervenienteDao;
import ao.isptec.caderneta.dto.IntervenienteDto;
import ao.isptec.caderneta.model.Interveniente;
import ao.isptec.caderneta.util.NaoEncontradoException;
import ao.isptec.caderneta.util.ValidacaoException;
import java.util.List;

/** Regras de negócio dos intervenientes. */
public class IntervenienteService {
    private final IntervenienteDao dao;

    public IntervenienteService(IntervenienteDao dao) { this.dao = dao; }

    public List<IntervenienteDto> listar(Long ocorrenciaId) {
        if (ocorrenciaId != null) validarOcorrencia(ocorrenciaId);
        return dao.listar(ocorrenciaId).stream().map(IntervenienteDto::de).toList();
    }

    public IntervenienteDto obter(long id) {
        return dao.buscarPorId(id).map(IntervenienteDto::de)
                .orElseThrow(() -> new NaoEncontradoException("Interveniente não encontrado."));
    }

    public IntervenienteDto criar(IntervenienteDto dados) {
        validar(dados);
        validarOcorrencia(dados.ocorrenciaId());
        Interveniente guardado = dao.guardar(new Interveniente(null, dados.ocorrenciaId(),
                dados.nome(), dados.tipo(), dados.observacao()));
        if (guardado == null) throw new IllegalStateException("Não foi possível criar o interveniente.");
        return IntervenienteDto.de(guardado);
    }

    public IntervenienteDto atualizar(long id, IntervenienteDto dados) {
        if (dao.buscarPorId(id).isEmpty()) throw new NaoEncontradoException("Interveniente não encontrado.");
        validar(dados);
        validarOcorrencia(dados.ocorrenciaId());
        Interveniente guardado = dao.guardar(new Interveniente(id, dados.ocorrenciaId(),
                dados.nome(), dados.tipo(), dados.observacao()));
        if (guardado == null) throw new NaoEncontradoException("Interveniente não encontrado.");
        return IntervenienteDto.de(guardado);
    }

    public void remover(long id) {
        if (!dao.remover(id)) throw new NaoEncontradoException("Interveniente não encontrado.");
    }

    private void validar(IntervenienteDto dados) {
        if (dados == null) throw new ValidacaoException("Os dados do interveniente são obrigatórios.");
    }

    private void validarOcorrencia(long ocorrenciaId) {
        if (ocorrenciaId <= 0) throw new ValidacaoException("Seleccione uma ocorrência válida.");
        if (!dao.ocorrenciaExiste(ocorrenciaId))
            throw new NaoEncontradoException("A ocorrência indicada não existe.");
    }
}
