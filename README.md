# caderneta-digital

## Documentação técnica

### Requisitos
- JDK 17 ou superior
- Apache Maven 3.9 ou superior

### Como executar localmente
1. Abrir um terminal na raiz do repositório.
2. Entrar na pasta do backend e arrancar o servidor:

        cd backend
        mvn clean compile exec:java

3. Abrir no navegador: http://localhost:7070

Para parar o servidor, carregar em `Ctrl+C` no terminal.

### Arquitectura
Backend em **Java puro**, sem framework, com o servidor HTTP do JDK (`com.sun.net.httpserver`). O backend serve também os ficheiros do `frontend/`, por isso a interface e a API ficam na mesma origem e a aplicação arranca com um só comando. Os dados estão, por agora, em memória.

| Pacote (`ao.isptec.caderneta`) | Responsabilidade |
|---|---|
| `model` | Entidades e enums (`Utilizador`, `Perfil`) |
| `dao` | Acesso aos dados (interface `Dao<T>` e implementação em memória) |
| `service` | Regras de negócio e validações |
| `controller` | Rotas da API (HTTP) |
| `security` | Hash de palavras-passe, sessões, política de acesso |
| `util` | Ferramentas HTTP e erros com código |

### API (estado actual)
Pedidos com corpo em formato de formulário (`campo=valor&campo=valor`). Respostas em JSON. Erros no formato `{"erro":"mensagem"}`.

| Método e rota | Quem pode | O que faz | Códigos |
|---|---|---|---|
| `GET /api/saude` | Público | Confirma que o servidor responde | 200 |
| `POST /api/login` | Público | Inicia sessão (`username`, `senha`) | 200, 400, 401 |
| `POST /api/logout` | Público | Termina a sessão | 200 |
| `GET /api/eu` | Autenticado | Dados da sessão actual | 200, 401 |
| `GET /api/menu` | Autenticado | Opções de menu do perfil | 200, 401 |
| `GET /api/utilizadores` | ADMIN | Lista utilizadores | 200, 401, 403 |
| `POST /api/utilizadores` | ADMIN | Cria utilizador | 201, 400, 409 |
| `GET /api/utilizadores/{id}` | ADMIN | Consulta um utilizador | 200, 404 |
| `PUT /api/utilizadores/{id}` | ADMIN | Edita utilizador | 200, 400, 404, 409 |
| `DELETE /api/utilizadores/{id}` | ADMIN | Desactiva a conta (não a apaga) | 200, 400, 404 |

### Segurança
- Palavras-passe guardadas só como hash PBKDF2-HMAC-SHA256, com salt aleatório e 600 000 iterações.
- Sessão por token aleatório de 256 bits, em cookie `HttpOnly` e `SameSite=Strict`, com validade de 2 horas.
- Política de acesso central, por perfil e método. Rota sem regra é negada.
- Login com a mesma mensagem de erro e tempo de resposta semelhante, quer o utilizador exista ou não.
- Erros internos nunca são mostrados ao utilizador (respondem 500 genérico).
- Todos os dados de teste são fictícios (Lei n.º 22/11).

### Limitações conhecidas
- Utilizadores e sessões estão em memória: reiniciar o servidor apaga os dados criados e termina as sessões.
- Não há limite de tentativas de login.
- Sem HTTPS. Se a aplicação for publicada, o cookie deve passar a ter a opção `Secure`.

## Manual do utilizador

### Contas de teste (dados fictícios)
| Utilizador | Palavra-passe | Perfil |
|---|---|---|
| `admin` | `Admin#2026` | Administrador |
| `coordenador` | `Coord#2026` | Coordenador de turno |
| `direccao` | `Direc#2026` | Direcção |

### Perfis
- **Administrador:** gere os utilizadores e as contas.
- **Coordenador de turno:** regista e gere alunos, ocorrências e medidas.
- **Direcção:** consulta e vê relatórios.

O detalhe está em `docs/permissoes-por-perfil.md`.

### Como entrar
*A completar quando a página de login estiver concluída.*

## Relatório de testes
Testes manuais feitos com `curl.exe` e `jshell`. Preencher a coluna «Obtido» com ✔ ou ✘ e a data.

| # | Teste | Esperado | Obtido | Data |
|---|---|---|---|---|
| T1 | `GET /api/saude` | 200 | | |
| T2 | `GET /api/eu` sem sessão | 401 | | |
| T3 | Login com palavra-passe errada | 401 | | |
| T4 | Login com utilizador inexistente | 401, mesma mensagem que T3 | | |
| T5 | Login sem palavra-passe | 400 | | |
| T6 | `GET /api/login` | 405 | | |
| T7 | Login correcto (`admin`) | 200 e cookie `sessao` | | |
| T8 | `GET /api/eu` com cookie | 200 e dados do admin | | |
| T9 | Logout e `GET /api/eu` com o mesmo cookie | 401 | | |
| T10 | `GET /api/utilizadores` com `coordenador` | 403 | | |
| T11 | `GET /api/utilizadores` com `admin` | 200, sem hashes na resposta | | |
| T12 | Criar utilizador válido | 201 | | |
| T13 | Criar com nome de utilizador repetido | 409 | | |
| T14 | Criar com palavra-passe curta | 400 | | |
| T15 | Criar com perfil inválido | 400 | | |
| T16 | `GET /api/utilizadores/999` | 404 | | |
| T17 | Editar o perfil de um utilizador | 200 | | |
| T18 | Admin muda o próprio perfil | 400 | | |
| T19 | Admin desactiva a própria conta | 400 | | |
| T20 | Desactivar utilizador com sessão aberta | 200, e a sessão dele passa a 401 | | |
| T21 | Login de conta desactivada | 401 | | |
| T22 | Reactivar com `activo=true` | 200, e o login volta a funcionar | | |
| T23 | `GET /api/menu` por perfil | Admin vê «Utilizadores». Coordenador e direcção veem «Relatórios» | | |
| T24 | Política: rota sem regra | Negada (jshell) | | |
| T25 | Política: direcção faz `POST` em turmas | Proibido (jshell) | | |