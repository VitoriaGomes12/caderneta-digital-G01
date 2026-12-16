# Sprint 3 (15 a 18 de Dezembro de 2026)

## Planeamento

**Registado em:** 15/12/2026

**Objectivo da Sprint:** Gerir ocorrências escolares, associar vários alunos a uma ocorrência e registar medidas aplicadas e o seu cumprimento.

### Issues escolhidas

**Objectivo da Sprint:** Registar ocorrências com vários alunos e intervenientes e acompanhar as medidas.

**Issues escolhidas:**

| Issue | Título | Responsável |
|---|---|---|
| #31 | Ocorrências: tabelas, DAO, API e regras (ocorrencia e ocorrência_aluno) | A (Baptista Francisco) |
| #32 | Medidas: API e estados | A (Baptista Francisco) |
| #33 | Formulário de ocorrência com selecção de vários alunos | B (Frederico Bernardo) |
| #34 | Formulário de medida e marcar cumprimento | B (Frederico Bernardo) |
| #35 | Interveniente: API e secção no formulário | C (João Gonga) |
| #36 | Página de detalhes da ocorrência | C (João Gonga) |
| #37 | Testes de ocorrências | C (João Gonga) |
| #38 | Lista de ocorrências com filtros | D (Milonga Graciano) |
| #39 | Medida: entidade e DAO | D (Milonga Graciano) |
| #40 | Testes das medidas | D (Milonga Graciano) |
| #41 | README parcial | D (Milonga Graciano) |
| #42 | Teste no telemóvel | A (Baptista Francisco) |

## Reuniões diárias

### 15/12/2026

- **A (Baptista Francisco):** Fiz: Supervisionei e garanti que todas as tarefas da Sprint2 fossem terminadas. Vou fazer: Ocorrências: tabelas, DAO, API e regras (ocorrencia e ocorrência_aluno). Impedimentos: nenhum.
- **B (Frederico Bernardo):** Nao participou.
- **C (João Gonga):** Fiz: Analisei os conflitos de integração entre AlunoService, AlunoDto, Aluno e pom.xml, identificando as incompatibilidades entre o modelo da entidade e a associação de alunos às turmas. Vou fazer: Corrigir e integrar os módulos de intervenientes, implementar a respectiva API e desenvolver a página de detalhe da ocorrência. Impedimentos: Incompatibilidades entre ficheiros e necessidade de alinhar a estrutura de dados e as dependências do projecto.
- **D (Milonga Graciano)** Fiz: Integrar a tabela com o backend, de modo a apresentar automaticamente os dados após o seu registo no sistema. Vou fazer: Lista de ocorrências com filtros. Impedimentos: nenhum


### 16/12/2026

- **A (Baptista Francisco):** Não participou.
- **B (Frederico Bernardo):** Não participou.
- **C (João Gonga):** Fiz: Implementei a estrutura backend de intervenientes, incluindo modelo, DTO, DAO e serviço, criei a respectiva tabela no schema.sql e integrei a API no controlador e nas regras de autorização. Preparei também uma interface autónoma para gestão de intervenientes. Vou fazer: Desenvolver a página de detalhe da ocorrência e os respectivos testes, integrando a gestão de intervenientes com o módulo de ocorrências. Impedimentos: O módulo de ocorrências e a respectiva tabela ainda não estão implementados pelo Developer B, o que condiciona a integração definitiva e a verificação da existência das ocorrências. A compilação e os testes completos ainda precisam de ser confirmados.
- **D (Milonga Graciano):** Fiz: Comecei o backend das medidas, com a tabela no schema.sql, a entidade Medida e o MedidaDao (guardar e listar por ocorrência), com apoio de IA. Vou fazer: Testar o DAO, implementar o serviço e o controlador das medidas e, depois, a lista de ocorrências com filtros. Impedimentos: O módulo e a tabela de ocorrências ainda não estão implementados pelo Developer B, o que impede testar a gravação de medidas e avançar com a lista. A compilação ainda precisa de ser confirmada.

### 17/12/2026

- **A (Baptista Francisco):** Fiz: [preencher]. Vou fazer: [preencher]. Impedimentos: [preencher].
- **B (Frederico Bernardo):** Fiz: [preencher]. Vou fazer: [preencher]. Impedimentos: [preencher].
- **C (João Gonga):** Fiz: [preencher]. Vou fazer: [preencher]. Impedimentos: [preencher].
- **D (Milonga Graciano):** Fiz: [preencher]. Vou fazer: [preencher]. Impedimentos: [preencher].

### 18/12/2026

- **A (Baptista Francisco):** Fiz: [preencher]. Vou fazer: [preencher]. Impedimentos: [preencher].
- **B (Frederico Bernardo):** Fiz: [preencher]. Vou fazer: [preencher]. Impedimentos: [preencher].
- **C (João Gonga):** Fiz: [preencher]. Vou fazer: [preencher]. Impedimentos: [preencher].
- **D (Milonga Graciano):** Fiz: [preencher]. Vou fazer: [preencher]. Impedimentos: [preencher].

## Revisão da sprint

**Síntese da sprint:** [Descrever o progresso alcançado em relação ao objectivo da Sprint.]

- **O que foi demonstrado:** [Indicar as funcionalidades efectivamente demonstradas.]
- **Demonstração enviada ao coordenador de turno:** [Adicionar link ou captura de ecrã, se existir.]
- **Retorno recebido:** [Registar o feedback recebido ou indicar se não houve retorno.]

### Issues concluídas

| Issue | Título | Responsável | Situação |
|---|---|---|---|
| #31 | Ocorrências: tabelas, DAO, API e regras | Milonga Graciano | [preencher] |
| #32 | Medidas: API e estados | Polly Wanassi | [preencher] |
| #33 | Formulário de ocorrência com seleção de vários alunos | Frederico Bernardo | [preencher] |
| #34 | Formulário de medida e marcar cumprimento | Frederico Bernardo | [preencher] |
| #35 | Interveniente: API e secção no formulário | Milonga Graciano | [preencher] |
| #36 | Página de detalhes da ocorrência | João Gonga | [preencher] |
| #37 | Testes de ocorrências | João Gonga | [preencher] |
| #38 | Lista de ocorrências com filtros | Milonga Graciano | [preencher] |
| #39 | Medida: entidade e DAO | João Gonga | [preencher] |
| #40 | Testes das medidas | Milonga Graciano | [preencher] |
| #41 | README parcial | Milonga Graciano | [preencher] |
| #42 | Teste no telemóvel | Polly Wanassi | [preencher] |

**Issues não concluídas e porquê:**

[Indicar as issues que não foram concluídas e os respectivos motivos.]

## Retrospectiva

**O que correu bem:**
- [preencher]

**O que correu mal:**
- [preencher]

**O que vamos mudar na Sprint 4:**
1. [preencher]
2. [preencher]
3. [preencher]

**Desafio a vigiar (Kanban):** [Indicar o principal desafio relacionado com o fluxo de trabalho que deverá ser acompanhado na próxima sprint.]

## Contribuições da sprint

| Membro | Contribuição (código, testes ou documentação) | Revisão de código feita a |
|---|---|---|
| A (Baptista Francisco) | [preencher] | [preencher] |
| B (Frederico Bernardo) | [preencher] | [preencher] |
| C (João Gonga) | [preencher] | [preencher] |
| D (Milonga Graciano) | [preencher] | [preencher] |

## Acompanhamento do fluxo de trabalho – Sprint 3

[Registar os indicadores de fluxo acompanhados durante a sprint.]

| Medida | Situação |
|---|---|
| Trabalho em curso (WIP) | [preencher] |
| Débito (Throughput) | [preencher] |
| Idade do item mais antigo | [preencher] |
| Tempos de ciclo (Cycle Time) | [preencher] |

**Interpretação:** [Analisar os resultados obtidos ou explicar a ausência de acompanhamento.]

**Melhoria para a Sprint 4:** [Indicar as medidas que serão adoptadas para melhorar o acompanhamento do fluxo.]

## Etiqueta Git

Etiqueta `sprint-3` criada no último commit da sprint, em [data]. Confirmar no repositório que a etiqueta existe e aponta para o commit final da Sprint 3.