# Permissões por perfil

**Estado: proposta, a confirmar pelo grupo e pelo coordenador de turno.**

| Recurso | Administrador | Coordenador | Direcção |
|---|---|---|---|
| Utilizadores e permissões | Gere | Sem acesso | Sem acesso |
| Cursos, turnos, classes e turmas | Gere | Gere | Consulta |
| Alunos | Gere | Gere | Consulta |
| Ocorrências | Consulta | Regista e gere | Consulta |
| Medidas | Consulta | Regista e gere | Consulta |
| Histórico do aluno | Consulta | Consulta | Consulta |
| Relatórios e indicadores | Sem acesso | Consulta | Consulta |
| Dados da própria sessão e menu | Sim | Sim | Sim |

## Regras gerais
- **Sem sessão:** só `login`, `logout` e `saude`. O resto responde 401.
- **Com sessão, sem permissão:** responde 403.
- **Rota sem regra definida:** negada.
- **Consulta** quer dizer só `GET`. A direcção não cria nem altera nada.
- O administrador não pode desactivar a própria conta nem mudar o próprio perfil.