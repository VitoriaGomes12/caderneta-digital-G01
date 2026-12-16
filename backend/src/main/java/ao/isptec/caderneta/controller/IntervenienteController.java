package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.dto.IntervenienteDto;
import ao.isptec.caderneta.service.IntervenienteService;
import ao.isptec.caderneta.util.*;
import com.sun.net.httpserver.*;
import java.io.IOException;

/** Endpoints CRUD de intervenientes: /api/intervenientes e /api/intervenientes/{id}. */
public class IntervenienteController {
    private static final String BASE = "/api/intervenientes";
    private final IntervenienteService servico;
    public IntervenienteController(IntervenienteService servico) { this.servico = servico; }
    public void registar(HttpServer servidor, ao.isptec.caderneta.security.GuardaDeAcesso guarda) { guarda.registar(servidor, BASE, this::tratar); }
    private void tratar(HttpExchange t) throws IOException {
        try {
            String resto=t.getRequestURI().getPath().substring(BASE.length()); if(resto.endsWith("/")) resto=resto.substring(0,resto.length()-1);
            String metodo=t.getRequestMethod();
            if(resto.isEmpty()) {
                if(metodo.equals("GET")) { String q=t.getRequestURI().getQuery(); Long oid=null; if(q!=null && q.startsWith("ocorrenciaId=")) try { oid=Long.parseLong(q.substring(13)); } catch(NumberFormatException e){throw new ValidacaoException("ID da ocorrência inválido.");} RespostaHttp.enviarJson(t,200,servico.listar(oid)); }
                else if(metodo.equals("POST")) RespostaHttp.enviarJson(t,201,servico.criar(RespostaHttp.lerCorpo(t,IntervenienteDto.class)));
                else RespostaHttp.enviarErro(t,405,"Método não permitido.");
            } else {
                long id; try{id=Long.parseLong(resto.substring(1));}catch(Exception e){throw new ValidacaoException("O ID tem de ser um número.");}
                switch(metodo) {
                    case "GET" -> RespostaHttp.enviarJson(t,200,servico.obter(id));
                    case "PUT" -> RespostaHttp.enviarJson(t,200,servico.atualizar(id,RespostaHttp.lerCorpo(t,IntervenienteDto.class)));
                    case "DELETE" -> {servico.remover(id); RespostaHttp.enviarVazio(t,204);}
                    default -> RespostaHttp.enviarErro(t,405,"Método não permitido.");
                }
            }
        } catch(ValidacaoException e){RespostaHttp.enviarErro(t,400,e.getMessage());}
          catch(NaoEncontradoException e){RespostaHttp.enviarErro(t,404,e.getMessage());}
          catch(Exception e){e.printStackTrace(); RespostaHttp.enviarErro(t,500,"Erro interno do servidor.");}
        finally { t.close(); }
    }
}
