# Requisitos não funcionais — Caderneta Digital

Este documento reúne os requisitos não funcionais aplicáveis à aplicação inteira, não apenas ao módulo de ocorrências. Os identificadores e critérios de verificação seguem o documento de requisitos do sistema.

| ID | Categoria | Requisito | Verificação |
|---|---|---|---|
| RNF01 | Restrição | Guardar os dados numa base de dados relacional SQLite. | Inspecção do ficheiro `.db` e de `schema.sql`. |
| RNF02 | Usabilidade: estado do sistema | Dar feedback visual em até 1 segundo após cada acção e mostrar progresso nas operações demoradas. | Teste manual com cronómetro. |
| RNF03 | Usabilidade: linguagem | Usar português, vocabulário escolar e ícones familiares, sem jargão técnico. | Validação do protótipo com o coordenador. |
| RNF04 | Usabilidade: saídas | Disponibilizar Cancelar e Voltar nos formulários; nas eliminações, permitir desfazer ou pedir confirmação. | Revisão dos formulários e teste de eliminação. |
| RNF05 | Usabilidade: validação | Impedir submissão com campos obrigatórios vazios ou formatos inválidos. | Testes manuais e JUnit. |
| RNF06 | Usabilidade: confirmação | Exigir confirmação explícita, com consequência clara, antes de operações irreversíveis. | Testar cada operação irreversível. |
| RNF07 | Usabilidade: minimalismo | Mostrar apenas os campos, acções e informações necessários; dividir formulários longos em secções e colocar opções secundárias em menus expansíveis. | Revisão do protótipo e da aplicação. |
| RNF08 | Usabilidade: erros | Destacar o campo afectado e mostrar junto dele a causa e como corrigir. | Testes de erro em cada formulário. |
| RNF09 | Segurança | Guardar palavras-passe apenas como hash BCrypt, nunca em texto simples. | Inspecção da tabela de utilizadores e testes de login. |
| RNF10 | Segurança | Validar no servidor permissões por perfil e turno em todas as rotas. | Testes de autorização (401/403). |
| RNF11 | Segurança | Usar consultas parametrizadas (`PreparedStatement`) e escapar texto apresentado no ecrã. | Revisão de código e teste com texto malicioso. |
| RNF12 | Segurança | Terminar a sessão após 30 minutos de inactividade. | Teste com tempo controlado. |
| RNF13 | Acessibilidade (WCAG 2.2) | Garantir contraste mínimo de 4,5:1. | Verificador de contraste. |
| RNF14 | Acessibilidade (WCAG 2.2) | Permitir utilização integral por teclado e manter foco visível. | Percorrer páginas com Tab, Enter e Esc. |
| RNF15 | Acessibilidade (WCAG 2.2) | Associar etiquetas aos campos e fornecer alternativas textuais para gráficos/imagens. | Revisão HTML e, se possível, leitor de ecrã. |
| RNF16 | Responsividade | Permitir utilização em computador e telemóvel, a partir de 360 px. | Teste em viewport de 360 px e telemóvel. |
| RNF17 | Dados pessoais | Usar dados fictícios de alunos, encarregados e funcionários em testes e demonstrações, em cumprimento da Lei n.º 22/11. | Revisão dos dados de teste e capturas. |
| RNF18 | Instalação | Permitir execução local seguindo o README. | Instalação numa máquina sem o projecto. |
| RNF19 | Segurança: erros | Não mostrar excepções ou erros SQL ao utilizador; apresentar mensagem geral e registar detalhe no servidor. | Provocar erros controlados e verificar resposta/log. |

## Aplicação transversal
Estes requisitos aplicam-se às áreas de autenticação, administração, turmas, alunos, ocorrências, medidas e histórico. Os requisitos Extra também devem respeitá-los caso sejam implementados.
