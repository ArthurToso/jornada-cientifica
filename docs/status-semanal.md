# Status semanal — mensagem para a orientação

Este arquivo guarda a **mensagem de status enviada ao grupo do WhatsApp** antes de cada
reunião de orientação. É um documento vivo: a cada semana o conteúdo é atualizado no
lugar, não duplicado.

A mensagem fica dentro de um bloco de código porque o WhatsApp usa `*asterisco*` para
negrito — o bloco preserva os asteriscos na hora de copiar e colar.

- **Última atualização:** 20/09/2026
- **Reunião correspondente:** 21/09/2026
- **Referência do código:** commit `7e23882` na `main`
- **Companheiros:** [estado-da-implementacao.md](estado-da-implementacao.md) ·
  [backlog-retroativo.md](backlog-retroativo.md) · [requisitos.md](requisitos.md)

---

## Mensagem da semana

```text
*Reunião de orientação — Jornada Científica*
*Status do sistema (20/09)*

Segue um resumo do que já está implementado e rodando, e as dúvidas que
precisamos fechar amanhã.

━━━━━━━━━━━━━━━━━━━

*1. O QUE JÁ FUNCIONA (posso demonstrar ao vivo)*

*Contas e turmas*
• Cadastro público do aluno, login com e-mail e senha, perfis de Aluno e
  Professor com permissões separadas
• Professor cria turma, matricula aluno por e-mail e desmatricula
• Aluno sem turma tem tela própria explicando que precisa ser matriculado
• Tela de configurações da conta com troca de senha

*Trilha e fases*
• Mapa com as 5 fases, desbloqueio sequencial (a fase seguinte só abre
  quando a anterior é concluída)
• Botão "Continuar" na fase atual e "Revisitar" nas fases já concluídas
• Dentro da fase, as produções também abrem em ordem

*Fase 1 — Aprendiz de Título: completa ponta a ponta*
*Fase 2 — Introdução e Fundamentação: completa ponta a ponta*
  (envio dos PDFs de referência + Introdução + Fundamentação Teórica)

*Fluxo de escrita e avaliação*
• Orientação do professor por fase, com texto e anexos
• Editor de texto formatado (negrito, itálico, listas, citação), contador
  de caracteres e dicas contextuais durante a escrita
• Envio de PDFs (artigos de referência) como produção
• Toda submissão é versionada e imutável: nova tentativa vira nova versão,
  o histórico inteiro fica visível em formato de conversa
• Fila de avaliação do professor (pendentes e já avaliadas), com o
  histórico do aluno ao lado na hora de dar o parecer
• Parecer aprova ou pede revisão; item aprovado pode ser reenviado e volta
  para análise, sem perder o XP já ganho

*Gamificação*
• XP, 5 níveis (Iniciante → Cientista), emblema por fase concluída, aviso
  de subida de nível
• XP não é creditado duas vezes pela mesma conquista

*Saúde técnica*
• 243 testes automatizados no backend, todos passando
• 122 testes de tela no frontend
• 16 migrations de banco e 7 decisões de arquitetura documentadas (ADRs)

*Roteiro sugerido da demonstração:* entrar como aluno → mapa → Fase 1 →
escrever o título → enviar → entrar como professor → avaliar → voltar como
aluno → ver feedback, XP, medalha e a Fase 2 liberada.

━━━━━━━━━━━━━━━━━━━

*2. O QUE AINDA NÃO EXISTE*

• Fases 3, 4 e 5 — aparecem no mapa, mas ainda sem tarefas cadastradas
• Missão do RPG Paper Maker — a tela e a navegação existem, o jogo ainda
  não está embutido
• Exportação do artigo final em LaTeX — estudo técnico pronto (ADR-001),
  sem implementação
• Biblioteca de materiais e Comunidade/fórum — ainda não iniciados
• Notificação ao aluno quando a submissão é avaliada
• Recuperação de senha por e-mail

━━━━━━━━━━━━━━━━━━━

*3. DÚVIDAS PARA A REUNIÃO*

*🔴 Bloqueantes (travam o próximo passo)*

*1) Missões em RPG Paper Maker*
Quem produz as missões dos 5 níveis e em que prazo? O conteúdo (diálogos,
mapas, desafios) já existe em algum formato? A missão é obrigatória para
liberar a escrita ou é opcional?

*2) Escopo do TCC*
Biblioteca de materiais e Comunidade/fórum somam ~10 itens do documento de
requisitos e ainda não foram iniciados. Eles entram na entrega ou ficam
registrados como trabalhos futuros? Essa resposta muda bastante o
planejamento até a defesa.

*🟡 Importantes (podemos seguir com a nossa hipótese, mas queremos validar)*

*3) Requisitos que implementamos sem número oficial*
Nove funcionalidades já prontas não têm RF correspondente na especificação
v1.1 — por exemplo: cadastro público do aluno, histórico versionado com
"valor do momento", e a reabertura de etapa já aprovada. Elas viram RF
novos no documento ou já estão cobertas por algum RF existente?

*4) Valores que nós definimos por conta própria*
Precisam de validação pedagógica:
 – XP por fase: 50 / 120 / 100 / 150 / 200
 – Tamanho da Introdução: 1.500 a 6.000 caracteres
 – Tamanho da Fundamentação: 2.000 a 12.000 caracteres
 – Metodologia e Resultados: 1.500 a 10.000 caracteres
 – Resumo: 500 a 1.500; Conclusão: 1.000 a 6.000
Esses números fazem sentido?

*5) Artigo final em LaTeX (Fase 5)*
Nosso estudo indica entregar um .zip pronto para abrir no Overleaf, em vez
de gerar o PDF no servidor (evita instalar LaTeX na hospedagem). Concordam?
O Resumo já virou etapa da Fase 5, mas o template SBC também pede:
 – Abstract (em inglês) e palavras-chave: o aluno escreve no sistema ou
   completa depois no Overleaf?
 – Referências bibliográficas: como o aluno registra?
 – Afiliação: o que entra (curso, universidade)?

*6) Identidade visual — referências*
As cinco referências sobre cores enviadas no grupo estão sendo conferidas
na fonte (volume, páginas, DOI) antes de entrar no artigo. Alguma delas é
indispensável, ou podemos trocar por outra equivalente se alguma não bater?

*7) Onde o sistema vai rodar*
Haverá aplicação com alunos reais durante o TCC? Se sim, precisamos definir
hospedagem, HTTPS e backup — e saber se há exigência de comitê de ética
para coletar dados dos alunos.

━━━━━━━━━━━━━━━━━━━

Qualquer coisa que quiserem ver funcionando na reunião, é só avisar que
deixo preparado.
```

---

## Dúvidas já respondidas

Toda resposta dada em reunião sai da seção 3 da mensagem e entra aqui, para não se
perder quando a mensagem for reescrita na semana seguinte.

| Data | Pergunta | Resposta | O que mudou no projeto |
|---|---|---|---|
| 23/09/2026 | Conteúdo da Fase 3 | Nome passa a ser **"Arquiteto de Metodologia"**. Uma etapa, "Metodologia", no mesmo editor da Fase 2 (1.500–10.000 caracteres) | JC0037 reescrita; CLAUDE.md, backlog e INVENTARIO atualizados |
| 23/09/2026 | Fase 4 "Arquiteto de Testes": qual o entregável? | Nome passa a ser **"Mestre de Resultados"**; entrega é a **seção de Resultados** (não mais a estrutura completa). Uma etapa, 1.500–10.000 caracteres | JC0038 reescrita; CLAUDE.md, backlog e INVENTARIO atualizados |
| 23/09/2026 | Fase 5: escrever do zero ou montar? | Etapas **Resumo** (500–1.500) e **Conclusão** (1.000–6.000), e **Edição final**: o sistema junta o artigo completo, o aluno ajusta e encaminha. Ajustes ficam só no artigo final | JC0039 e JC0066 reescritas, JC0069 ajustada; RF85–RF86 |
| 23/09/2026 | Artigos de referência: mínimo 3, máximo 10? | **De 3 a 5 PDFs**, e o aluno pode tirar e acrescentar PDFs ao revisar | JC0079; RF20 a atualizar |
| 23/09/2026 | Notificações: só na plataforma ou e-mail? | **Só dentro do sistema**, com sino e lista; sem e-mail por enquanto | JC0043 reescrita como central de notificações; JC0083–JC0086; RF79–RF82 |
| 23/09/2026 | *(pedido novo)* Etapa seguinte abre com o envio ou com a aprovação? | **Só após a aprovação** da anterior | JC0089 |
| 23/09/2026 | *(pedido novo)* Matrícula de alunos | Professor vê os alunos sem turma e matricula por lista, sem digitar e-mail | JC0077; RF75 |
| 23/09/2026 | *(pedido novo)* Identidade visual | Paleta de jogo educacional (azul e turquesa, laranja nas ações, amarelo para recompensa, roxo para especial) com fundamentação bibliográfica | JC0078; JC0071 passa a depender dela |
| 23/09/2026 | *(pedido novo)* Benefícios | Professor cadastra benefícios por fase (texto e anexo), o aluno ganha ao concluir a fase, o professor marca o uso | JC0080–JC0082; RF76–RF78 |
| 23/09/2026 | *(pedido novo)* Contato por WhatsApp | Professor cadastra o WhatsApp; benefício de orientação abre o WhatsApp com a mensagem pronta (o aluno clica em enviar) | JC0087–JC0088; RF83–RF84 |

---

## Como atualizar

Roteiro da atualização semanal. Os quatro primeiros passos são levantamento; só depois
a mensagem é reescrita.

1. **Rodar os testes** e anotar os números novos: `.\mvnw.cmd test` dentro de `backend/`
   (PowerShell) e `ng test` dentro de `frontend/`.
2. **Conferir o que entrou na semana:** `git log --oneline` desde o commit citado no
   cabeçalho deste arquivo, e as issues `JCxxxx` fechadas no período.
3. **Conferir o que ainda falta:** `gh issue list --state open` e a coluna *Situação*
   do [backlog-retroativo.md](backlog-retroativo.md).
4. **Conferir as dúvidas em aberto:** a Parte 2 do [requisitos.md](requisitos.md)
   (itens marcados *PROPOSTO — confirmar com a orientadora*) e as seções de pendência
   dos ADRs em [decisoes/](decisoes/).
5. **Reescrever a mensagem** no bloco acima: mover para a seção 1 o que passou a
   funcionar, tirar da seção 2 o que foi entregue, e deixar na seção 3 só as dúvidas
   que continuam sem resposta.
6. **Registrar as respostas** da reunião anterior na tabela de dúvidas respondidas.
7. **Atualizar o cabeçalho:** data, data da próxima reunião e commit de referência.

Uma afirmação só entra na seção 1 da mensagem se houver código, teste ou migration que
a sustente. Protótipo, issue aberta ou requisito documentado não são evidência de
funcionalidade pronta — é o mesmo critério da seção 6 do
[backlog-retroativo.md](backlog-retroativo.md).
