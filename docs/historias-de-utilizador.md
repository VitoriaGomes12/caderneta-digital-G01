# Histórias de utilizador — Caderneta Digital

As histórias estão agrupadas por área funcional. **PM** identifica requisitos do Produto Mínimo; **Extra** identifica funcionalidades adicionais do documento de requisitos.

## Acesso e administração

### HU01 — Autenticação (RF01, PM)
Como utilizador, quero iniciar e terminar sessão com as minhas credenciais, para aceder de forma controlada à aplicação.
- Aceitação: credenciais válidas iniciam sessão; inválidas são recusadas; terminar sessão encerra o acesso.

### HU02 — Gestão de utilizadores e perfis (RF02–RF04, PM)
Como Director, quero gerir utilizadores, atribuir perfis e associar cada coordenador a um único turno, para controlar o acesso.
- Aceitação: operações de registo, listagem, consulta, edição e desactivação; cada utilizador tem perfil; cada coordenador fica associado a um turno.

### HU03 — Gestão de turnos, cursos e classes (RF06–RF08, PM)
Como Director, quero gerir turnos, cursos e classes, para manter a estrutura administrativa actualizada.
- Aceitação: cada entidade permite registar, listar, consultar, editar e remover, respeitando dependências.

## Turmas e alunos

### HU04 — Gestão de turmas (RF09, PM)
Como Coordenador, quero gerir as turmas do meu turno, para organizar os alunos.
- Aceitação: operações CRUD disponíveis apenas sobre turmas autorizadas.

### HU05 — Gestão de alunos (RF10, PM)
Como Coordenador, quero gerir e desactivar alunos do meu turno, para manter os registos actualizados sem perder o histórico.
- Aceitação: registar, listar, consultar, editar e desactivar; validar campos e duplicados; aluno desactivado não deve ser apagado do histórico.

### HU06 — Encarregados e parentescos (RF11–RF12, Extra)
Como Coordenador, quero gerir encarregados e associá-los aos alunos com indicação do parentesco, para manter os vínculos familiares.
- Aceitação: suportar relações de vários-para-vários e guardar o parentesco.

## Ocorrências e medidas

### HU07 — Gestão de ocorrências (RF13, PM)
Como Coordenador, quero registar e gerir ocorrências com data, hora, local, tipo, gravidade e descrição, para documentar acontecimentos.
- Aceitação: operações de manutenção; validação de campos; confirmação antes de remoção irreversível.

### HU08 — Associar alunos e papéis (RF14, PM)
Como Coordenador, quero associar vários alunos a uma ocorrência e indicar o papel de cada um, para registar a participação.
- Aceitação: relação muitos-para-muitos; papéis autor, vítima ou outro; impedir associações duplicadas.

### HU09 — Gerir intervenientes (RF15, PM)
Como Coordenador, quero gerir os intervenientes de uma ocorrência, para registar testemunhas, professores ou funcionários e respectivas observações.
- Aceitação: operações de manutenção; tipo limitado às opções indicadas no requisito; observação registada.

### HU10 — Gerir medidas (RF16, PM)
Como Coordenador, quero registar medidas aplicadas a um aluno numa ocorrência, para documentar a decisão e o prazo.
- Aceitação: guardar descrição, decisão, data da decisão e prazo.

### HU11 — Acompanhar medidas (RF17, PM)
Como Coordenador, quero acompanhar o cumprimento das medidas, para saber quais estão pendentes ou cumpridas.
- Aceitação: guardar estado pendente/cumprida e data de cumprimento; apresentar «em atraso» quando pendente e prazo ultrapassado.

### HU12 — Histórico individual (RF18, PM)
Como Coordenador, quero consultar o histórico cronológico de um aluno, para acompanhar ocorrências e medidas ao longo do tempo.
- Aceitação: apresentar ocorrências e medidas por ordem cronológica; incluir contactos/reuniões se existirem.

## Funcionalidades Extra

### HU13 — Contactos com encarregados (RF19, Extra)
Como Coordenador, quero registar e consultar contactos com encarregados, para acompanhar a comunicação.
- Aceitação: guardar data, meio, resumo e, opcionalmente, ocorrência relacionada.

### HU14 — Reuniões e lembretes (RF20–RF21, Extra)
Como Coordenador, quero gerir reuniões e receber um lembrete 24 horas antes, para acompanhar compromissos.
- Aceitação: guardar data/hora, assunto, aluno ou turma, encarregado e estado; criar lembrete no prazo definido.

### HU15 — Notificações (RF22, Extra)
Como Coordenador, quero consultar notificações e marcá-las como lidas, para acompanhar avisos da aplicação.
- Aceitação: listar notificações do coordenador e actualizar estado de leitura.

### HU16 — Resumo por turma (RF23, Extra)
Como Coordenador, quero consultar o número de ocorrências por turma num período, para analisar o meu turno.
- Aceitação: pedir data inicial/final e limitar às turmas do turno.

### HU17 — Resumo por turma e turno (RF24, Extra)
Como Director, quero consultar ocorrências por turma e turno num período, para analisar a actividade global.
- Aceitação: pedir período e apresentar totais por turma e turno.

### HU18 — Indicadores de medidas (RF25–RF26, Extra)
Como Coordenador, quero consultar indicadores e medidas em atraso, para acompanhar o cumprimento.
- Aceitação: apresentar totais por estado, percentagem de cumprimento e lista com aluno, medida e prazo.

## Critérios transversais
Todas as histórias devem respeitar permissões por perfil/turno, validação, acessibilidade, responsividade, mensagens de erro claras e utilização de dados fictícios nos testes, conforme RNF01–RNF19.
