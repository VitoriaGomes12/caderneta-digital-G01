# Processo do grupo: Caderneta Digital do Coordenador

Engenharia de Software I · ISPTEC · Turma EINF5-M1 · Grupo 01

## Calendário do projecto

| Sprint | Datas | Duração |
|---|------------|-------------|
| 1 | 7 a 10 Dez 2026 | 4 dias |
| 2 | 11 a 14 Dez 2026 | 4 dias |
| 3 | 15 a 18 Dez 2026 | 4 dias |
| 4 | 19 a 21 Dez 2026 | 3 dias |
| 5 | 22 Dez 2026 | 1 dia (entrega) |

Nota: o projecto começou a 7/12 por motivos internos do grupo, por isso as Sprints 4 e 5 são mais curtas.

## Valores do grupo (Actividade 1)

| Valor do Manifesto Ágil | Decisão concreta do grupo | O que continua a ter valor no lado direito |
|---|---|---|
| Indivíduos e interacções mais do que processos e ferramentas | | |
| Software funcional mais do que documentação abrangente | | |
| Colaboração com o cliente mais do que negociação de contratos | | |
| Responder a mudanças mais do que seguir um plano | | |

Explicação: porque «mais do que» não significa «em vez de».

## Equipa (Actividade 2)

| Membro | Responsabilidade (Product Owner, Scrum Master ou Developer) | Tarefas no projecto |
|---|---|---|
| | | |

Responsabilidades e papéis: o que muda com a escolha de palavras do Scrum Guide 2020.

## Eventos (Actividade 3):
    Papéis: A = Scrum Master, D = Product Owner, B e C = Developers (todos fazem frontend e backend). Stakeholder: o professor (Judson Paiva).

| Evento | Propósito | Quem participa | Máximo no Guia (sprint de 1 mês) | Duração escolhida (sprint de 4 dias) | O que sai do evento |

|---|---|---|---|---|---|
| **Sprint** | Contentor dos outros eventos; transformar ideias em valor num período fixo | Toda a Scrum Team (A, B, C, D) | 1 mês | 4 dias reais (= 2 semanas simuladas) | Um Incremento utilizável que cumpre a Definição de Pronto |
| **Planeamento da Sprint** | Decidir porque é que a sprint é valiosa, o que se faz e como | Toda a Scrum Team; o PO propõe, os Developers selecionam e planeiam | 8 horas | 1h30, no primeiro dia da sprint | Objectivo da sprint e Backlog da sprint (tarefas no quadro do GitHub, com responsável) |
| **Reunião Diária** | Ver o progresso rumo à meta e ajustar o plano do dia seguinte | Developers; o SM e o PO participam, porque também trabalham em tarefas | 15 minutos, todos os dias úteis | Escrita: 3 linhas por pessoa no ficheiro da sprint, até 10 min, todos os dias | Quadro atualizado, impedimentos visíveis e plano para o dia seguinte |
| **Revisão da Sprint** | Inspecionar o resultado da sprint e decidir adaptações | Scrum Team e stakeholders (o professor, quando possível) | 4 horas | 45 min, no último dia da sprint | Incremento demonstrado, feedback e Backlog do producto ajustado |
| **Retrospectiva da Sprint** | Planear melhorias na qualidade e eficácia da equipa | Só a Scrum Team | 3 horas | 45 min, no último dia, depois da Revisão | Melhorias acordadas (1 a 2), medidas do Kanban registadas e tag `sprint-N` |

### Justificação das durações

- **Proporção real.** Uma sprint de 1 mês tem cerca de 20 dias úteis e a nossa tem 4, ou seja, 1/5 do tempo. Aplicando essa proporção, o planeamento passa de 8h para cerca de 1h36, a Revisão de 4h para cerca de 48 min e a Retrospective de 3h para cerca de 36 min. Arredondámos para 1h30, 45 min e 45 min. O Guia diz que, **em sprints mais curtas, os eventos são normalmente mais curtos.**
- **Máximos, não metas.** Se acabarmos antes, terminamos o evento.
- **Ordem no último dia.** A Revisão vem primeiro (é o penúltimo evento) e a Retrospective conclui a sprint, como diz o Guia.

### Adaptações e porquê

- **Reunião Diária escrita.** Cada pessoa escreve o que fez, o que vai fazer e o que a bloqueia. Fazemo-lo assim porque os horários são diferentes e as sprints são muito curtas, e o ficheiro fica como registo e dá transparência. O Guia 2020 deixa a estrutura da Daily à escolha dos Developers, desde que se foque na meta da sprint e produza um plano para o dia seguinte. O risco é perder a conversa em tempo real, por isso, se alguém escrever um bloqueio, o Scrum Master (A) contacta essa pessoa nesse mesmo dia.
- **Semana simulada.** É uma regra do laboratório para treinar o ritmo de uma empresa e só muda a escala do tempo, não as regras do Scrum.
- **Revisão sem o professor.** Se o professor não puder estar presente, fazemos a Revisão entre nós e recolhemos o seu feedback depois.
- **Sprint 4.** A Revisão e a Retrospective coincidem com a reflexão final e o fecho do relatório (22 Dez, antes das 20h).

## Objectivo do Produto e Definição de Pronto (Actividade 4):

    | Artefacto | Compromisso associado |
    |---|---|
    | Backlog do producto | Objectivo do Produto (Product Goal) |
    | Backlog da sprint | Objectivo da Sprint (Sprint Goal) |
    | Incremento | Definição de Pronto (Definition of Done) |

### Objectivo do Produto (Product Goal)

Permitir que coordenadores, professores e direção do ISPTEC registem ocorrências disciplinares com vários alunos e testemunhas, acompanhem as medidas aplicadas até serem cumpridas e consultem o histórico de cada aluno, vendo cada perfil apenas o que lhe cabe ver.

O produto mínimo para o atingir é: login, turmas e alunos, ocorrências, medidas e histórico, fechado a 20 Dez. Encarregados, reuniões, notificações, relatórios e publicação online são extras, só se sobrar tempo.

### Objectivo da Sprint 1 (Sprint Goal)

Ter o projeto montado e o login a funcionar, com o quadro do GitHub organizado e os casos de uso e o protótipo das páginas prontos até 10 Dez, para que a equipa possa construir turmas, alunos e ocorrências a partir da Sprint 2.

Porque é valiosa: sem login e sem base do projeto não há perfis nem dados, e sem casos de uso e protótipo os restantes módulos seriam construídos às cegas.

### Definição de Pronto (Definition of Done)

Uma tarefa só está pronta quando cumpre **todos** estes pontos:

1. **Revista:** o trabalho está num pull request revisado e aprovado por outra pessoa, segundo a revisão em anel (A revê B, B revê C, C revê D, D revê A).
2. **Integrada:** foi juntada ao ramo principal do repositório, sem conflitos por resolver.
3. **A funcionar:** corre de ponta a ponta (frontend e backend, quando aplicável) com dados de teste inventados, nunca dados reais.
4. **Testada:** passou nos testes automáticos que existirem para essa parte e foi testada à mão, incluindo só com teclado e no telemóvel quando for uma página.
5. **Com permissões corretas:** cada perfil vê e faz só o que lhe é permitido.
6. **Sem erros conhecidos:** não há erros abertos que impeçam o uso da funcionalidade.
7. **Visível no quadro:** a tarefa está em «Concluída» no quadro e a reunião diária escrita reflete isso.

Para entregas que não são código (diagramas, protótipo, `processo.md`), aplicam-se os pontos 1 e 7, e o ficheiro tem de estar guardado no repositório.

## Porque cada artefacto tem um compromisso

Segundo o Guia do Scrum 2020, cada artefacto contém um compromisso para assegurar que fornece informação que aumenta a transparência e o foco, e contra o qual o progresso pode ser medido. Estes compromissos existem para reforçar o empirismo e os valores do Scrum, tanto na Scrum Team como nos stakeholders. Sem uma referência clara, não há como inspecionar com honestidade se se avançou, e sem inspeção não há adaptação.

- **Backlog do Producto e Objectivo do Produto.** O Backlog do producto é uma lista que vai mudando, por isso precisa de uma direção. O Objectivo do Produto descreve o estado futuro do produto e serve de meta para o planeamento da equipa. O resto do Backlog do producto surge para definir o que é preciso para o cumprir. É o objetivo a longo prazo: a equipa cumpre-o (ou abandona-o) antes de assumir o seguinte.
- **Backlog da Sprint e Objectivo da Sprint.** O Backlog da sprint é o plano dos Developers e vai sendo atualizado durante a sprint. O Objectivo da Sprint é o único objetivo da sprint e cria coerência e foco, para a equipa trabalhar em conjunto e não em iniciativas separadas. Dá flexibilidade quanto ao trabalho exacto: se as tarefas se revelarem diferentes do esperado, os Developers negoceiam o âmbito com o Product Owner sem afectar a meta.
- **Incremento e Definição de Pronto.** A Definição de Pronto descreve formalmente o estado do Incremento quando cumpre as medidas de qualidade exigidas. Cria transparência porque dá a todos a mesma compreensão do que significa «concluído». No momento em que um item do Backlog do producto satisfaz a Definição de Pronto, nasce um Incremento.

## O que acontece a um item que não cumpre a Definição de Pronto

O Guia é claro: o trabalho não pode ser considerado parte de um Incremento a menos que cumpra a Definição de Pronto. Um item que no fim da sprint não a cumpra **não pode ser lançado nem sequer apresentado na Revisão da Sprint**. Regressa ao Backlog do producto para consideração futura.

Na prática, no nosso grupo:

- Não há «quase pronto» nem «80% feito». Um formulário que funciona mas não foi revisto ou testado não conta para o Incremento da sprint e não se demonstra na Revisão.
- O item volta ao Backlog do Producto e o Product Owner (D) decide a sua ordem. Pode voltar a ser selecionado no Planeamento da Sprint seguinte, mas não tem prioridade automática.
- A Revisão mostra só o que está realmente pronto, o que dá transparência sobre o estado verdadeiro do produto e permite adaptar o plano.
- A Retrospectiva deve perguntar porque falhou (tarefa demasiado grande, revisão tardia, testes deixados para o fim) e propôr uma melhoria.
- Atenção à Sprint 4: depois dela não há outra sprint, e o produto mínimo fecha a 20 Dez. Um item não pronto nessa altura fica fora da entrega, por isso convém terminarmos e rever cedo.

## Regras do quadro (Actividade 5)

### Práticas do Kanban no nosso quadro
1. Visualizar o fluxo:
2. Limitar o trabalho em curso:
3. Gerir o fluxo:

### Colunas e significado

| Coluna | O que significa um item estar aqui |
|---|---|
| A fazer | |
| Em curso | |
| Em revisão | |
| Concluído | |

### Limite de trabalho em curso («Em curso»)
Limite: ... Justificação: ...

## Desafio a vigiar (Actividade 6)

Fonte: Ahmad, Markkula e Oivo (2013).

- Benefícios do Kanban relatados no estudo (2):
- Desafios relatados no estudo (2):
- Desafio escolhido para este projecto e o que vamos fazer para o reduzir:

Revisão por sprint (actualizar em cada retrospectiva):

| Sprint | O que observámos | O que mudámos |
|---|---|---|
| 1 | | |

## Como combinamos o Scrum e o Kanban (Actividade 7)

| Aspecto | Scrum | Kanban |
|---|---|---|
| Ritmo das entregas | | |
| Responsabilidades | | |
| Mudanças a meio do ciclo | | |
| Medidas | | |

- O que vem do Scrum:
- O que vem do Kanban:
- Como as medidas de fluxo apoiam a reunião diária e a retrospectiva:

## Ferramentas

| Ferramenta | Para que serve | Justificação |
|---|---|---|
| Git e GitHub | | |
| GitHub Projects | | |
| Java (servidor HTTP do JDK) + SQLite | | |
| JavaScript e Bootstrap | | |
| (outras, se existirem) | | |

## Regras de uso da IA (Actividade 8):
    
    |Claude ia|08-12-2026|Quais são os papéis do Scrum e os seus eventos (reponda por si só, sem consultar o guia)?|
**Resposta Obtida:** Dito por mim, com o que sei de Scrum.

Papéis

Product Owner: decide o que se constrói e em que ordem. Representa os interesses dos stakeholders e é a única voz sobre as prioridades do Product Backlog.
Scrum Master: não é chefe da equipa. É quem ajuda todos a perceber e a praticar o Scrum, remove obstáculos e protege a equipa de interrupções. Funciona como um treinador e facilitador.
Developers: quem faz o trabalho. Decidem sozinhos como transformar os itens em algo utilizável e têm de ter, em conjunto, todas as competências necessárias (no vosso caso, frontend, backend, testes e documentação).

Antes de 2020 falava-se em "Equipa de Desenvolvimento", mas hoje o Scrum fala numa só equipa com três responsabilidades, sem subequipas.

Eventos

Sprint: o ciclo de duração fixa (no máximo um mês) dentro do qual tudo acontece.
Sprint Planning: no início, a equipa define a meta da sprint e escolhe e planeia o trabalho.
Daily Scrum: curta, diária, para os Developers verem se vão a caminho da meta e ajustarem o plano. No vosso caso é escrita.
Sprint Review: no fim, mostra-se o que ficou pronto aos stakeholders e recolhe-se feedback para decidir o que fazer a seguir.
Sprint Retrospective: a equipa olha para a sua própria forma de trabalhar e decide o que melhorar na sprint seguinte.

A ideia que liga tudo é o ciclo de transparência, inspeção e adaptação. Os eventos existem para vocês olharem regularmente para o que fizeram e corrigirem o rumo.

Em suma, **a claude ia** não disse nada contrário ao Guia, só uma frase que ele não sustenta "a proteção contra interrupções". O que escapou-a foram os números (8h, 15 min, 4h, 3h), responsabilidades enumeradas e o Objectivo do Producto.