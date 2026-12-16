package ao.isptec.caderneta.service;

import ao.isptec.caderneta.dao.AlunoDao;
import ao.isptec.caderneta.dto.AlunoDto;
import ao.isptec.caderneta.model.Aluno;
import ao.isptec.caderneta.util.NaoEncontradoException;
import ao.isptec.caderneta.util.ValidacaoException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Camada de serviço: as REGRAS DE NEGÓCIO dos alunos.
 *
 *   Controller  ->  Service  ->  DAO  ->  Base de dados
 *   (HTTP/JSON)     (regras)     (SQL)
 *
 * As validações dos campos (nome vazio, data no futuro...) estão dentro da
 * classe Aluno (nos setters). Aqui convertemos o DTO em Aluno e coordenamos
 * as operações.
 *
 * A turma não pertence ao Aluno: fica na tabela aluno_turma. Por isso este
 * serviço usa o AlunoDao (e não só Dao<Aluno>), que tem definirTurma e
 * buscarTurmaId.
 */
public class AlunoService {

    private final AlunoDao dao;

    public AlunoService(AlunoDao dao) {
        this.dao = dao;
    }

    public List<AlunoDto> listar() {
        return dao.listar().stream().map(this::paraDto).toList();
    }

    public AlunoDto obter(long id) {
        Aluno aluno = dao.buscarPorId(id)
                .orElseThrow(() -> new NaoEncontradoException("Aluno não encontrado."));
        return paraDto(aluno);
    }

    public AlunoDto criar(AlunoDto dto) {
        Aluno guardado = dao.guardar(paraEntidade(null, dto));   // id null: ainda não existe
        if (dto.turmaId() != null) {
            dao.definirTurma(guardado.getId(), dto.turmaId());
        }
        return paraDto(guardado);
    }

    /** Se o DTO não trouxer turmaId (null), a turma actual do aluno mantém-se. */
    public AlunoDto atualizar(long id, AlunoDto dto) {
        // Primeiro confirmamos que existe (senão devolve 404).
        dao.buscarPorId(id)
                .orElseThrow(() -> new NaoEncontradoException("Aluno não encontrado."));
        Aluno guardado = dao.guardar(paraEntidade(id, dto));
        if (dto.turmaId() != null) {
            dao.definirTurma(id, dto.turmaId());
        }
        return paraDto(guardado);
    }

    public void apagar(long id) {
        dao.apagar(id);
    }

    /** Junta ao aluno a sua turma actual (se tiver) e converte-o em DTO. */
    private AlunoDto paraDto(Aluno aluno) {
        Long turmaId = dao.buscarTurmaId(aluno.getId()).orElse(null);
        return AlunoDto.de(aluno, turmaId);
    }

    /** Converte o DTO (texto vindo do JSON) numa entidade Aluno validada. */
    private Aluno paraEntidade(Long id, AlunoDto dto) {
        if (dto == null) {
            throw new ValidacaoException("Os dados do aluno são obrigatórios.");
        }
        if (dto.dataNascimento() == null || dto.dataNascimento().isBlank()) {
            throw new ValidacaoException("A data de nascimento é obrigatória.");
        }
        LocalDate data;
        try {
            data = LocalDate.parse(dto.dataNascimento().trim());
        } catch (DateTimeParseException e) {
            throw new ValidacaoException("Data de nascimento inválida. Usa o formato AAAA-MM-DD.");
        }
        // O construtor do Aluno valida o resto (nome, nº de processo, contacto).
        return new Aluno(id, dto.nome(), dto.numeroProcesso(), data, dto.contacto());
    }
}