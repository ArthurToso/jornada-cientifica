# Status semanal — mensagem para a orientação

Este arquivo guarda a **mensagem de status enviada ao grupo do WhatsApp** antes de cada
reunião de orientação. É um documento vivo: a cada semana o conteúdo é atualizado no
lugar, não duplicado.

A mensagem fica dentro de um bloco de código porque o WhatsApp usa `*asterisco*` para
negrito — o bloco preserva os asteriscos na hora de copiar e colar.

- **Última atualização:** 05/10/2026
- **Reunião correspondente:** 05/10/2026
- **Referência do código:** commit `055d060` na `main`
  (período coberto: `7e23882..055d060`, 39 issues concluídas)
- **Companheiros:** [estado-da-implementacao.md](estado-da-implementacao.md) ·
  [backlog-retroativo.md](backlog-retroativo.md) · [requisitos.md](requisitos.md)

---

## Mensagem da semana

```text
*Reunião de orientação — Jornada Científica*
*Atualização de 05/10*

Desde a orientação de 21/09 foram 39 itens do backlog concluídos. Tudo o que
foi pedido na reunião passada está implementado, e a jornada agora funciona
ponta a ponta: do título ao artigo final montado.

━━━━━━━━━━━━━━━━━━━

*1. O QUE VOCÊS PEDIRAM NA ÚLTIMA REUNIÃO — TUDO ENTREGUE*

*Fases 3, 4 e 5, com os nomes novos*
• Fase 3 "Arquiteto de Metodologia" — etapa Metodologia
• Fase 4 "Mestre de Resultados" — seção de Resultados
• Fase 5 — Resumo, Conclusão, Palavras-chave e Edição final do artigo
• Com isso as 5 fases estão completas e jogáveis

*Benefícios*
• Professor cadastra benefícios por fase, com texto e anexo
• Aluno recebe automaticamente ao concluir a fase
• Professor marca o benefício como utilizado
• Benefício de orientação abre o WhatsApp do professor com a mensagem
  pronta — o aluno só clica em enviar

*Central de notificações (sino)*
• Sino com contador de não lidas em todas as telas
• Avisos de: trabalho avaliado, nova entrega para o professor, matrícula em
  turma, subida de nível e benefício recebido
• Tudo dentro do sistema, sem e-mail, como foi decidido

*Matrícula por lista*
• Professor vê os alunos ainda sem turma e matricula clicando, sem precisar
  digitar e-mail

*Identidade visual*
• Paleta aplicada em todas as telas, com tema claro e escuro
• Novo mapa da trilha, com as medalhas das fases
• A fundamentação ficou registrada em documento de design

*Ajustes pontuais*
• Artigos de referência: de 3 a 5 PDFs, e o aluno pode trocar ao revisar
• A etapa seguinte só abre após a aprovação da anterior (antes abria no envio)

━━━━━━━━━━━━━━━━━━━

*2. O ARTIGO FINAL JÁ EXISTE — maior avanço do período*

• O sistema monta o artigo com o que o aluno teve aprovado em cada fase
• Preview dentro do site: folha A4, duas colunas, paginação e zoom. O aluno
  acompanha o artigo tomando forma a cada fase concluída
• Figuras com legenda e fonte, inseridas no editor e numeradas
• Referências bibliográficas: o aluno cadastra artigo, livro ou site, insere
  a citação no texto, e o sistema numera na ordem de aparição e monta a
  lista de referências
• Exportação em .zip pronto para abrir no Overleaf (artigo.tex,
  referencias.bib e as imagens)

━━━━━━━━━━━━━━━━━━━

*3. BIBLIOTECA DE MATERIAIS — ENTREGUE*

• Professor publica materiais, edita, controla a visibilidade e remove
• Aluno busca no catálogo, baixa, e assiste vídeo na própria tela
• Materiais recomendados conforme a fase atual do aluno
• Estatísticas de acesso para o professor

━━━━━━━━━━━━━━━━━━━

*4. SAÚDE TÉCNICA*

• 455 testes automatizados no backend (eram 243), todos passando
• 240 testes de tela no frontend (eram 122)
• 40 migrations de banco (eram 16) e 12 decisões de arquitetura documentadas
• Corrigimos entradas inválidas que respondiam erro 500 e um teste instável

━━━━━━━━━━━━━━━━━━━

*5. O QUE AINDA FALTA*

• Missão interativa em RPG Paper Maker — a tela e a navegação existem, o
  jogo ainda não foi embutido
• Comunidade/fórum — única funcionalidade macro ainda não iniciada
• PDF gerado pela própria plataforma (hoje: preview no site + .zip do Overleaf)
• Foto de perfil e recuperação de senha por e-mail
• Infraestrutura: hospedagem com HTTPS, backup, teste de carga,
  responsividade e compatibilidade de navegadores

━━━━━━━━━━━━━━━━━━━

*6. DÚVIDAS PARA HOJE*

*🔴 Fechamento editorial da Fase 5*

1) *Ordem das seções.* Hoje o Resumo e as Palavras-chave saem depois da
   Conclusão, porque seguem a ordem das etapas da Fase 5. No padrão
   acadêmico eles vêm logo depois do título. Reordenamos?

2) *Abstract em inglês:* o artigo precisa ter nesta versão da plataforma? Se
   sim, com qual limite de caracteres?

3) *Autoria e afiliação:* hoje guardamos curso e universidade. Falta algum
   campo obrigatório?

4) *Figuras:* a numeração e o posicionamento atendem ao padrão exigido pelo
   curso?

*🔴 Critério do XP*

5) Os valores de XP de cada etapa e fase foram definidos caso a caso, sem um
   critério explicável — e isso vai ser perguntado na banca. Queremos fixar
   um critério: proporcional ao tamanho exigido do texto, por tipo de
   produção, ou crescente por fase? Observação: mexer no XP muda também os
   limiares de subida de nível.

*🟡 Escopo até a defesa*

6) Comunidade/fórum entra na entrega ou fica registrado como trabalho futuro?

7) A missão em RPG Paper Maker continua no escopo? Se sim, quem produz o
   conteúdo das missões (diálogos, mapas, desafios) e em que prazo?

*🟡 Pontos práticos*

8) As medalhas das Fases 3 e 4 ainda têm os nomes antigos desenhados
   ("Mestre em Metodologia" e "Arquiteto de Testes"). Conseguimos arte nova
   com os nomes atuais?

9) Vai haver aplicação com alunos reais? Se sim, precisamos definir
   hospedagem, HTTPS e backup — e saber se há exigência de comitê de ética
   para coletar dados dos alunos.

━━━━━━━━━━━━━━━━━━━

Posso demonstrar qualquer parte ao vivo. Sugestão de roteiro: a jornada
completa de um aluno até o preview do artigo final, e depois a visão do
professor — fila de avaliação, benefícios, biblioteca e notificações.
```

---

## Dúvidas já respondidas

Toda resposta dada em reunião sai da seção 3 da mensagem e entra aqui, para não se
perder quando a mensagem for reescrita na semana seguinte.

| Data | Pergunta | Resposta | O que mudou no projeto |
|---|---|---|---|
| 21/09/2026 | Conteúdo da Fase 3 | Nome passa a ser **"Arquiteto de Metodologia"**. Uma etapa, "Metodologia", no mesmo editor da Fase 2 (1.500–10.000 caracteres) | JC0037 reescrita; CLAUDE.md, backlog e INVENTARIO atualizados |
| 21/09/2026 | Fase 4 "Arquiteto de Testes": qual o entregável? | Nome passa a ser **"Mestre de Resultados"**; entrega é a **seção de Resultados** (não mais a estrutura completa). Uma etapa, 1.500–10.000 caracteres | JC0038 reescrita; CLAUDE.md, backlog e INVENTARIO atualizados |
| 21/09/2026 | Fase 5: escrever do zero ou montar? | Etapas **Resumo** (500–1.500) e **Conclusão** (1.000–6.000), e **Edição final**: o sistema junta o artigo completo, o aluno ajusta e encaminha. Ajustes ficam só no artigo final | JC0039 e JC0066 reescritas, JC0069 ajustada; RF85–RF86 |
| 21/09/2026 | Artigos de referência: mínimo 3, máximo 10? | **De 3 a 5 PDFs**, e o aluno pode tirar e acrescentar PDFs ao revisar | JC0079; RF20 a atualizar |
| 21/09/2026 | Notificações: só na plataforma ou e-mail? | **Só dentro do sistema**, com sino e lista; sem e-mail por enquanto | JC0043 reescrita como central de notificações; JC0083–JC0086; RF79–RF82 |
| 21/09/2026 | *(pedido novo)* Etapa seguinte abre com o envio ou com a aprovação? | **Só após a aprovação** da anterior | JC0089 |
| 21/09/2026 | *(pedido novo)* Matrícula de alunos | Professor vê os alunos sem turma e matricula por lista, sem digitar e-mail | JC0077; RF75 |
| 21/09/2026 | *(pedido novo)* Identidade visual | Paleta de jogo educacional (azul e turquesa, laranja nas ações, amarelo para recompensa, roxo para especial) com fundamentação bibliográfica | JC0078; JC0071 passa a depender dela |
| 21/09/2026 | *(pedido novo)* Benefícios | Professor cadastra benefícios por fase (texto e anexo), o aluno ganha ao concluir a fase, o professor marca o uso | JC0080–JC0082; RF76–RF78 |
| 21/09/2026 | *(pedido novo)* Contato por WhatsApp | Professor cadastra o WhatsApp; benefício de orientação abre o WhatsApp com a mensagem pronta (o aluno clica em enviar) | JC0087–JC0088; RF83–RF84 |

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
