# Decisões técnicas

| # | Decisão | Alternativa | Porquê |
|---|---|---|---|
| 1 | Java puro com o servidor HTTP do JDK | Javalin ou Spring Boot | Sem framework: dominamos o protocolo (pedidos, cabeçalhos, códigos) e cada membro consegue explicá-lo |
| 2 | Hash PBKDF2-HMAC-SHA256 com salt (600 000 iterações) | BCrypt | O BCrypt não existe no JDK. O PBKDF2 vem no JDK, sem biblioteca externa |
| 3 | Sessão com token aleatório de 256 bits, guardado no servidor | Token assinado (JWT) | O servidor pode terminar uma sessão (logout, conta desactivada), e o navegador nunca decide o seu perfil |
| 4 | Cookie `HttpOnly` e `SameSite=Strict` | Guardar o token no `localStorage` | O JavaScript da página não lê o cookie, e o navegador não o envia em pedidos de outros sites |
| 5 | Pedidos em formato de formulário | JSON | Dispensa biblioteca. Respostas em JSON, escrito à mão |
| 6 | Desactivar utilizadores em vez de os apagar | Apagar | Ocorrências e medidas ficam sempre com autor |
| 7 | Política de acesso numa tabela só, que nega por omissão | Verificação em cada controlador | Uma rota esquecida falha, e não fica aberta. As permissões revêem-se num sítio |
| 8 | Interface `Dao<T>` e `UtilizadorDao` | Aceder à base de dados no controlador | Trocar a memória pelo SQLite só mexe no DAO (polimorfismo) |
| 9 | `ErroHttp` e as filhas `ValidacaoException`, `NaoEncontradoException` e `AcessoNegadoException` | Devolver códigos à mão em cada rota | As regras lançam um erro com significado, e o servidor converte-o em 400, 404 ou 403 |
| 10 | Frontend servido pelo backend (mesma origem) | Servidor separado | Sem problemas de CORS, e arranca com um só comando |
| 11 | Utilizadores em memória, por agora | SQLite desde o início | Não bloqueia o trabalho à espera da tabela. Limitação registada no README |

## Limitações aceites
- Os dados em memória perdem-se ao reiniciar.
- Sem limite de tentativas de login.
- Sem HTTPS, pelo que o cookie não leva a opção `Secure`.