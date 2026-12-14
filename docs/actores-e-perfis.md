# Actores e perfis — Caderneta Digital

## Objectivo
Este documento descreve os actores e os limites de acesso da aplicação como um todo, com base nos requisitos funcionais RF01–RF26.

## Actores

### Utilizador
Representa qualquer pessoa autenticada na aplicação.
- Iniciar sessão com nome de utilizador e palavra-passe.
- Terminar sessão.

### Director
É responsável pela administração global.
- Gerir utilizadores e atribuir perfis.
- Associar cada coordenador a um único turno.
- Gerir turnos, cursos e classes.
- Consultar o resumo de ocorrências por turma e por turno, no período escolhido (RF24, Extra).

### Coordenador de turno
Gere a informação operacional do seu turno.
- Gerir turmas e alunos do seu turno.
- Gerir ocorrências e associá-las a vários alunos, identificando o papel de cada um.
- Gerir intervenientes das ocorrências.
- Gerir medidas e acompanhar o seu cumprimento.
- Consultar o histórico individual dos alunos do seu turno.
- Funcionalidades Extra: encarregados e parentescos, contactos, reuniões, lembretes, notificações e resumo de ocorrências por turma.

## Regras de acesso
1. As funcionalidades são condicionadas pelo perfil do utilizador (RF05).
2. O coordenador pertence a um único turno (RF04) e só pode consultar/gerir os dados permitidos desse turno (RF05).
3. O Director tem acesso administrativo global às funcionalidades que lhe são atribuídas.
4. A autorização deve ser verificada no servidor em todas as operações; esconder opções no menu não é controlo de segurança (RNF10).

## Âmbito
Os requisitos RF01–RF10 e RF13–RF18 pertencem ao Produto Mínimo (PM), segundo o documento de requisitos. RF11–RF12 e RF19–RF26 estão identificados como Extra. Esta classificação é preservada nos documentos, sem apresentar funcionalidades Extra como obrigatórias para o PM.
