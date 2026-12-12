# caderneta-digital

## Documentação técnica

### Requisitos
- JDK 17 ou superior
- Apache Maven 3.9 ou superior

### Como executar localmente
1. Abrir um terminal na raiz do repositório.
2. Entrar na pasta do backend e arrancar o servidor:

        cd backend
        mvn compile exec:java

3. Abrir no navegador: http://localhost:7070

Para parar o servidor, carregar em `Ctrl+C` no terminal.

### Verificar que está a funcionar
| Endereço | Resultado esperado |
|---|---|
| http://localhost:7070 | Página inicial (`frontend/index.html`) |
| http://localhost:7070/api/saude | Texto `ok` |

### Tecnologias
- Backend: Java puro, com o servidor HTTP do JDK (`com.sun.net.httpserver`)
- Compilação e arranque: Maven
- Frontend: HTML, JavaScript e Bootstrap 5

### Estrutura do repositório
- `backend/`: código Java (`src/main/java/ao/isptec/caderneta`)
- `frontend/`: páginas e ficheiros estáticos servidos pelo backend
- `docs/`: requisitos, diagramas e protótipo
- `sprints/`: registo de cada sprint
- `processo.md`: acordo de trabalho do grupo
