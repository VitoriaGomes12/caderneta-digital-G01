> Nota: este ficheiro foi escrito e entrou no repositório a 12/12/2026, depois do fim da Sprint 1 (7 a 10/12). O planeamento, as reuniões e a retrospectiva não foram registados no próprio dia. Os conteúdos abaixo mostram o que aconteceu, com base no quadro e nos PRs.

# Sprint 1 (7 a 10 de Dezembro de 2026)

## Planeamento

**Objectivo da Sprint:** Ter o login por perfil a funcionar sobre uma estrutura base (repositório, quadro, servidor, base de dados e layout).

**Issues escolhidas:** 

| Issue | Título | Responsável |
|---|---|---|
| #2 | Estrutura do repositório e convidar o professor | Milonga Graciano (D) |
| #3 | Criar quadro, iteração, vistas e quadro | Baptista Francisco (A) |
| #4 | Planeamento e registo da Sprint 1 e protótipo | Baptista Francisco (A) |
| #5 | processo.md: valores, equipa e Scrum e Kanban | Frederico Bernardo (B) |
| #6 | processo.md: eventos, artefactos e regras da IA | João Gonga (C) |
| #7 | processo.md: regras do quadro e desafio a vigiar | Milonga Graciano (D) |
| #8 | Projecto Java a arrancar | Baptista Francisco (A) |
| #9 | Login por palavra-passe | Baptista Francisco (A) |
| #10 | Schema.sql base e ligação ao SQLite | Frederico Bernardo (B) |
| #11 | Layout base Bootstrap e api.js | Frederico Bernardo (B) |
| #12 | Casos de uso, actores, perfis e histórias de ocorrências | João Gonga (C) |
| #13 | Requisitos, histórias de turmas e medidas | Milonga Graciano (D) |


## Reuniões diárias

### 07/12/2026
- **A (Baptista Francisco):** Fiz: protótipos da interface. Vou fazer:  quadros do Kanban e o projecto. Impedimentos: nenhum.
- **B (Frederico Bernardo):** Não participou.
- **C (João Gonga):** Fiz: li o Guia do Scrum e os eventos. Vou fazer: tabela dos eventos com as durações da nossa sprint. Impedimentos: nenhum.
- **D (Milonga Graciano):** Fiz: criei o repositório e o README e adicionei os colaboradores. Vou fazer: protecção da main, convite ao professor, requisitos funcionais e não funcionais. Impedimentos: a falta de conhecimento sobre como formular os requisitos levou muito tempo.

### 08/12/2026
- **A (Baptista Francisco):** Fiz: quadros do Kanban, criei o projecto. Vou fazer: colocar o projecto a arrancar. Impedimentos: falta de conhecimento e confusão na leitura do enunciado.
- **B (Frederico Bernardo):** Não participou.
- **C (João Gonga):** Fiz: tabela dos eventos. Vou fazer: artefactos, compromissos e Definição de Pronto. Impedimentos: falta de conhecimento sobre como fazer uma tabela num ficheiro .md.
- **D (Milonga Graciano):** Fiz: requisitos funcionais e não funcionais. Vou fazer: histórias das medidas e das turmas. Impedimentos: associar os requisitos não funcionais às heurísticas de usabilidade (Nielsen) e às regras de acessibilidade (WCAG) levou muito tempo de análise.

### 09/12/2026
- **A (Baptista Francisco):** Fiz: coloquei o projecto a arrancar com o Maven e o servidor. Vou fazer: login por palavra-passe. Impedimentos: nenhum.
- **B (Frederico Bernardo):** Sem registo.
- **C (João Gonga):** Fiz: artefactos, compromissos e Definição de Pronto no processo.md. Vou fazer: casos de uso, actores e perfis. Impedimentos: dependo dos requisitos do D.
- **D (Milonga Graciano):** Fiz: histórias das turmas e medidas. Vou fazer: protótipos. Impedimentos: a falta de domínio das ferramentas para fazer os protótipos atrasou a entrega dos resultados.

### 10/12/2026
- **A (Baptista Francisco):** Fiz: registo da Sprint 1. Vou fazer: começar a Sprint 2. Impedimentos: falta de percepção do que foi pedido no enunciado.
- **B (Frederico Bernardo):** Sem registo.
- **C (João Gonga):** Fiz: diagrama de casos de uso, actores, perfis e histórias de ocorrências. Vou fazer: rever os requisitos do D (PR). Impedimentos: falta de conhecimento sobre como fazer um diagrama de casos de uso.
- **D (Milonga Graciano):** Fiz: estudei os guias e os artigos para os relacionar com o quadro Kanban do grupo. Vou fazer: as secções «Regras do quadro» e «Desafio a vigiar» no processo.md. Impedimentos: nenhum.

## Revisão da sprint

- **Issues concluídas:** 
| #2 | Estrutura do repositório e quadro | Milonga Graciano (D) |
| #3 | Criar quadro, iteração, vistas e convidar judsonp | Baptista Francisco (A) |
| #4 | Planeamento e registo da Sprint 1 | Baptista Francisco (A) |
| #6 | processo.md: eventos, artefactos e regras da IA | João Gonga (C) |
| #12 | Casos de uso, actores, perfis e histórias de ocorrências | João Gonga (C) |
| #13 | Requisitos, histórias de turmas e medidas | Milonga Graciano (D) |


- **Issues não concluídas (transitam para a Sprint 2) e porquê:**

| Issue | Título | Responsável | Motivo |
|---|---|---|---|
| #5 | processo.md: valores, equipa e Scrum e Kanban | Frederico Bernardo (B) |Ausência
| #7 | processo.md: regras do quadro e desafio a vigiar | Milonga Graciano (D) | O tempo que se tirou para se compreender como fazer acabou levando mais tempo que o planeado
| #8 | Projecto Java a arrancar | Baptista Francisco (A) | Falta de conhecimento sobre os conceitos necessários para desenvolver a tarefa
| #9 | Login por palavra-passe | Baptista Francisco (A) | Falta de gestão do tempo entre estudar os conceitos e o desenvolvimento das tarefas |
| #10 | Schema.sql base e ligação ao SQLite | Frederico Bernardo (B) | motivo não justificado e ausência |
| #11 | Layout base Bootstrap e api.js | Frederico Bernardo (B) | motivo não justificado e ausência |


## Retrospectiva


-**O que correu bem**
- Repositório, quadro, vistas e campo de iteração criados.
- Secções do `processo.md` escritas e revistas por outro membro.
- Casos de uso, actores, perfis e requisitos feitos; servidor Java a arrancar.

**O que correu mal:** só 6 das 12 issues planeadas ficaram concluídas. O quadro foi actualizado com atraso (a #7 e a #8 só foram marcadas a 11/12) e os cartões não passaram por «In progress» e «In review». Houve pouco conhecimento das ferramentas, dificuldade em compreender o que o enunciado pedia nas tarefas de documentação e modelação, falta de gestão do tempo e trabalho não distribuído pelos quatro membros.

**O que vamos mudar na Sprint 2:**
1. Cada issue tem a lista de tarefas e cada membro marca as que concluiu.
2. Na reunião diária, cada membro diz onde está o seu cartão e se está bloqueado. Quem fica bloqueado pede ajuda ao grupo depois de 1 hora sem avanço.
3. Cada PR é revisto até ao dia seguinte à abertura.
4. Ler em conjunto a parte da fonte antes de começar uma tarefa nova para o grupo.
5. As issues só fecham pelo PR, com «Closes #n».
6. Mover cada cartão para «In progress» ao abrir o ramo e para «In review» ao abrir o PR.

## Contribuição de cada membro

| Membro | Contribuição | Revisão de código feita a um colega |
|---|---|---|
| Baptista Francisco (A) | Código: #8, PR #30 | Nenhuma |
| Frederico Bernardo (B) | Nenhuma contribuição registada | PR #28 de Milonga Graciano (D) |
| João Gonga (C) | Documentação: #6 e #12 | Nenhuma |
| Milonga Graciano (D) | Documentação: #7, PR #28 | PR #30 de Baptista Francisco (A) |

## Medidas de fluxo

| Medida | Valor |
|---|---|
| Trabalho em curso (máximo atingido) | 3 |
| Débito (issues concluídas na sprint) | 6 |
| Idade do item mais antigo ainda em curso | 1 dia (#10) |

| Issue | Início | Fim | Dias (tempo de ciclo) |
|---|---|---|---|
| #2 | 07/12 | 08/12 | 1 |
| #4 | 07/12 | 08/12 | 1 |
| #13 | 08/12 | 10/12 | 2 |

**Interpretação:** o débito foi de 6 das 12 issues planeadas. As issues concluídas demoraram 1 a 2 dias, por isso o atraso veio das que não chegaram a ser concluídas e do quadro, actualizado com atraso. O trabalho em curso chegou a 3 issues em simultâneo, e o item mais antigo ainda em curso tinha 1 dia (#10). Na Sprint 2, vamos mover os cartões no dia em que o estado muda, abrir um ramo por issue no primeiro dia, rever os PRs até ao dia seguinte e distribuir as issues pelos quatro membros no planeamento.