# Sprint 2 (11 a 14 de Dezembro de 2026)

## Planeamento

Registado em: 11/12/2026

**Objectivo da Sprint:** Gerir utilizadores, turmas e alunos com acesso por perfil.

**Issues escolhidas:**

**| Issue | Título | Responsável |**

|---|---|---|

| #15 | História: gerir utilizadores | A |

| #16 | Diagrama de classes | A |

| #17 | Filtro de acesso por perfil e menu condicionado | A |

| #18 | História: gerir cursos, turnos, classes e turmas | B |

| #19 | Modelo de dados ER (versão final) | B |

| #20 | Associar alunos a turmas | B |

| #21 | História: entidade Aluno, DAO e API | C |

| #22 | Página de lista e formulário de aluno | C |

| #23 | Tabela reutilizável com pesquisa e filtro; dados fictícios | D |

| #24 | Testes JUnit de autenticação, turma e aluno | D |

| #25 | Teste de teclado e de contraste | D |

## Reuniões diárias

### 11/12/2026

- **A ( Baptista Francisco ):** Fiz: Servidor java a arrancar e planeamento do plano de contingência. Vou fazer: Login por Palavra -passe. Impedimentos: nenhum.

- **B (Frederico Bernardo):** Ausente

- **C (João Gonga):** Ausente.

- **D (Milonga Graciano):** Fiz: escrevi as secções «Regras do quadro» e «Desafio a vigiar» no processo.md. Vou fazer: Tabela reutilizável com pesquisa e filtro; dados fictícios. Impedimentos: nenhum.

### 12/12/2026

- **A ( Baptista Francisco ):** Fiz: tarefas do plano de contingência por conta da ausência do membro C. Vou fazer: Login por Palavra -passe.. Impedimentos: nenhum.

- **B (Frederico Bernardo):** Ausente.

- **C (João Gonga)** Fiz: tarefas do plano de contingência por conta da ausência do membro C. Vou fazer: implementar a entidade Aluno, o AlunoDAO e a API de alunos, incluindo as operações de criação, consulta, actualização e remoção. Impedimentos: falta de conhecimento sobre algumas estruturas com DAO e DTO, por exemplo.

- **D (Milonga Graciano)** Fiz: tarefas do plano de contingência por conta da ausência do membro C e documento srint1.md . Vou fazer: Tabela reutilizável com pesquisa e filtro; dados fictícios. Impedimentos: nenhum.

### 13/12/2026

- **A ( Baptista Francisco ):** Fiz: Login por palavra-passe (hash PBKDF2, sessões, endpoints de login e logout) e CRUD de utilizadores (API). Vou fazer: Filtro de acesso por perfil e documentação técnica. Impedimentos: Página de login e página de administração à espera do api.js e do layout base do B.

- **B (Frederico Bernardo):** Ausente

- **C (João Gonga)** Fiz: implementei a entidade Aluno, o AlunoDAO e a API de alunos, incluindo as operações de criação, consulta, actualização e remoção. Vou fazer: rever as validações, adaptar a operação de remoção para desactivação lógica, testar os endpoints e preparar a integração no projecto principal. Impedimentos: integração com a base de dados e confirmação do comportamento de desactivação lógica.

- **D (Milonga Graciano)** Fiz: estudei como fazer uma tabela reutilizável com pesquisa e filtros e fiz uma parte da tabela. Vou fazer: continuar a tabela e testá-la com dados fictícios. Impedimentos: nenhum.

### 14/12/2026

- **A ( Baptista Francisco ):** Fiz: Política de acesso e menu por perfil (#15), CRUD de utilizadores (#14), integração do trabalho do B com resolução do conflito no App.java, testes das rotas protegidas. Vou fazer: Páginas de login e de administração de utilizadores, fecho da Sprint 2. Impedimentos: Conflito de merge no App.java (resolvido). PR com #9, #14 e #15 à espera de revisão.

- **B (Frederico Bernardo):** Fiz: o trabalho de B foi integrado no projecto principal por A, incluindo o `api.js` e o layout base, conforme o registo de A nesta data; confirmar directamente com B se esta descrição corresponde à sua entrega. Vou fazer: confirmar a integração e concluir/validar as tarefas de cursos, turnos, classes, turmas e associação de alunos a turmas. Impedimentos: enquadramento no trabalho.

- **C (João Gonga)** Fiz: Implementei e aperfeiçoei o frontend de gestão de alunos, incluindo listagem, pesquisa, filtro por turma, formulário de registo e edição, validações e mensagens de erro, com melhorias de acessibilidade. Vou fazer: integrar e testar as operações do frontend com a API de alunos. Impedimentos: a compatibilidade entre os dados enviados pelo frontend e os formatos esperados pelo backend, especialmente na associação entre alunos e turmas.

- **D (Milonga Graciano)** Fiz: Desenvolvimento da tabela reutilizável de alunos e turmas, com funcionalidades de pesquisa e filtragem, bem como a realização dos testes de navegação pelo teclado. Vou fazer:Integrar a tabela com o backend, de modo a apresentar automaticamente os dados após o seu registo no sistema. Impedimentos: nenhum

## Revisão da sprint

**Síntese da sprint:** O objectivo foi desenvolver a gestão de utilizadores, turmas e alunos, mantendo o acesso condicionado pelo perfil. Os registos diários documentam progresso no login e na API de utilizadores (A), na entidade, DAO e API de alunos (C) e na tabela reutilizável (D).

- **O que foi demonstrado:** os registos de 14/12 documentam a política de acesso e o menu por perfil, o CRUD de utilizadores e os testes de rotas protegidas (A); a integração do trabalho de B no `App.java`; a página de gestão de alunos com listagem, pesquisa, filtro por turma, formulário de registo/edição e validações (C); e a tabela reutilizável com pesquisa e filtro (D). 
- **Demonstração enviada ao coordenador de turno:** não foi indicado link nem captura de ecrã.
- **Retorno recebido:** não registado no ficheiro fornecido.

- **Issues concluídas:**

  | Issue | Título | Responsável | Situação/motivo conhecido |
  |---|---|---|---|
  | #15 | História: gerir utilizadores | A | Política de acesso/menu por perfil e CRUD de utilizadores foram registados em 14/12; PR com #9, #14 e #15 ainda à espera de revisão. |
  | #16 | Diagrama de classes | A | Não há registo de conclusão neste ficheiro; confirmar no GitHub. |
  | #17 | Filtro de acesso por perfil e menu condicionado | A | A registou política de acesso e menu por perfil em 14/12; confirmar se corresponde à Issue #17 e se foi integrada. |
  | #18 | História: gerir cursos, turnos, classes e turmas | B | O trabalho de B foi integrado no projecto por A, mas este ficheiro não identifica quais entregáveis correspondem a esta Issue; confirmar no PR/quadro. |
  | #19 | Modelo de dados ER (versão final) | B | Estado não confirmado neste ficheiro; verificar entrega e PR. |
  | #20 | Associar alunos a turmas | B | Estado não confirmado; C ainda identificou em 14/12 a necessidade de compatibilizar a associação aluno-turma entre frontend e backend. |
  | #21 | História: entidade Aluno, DAO e API | C | Entidade, DAO e API implementados; confirmar integração, testes dos endpoints e PR antes de considerar concluída. |
  | #22 | Página de lista e formulário de aluno | C | Frontend implementado com listagem, pesquisa, filtro por turma, formulário de registo/edição, validações e melhorias de acessibilidade; integração com API e testes funcionais ainda pendentes. |
  | #23 | Tabela reutilizável com pesquisa e filtro; dados fictícios | D | D registou a tabela reutilizável com filtro e pesquisa como feita em 14/12; confirmar dados fictícios, integração e PR. |
  | #24 | Testes JUnit de autenticação, turma e aluno | D | Não há resultados de execução de testes JUnit registados neste ficheiro. |
  | #25 | Teste de teclado e de contraste | D | Não há resultados formais dos testes de teclado e contraste registados neste ficheiro. |

- **Issues não concluídas e porquê:**

Páginas de login e de administração de utilizadores: A indicou que ainda as iria fazer em 14/12, depois da integração do `api.js` e do layout base de B. O PR de A com #9, #14 e #15 estava à espera de revisão. A integração do frontend de alunos com a API também ficou por testar. As Issues #16, #19, #20, #24 e #25 carecem de confirmação documental.

## Retrospectiva

**O que correu bem:**
- O servidor Java já estava a arrancar e o trabalho de autenticação avançou, incluindo hash PBKDF2, sessões e endpoints de login e logout.
- Foi desenvolvido o CRUD de utilizadores na API.
- Foi implementada a entidade `Aluno`, o DAO e a API com operações de criação, consulta, actualização e remoção.
- A equipa identificou a necessidade de adaptar a remoção de alunos para desactivação lógica, de modo a preservar os registos associados.
- D registou em 14/12 a tabela reutilizável com filtro e pesquisa como concluída.
- Em 14/12, A integrou trabalho de B no `App.java` e resolveu o conflito de merge; C preparou o frontend de gestão de alunos e D indicou que passaria às tarefas da sprint seguinte.

**O que correu mal:**
- B esteve ausente nos registos dos dias 11, 12 e 13/12, o que deixou sem actualização documentada as tarefas de cursos, turnos, classes, turmas, modelo ER e associação de alunos a turmas.
- A página de login e a página de administração estavam dependentes do `api.js` e do layout base de B, segundo o registo de A em 13/12.
- C identificou dificuldades na compreensão e utilização de DAO e DTO, bem como dependências de integração com a base de dados e de confirmação das regras de desactivação lógica.
- A tabela reutilizável só foi registada como concluída em 14/12; não há evidência dos testes JUnit ou dos testes de teclado e contraste.
- O PR de A com #9, #14 e #15 ainda aguardava revisão; a integração do frontend de alunos com a API também ficou pendente.
- O registo de B em 14/12 não foi fornecido directamente; a descrição da sua entrega foi inferida apenas a partir da nota de A sobre a integração do trabalho de B.

**O que vamos mudar na Sprint 3:**
1. Confirmar no planeamento as dependências entre backend, base de dados e frontend, definindo previamente os nomes das tabelas, colunas, endpoints e formatos dos DTOs.
2. Integrar cada módulo com a base de dados principal antes de considerar a respectiva issue concluída.
3. Criar e testar operações pequenas de cada módulo ao longo da sprint, em vez de deixar a integração e os testes para o fim.
4. Quando uma tarefa depender de outro membro, comunicar o bloqueio no próprio dia e combinar uma alternativa ou ajuda do grupo.
5. Actualizar o quadro no momento em que o trabalho muda de estado, abrir PR para revisão e fechar issues apenas através de PR aceite com `Closes #n`, conforme as medidas definidas na retrospectiva da Sprint 1.
6. Confirmar que cada membro realiza pelo menos uma contribuição e uma revisão de código na sprint, registando os PRs correspondentes.

**Desafio a vigiar (Kanban):** Evitar que tarefas bloqueadas por dependências externas permaneçam em «In progress» sem sinalização. Acompanhar o trabalho em curso, tornar os bloqueios visíveis e não iniciar mais tarefas do que a equipa consegue concluir e rever. Confirmar a formulação final com a secção «Desafio a vigiar» do `processo.md`.

## Contribuições da sprint

| Membro | Contribuição (código, testes ou documentação) | Revisão de código feita a |
|---|---|---|
| A (Baptista Francisco) | Política de acesso e menu por perfil; CRUD de utilizadores; integração do trabalho de B no `App.java`, resolução de conflito e testes das rotas protegidas. PR com #9, #14 e #15 à espera de revisão. | B, C e D |
| B (Frederico Bernardo) | Trabalho integrado por A no projecto principal, incluindo `api.js` e layout base, segundo o registo de A de 14/12. Confirmar directamente com B os restantes entregáveis das Issues #18, #19 e #20. | A |
| C (João Gonga) | Entidade `Aluno`, `AlunoDao` e API de alunos; frontend com listagem, pesquisa, filtro por turma, formulário de registo/edição, validações, mensagens de erro e melhorias de acessibilidade. Integração e testes com a API ainda pendentes. | A |
| D (Milonga Graciano) | Tabela reutilizável com filtro e pesquisa, registada como concluída em 14/12; actividades anteriores de documentação do `processo.md`. | C |

## Acompanhamento do fluxo de trabalho – Sprint 2

Durante a Sprint 2, não foi realizado um acompanhamento sistemático do fluxo de trabalho através do quadro Kanban. Não foram registados nem calculados indicadores de acompanhamento, como o trabalho em curso (WIP), o débito (Throughput), a idade dos itens em curso e os tempos de ciclo (Cycle Time).

| Medida | Situação |
|---|---|
| Trabalho em curso | Não monitorizado |
| Débito | Não calculado |
| Idade do item mais antigo | Não acompanhada |
| Tempos de ciclo | Não calculados |

**Interpretação:** A ausência de acompanhamento destas métricas impediu uma avaliação quantitativa do fluxo de trabalho durante a Sprint 2. Não foi possível identificar com precisão o ritmo de conclusão das tarefas, o tempo de execução das actividades ou a existência de acumulação de trabalho.

**Melhoria para a Sprint 3:** Passar a actualizar regularmente o quadro Kanban, registando as datas de entrada e saída de cada tarefa das diferentes etapas. Desta forma, será possível acompanhar as métricas de fluxo e utilizar os resultados para identificar dificuldades e melhorar a organização do trabalho.
## Etiqueta Git

Etiqueta `sprint-2` criada no último commit da sprint, em 15/12/2026. Confirmar no repositório que a etiqueta existe e aponta para o commit final da Sprint 2.