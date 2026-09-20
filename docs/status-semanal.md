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

*1) Conteúdo das Fases 3, 4 e 5*
Precisamos do conteúdo pedagógico para cadastrar as tarefas:
 – Fase 3 (Metodologia): é uma única produção de texto ou tem etapas?
 – Fase 4 "Arquiteto de Testes": o que exatamente o aluno entrega? No nosso
   material consta "estrutura completa do artigo", mas o nome sugere outra
   coisa. Qual é o entregável correto?
 – Fase 5: o aluno escreve o artigo do zero ou o sistema monta a partir do
   que ele já produziu nas fases anteriores?
Para cada tarefa precisamos de: enunciado, dica de apoio e tamanho mínimo
e máximo do texto.

*2) Missões em RPG Paper Maker*
Quem produz as missões dos 5 níveis e em que prazo? O conteúdo (diálogos,
mapas, desafios) já existe em algum formato? A missão é obrigatória para
liberar a escrita ou é opcional?

*3) Escopo do TCC*
Biblioteca de materiais e Comunidade/fórum somam ~10 itens do documento de
requisitos e ainda não foram iniciados. Eles entram na entrega ou ficam
registrados como trabalhos futuros? Essa resposta muda bastante o
planejamento até a defesa.

*🟡 Importantes (podemos seguir com a nossa hipótese, mas queremos validar)*

*4) Requisitos que implementamos sem número oficial*
Nove funcionalidades já prontas não têm RF correspondente na especificação
v1.1 — por exemplo: cadastro público do aluno, histórico versionado com
"valor do momento", e a reabertura de etapa já aprovada. Elas viram RF
novos no documento ou já estão cobertas por algum RF existente?

*5) Valores que nós definimos por conta própria*
Precisam de validação pedagógica:
 – XP por fase: 50 / 120 / 100 / 150 / 200
 – Tamanho da Introdução: 1.500 a 6.000 caracteres
 – Tamanho da Fundamentação: 2.000 a 12.000 caracteres
 – Artigos de referência: mínimo 3, máximo 10 PDFs
Esses números fazem sentido?

*6) Artigo final em LaTeX (Fase 5)*
Nosso estudo indica entregar um .zip pronto para abrir no Overleaf, em vez
de gerar o PDF no servidor (evita instalar LaTeX na hospedagem). Concordam?
E três pontos de conteúdo: o artigo terá resumo/abstract/palavras-chave? Como
o aluno registra as referências bibliográficas? O que entra no campo de
afiliação (curso, universidade)?

*7) Notificações e e-mail*
Avisar o aluno quando o trabalho é avaliado: basta o aviso dentro da
plataforma ou precisa de e-mail? Se precisar de e-mail, temos que definir
qual serviço usar (vale também para a recuperação de senha).

*8) Onde o sistema vai rodar*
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
| — | — | — | Nenhuma resposta registrada ainda |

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
