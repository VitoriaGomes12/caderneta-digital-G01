package ao.isptec.caderneta.service;

import ao.isptec.caderneta.dao.Dao;
import ao.isptec.caderneta.dto.AlunoDto;
import ao.isptec.caderneta.model.Aluno;
import ao.isptec.caderneta.util.NaoEncontradoException;
import ao.isptec.caderneta.util.ValidacaoException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Camada de serviço: as REGRAS DE NEGÓCIO dos alunos.
 * O controller (API) fala com o serviço; o serviço fala com o DAO.
 * Assim cada camada tem uma responsabilidade clara:
 *
 *   Controller  ->  Service  ->  DAO  ->  Base de dados
 *   (HTTP/JSON)     (regras)     (SQL)
 *
 * As validações dos campos (nome vazio, data no futuro...) já estão
 * dentro da classe Aluno (nos setters). Aqui tratamos de converter o
 * DTO em Aluno e de coordenar as operações.
 *
 * O controlo de acesso por perfil (quem pode fazer o quê) é do A
 * (tarefa "Filtros de acesso por perfil", 13-14 Dez) e entra no controller.
 */
public class AlunoService {

    // Dependemos da INTERFACE Dao<Aluno>, não da classe AlunoDao.
    // Assim podemos trocar o DAO (por exemplo, num teste) sem mexer aqui.
    private final Dao<Aluno> dao;

    public AlunoService(Dao<Aluno> dao) {
        this.dao = dao;
    }

    public List<AlunoDto> listar() {
        // stream().map(...): transforma cada Aluno num AlunoDto.
        return dao.listar().stream().map(AlunoDto::de).toList();
    }

    public AlunoDto obter(long id) {
        Aluno aluno = dao.buscarPorId(id)
                .orElseThrow(() -> new NaoEncontradoException("Aluno não encontrado."));
        return AlunoDto.de(aluno);
    }

    public AlunoDto criar(AlunoDto dto) {
        Aluno novo = paraEntidade(null, dto);   // id null: ainda não existe
        return AlunoDto.de(dao.guardar(novo));
    }

    public AlunoDto atualizar(long id, AlunoDto dto) {
        // Primeiro confirmamos que existe (senão devolve 404).
        dao.buscarPorId(id)
                .orElseThrow(() -> new NaoEncontradoException("Aluno não encontrado."));
        Aluno atualizado = paraEntidade(id, dto);
        return AlunoDto.de(dao.guardar(atualizado));
    }

    public void apagar(long id) {
        dao.apagar(id);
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
        // O construtor do Aluno valida o resto (nome, nº de processo, turma).
        return new Aluno(id, dto.nome(), dto.numeroProcesso(), data, dto.contacto(), dto.turmaId());
    }
}
