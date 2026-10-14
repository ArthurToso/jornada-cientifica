# ADR-013 — Foto de perfil guardada pelo módulo `arquivo`

- **Status:** aceito
- **Data:** 2026-10-14
- **Contexto:** JC0064 (RF58). O usuário pode enviar, trocar e remover uma foto de
  perfil, que aparece no lugar das iniciais em todos os avatares: card do menu, conversa
  da etapa, listas de alunos da turma e comentários da Comunidade. A foto é um arquivo, e
  guardar arquivo já é trabalho do módulo `arquivo` (ADR-003: filesystem, banco guarda só
  o caminho). O dado "esta é a foto do usuário" é da `identidade`.

---

## 1. Decisão

**O módulo `arquivo` recebe a imagem, guarda e avisa a `identidade` qual é a foto.** A
`identidade` só guarda o id do arquivo (`idt_usuario.foto_arquivo_id`, sem FK, ADR-007) e
não depende de nenhum outro módulo.

```
tela ──PUT /api/arquivos/fotos-de-perfil/eu──▶ arquivo (FotoDePerfilService)
                                               ├─ valida PNG/JPEG ≤ 2 MB e grava (ADR-003)
                                               ├─ IdentidadeFacade.trocarFotoDePerfil ─▶ identidade
                                               │     (devolve o id da foto anterior)
                                               └─ apaga a anterior depois do commit
```

Rotas, todas no módulo `arquivo`:

| Rota | Quem | O quê |
|---|---|---|
| `PUT /api/arquivos/fotos-de-perfil/eu` | o próprio usuário (id do token) | envia ou troca |
| `DELETE /api/arquivos/fotos-de-perfil/eu` | o próprio usuário | remove; volta às iniciais |
| `GET /api/arquivos/fotos-de-perfil/{usuarioId}` | qualquer autenticado | a imagem, ou 404 sem foto |

A origem nova `FOTO_PERFIL` em `OrigemArquivo`: qualquer autenticado baixa (a foto é vista
por outras pessoas) e pode ser excluída (trocar de foto apaga a anterior).

## 2. Por que no `arquivo`, e não na `identidade`

A primeira versão do plano punha o caso de uso na `identidade`, chamando a
`ArquivoFacade`. Isso fecharia um **ciclo entre três módulos**:

```
identidade ──▶ arquivo ──▶ turma ──▶ identidade
               (ArquivoService usa a TurmaFacade para saber se o professor
                ensina o autor de uma produção)
                          (MatriculaService e TurmaService usam a IdentidadeFacade)
```

O Spring Boot nem sobe com esse ciclo de injeção por construtor, e um ciclo de regra de
negócio entre módulos é o que o monólito modular (ADR-007) existe para evitar. No sentido
escolhido, `arquivo → identidade`, não há ciclo: a `identidade` não depende de ninguém.

O custo é que o caso de uso "trocar minha foto" mora longe do usuário, no módulo de
armazenamento. As rotas ficam sob `/api/arquivos/` para deixar isso visível.

## 3. Como a tela mostra a foto

Um `<img src>` não envia o cabeçalho `Authorization`, e a rota exige login. O componente
`jc-avatar` baixa a foto como blob pelo `HttpClient` (que manda o token) e usa uma URL de
objeto, o mesmo caminho do download de arquivos. A busca é **pelo id do usuário**, que
todas as telas com avatar já têm (autor do comentário, `professorId` do parecer, aluno da
turma, o próprio usuário). Assim, nenhum DTO de `submissao`, `turma` ou `comunidade`
precisou mudar.

O serviço do frontend guarda a foto de cada id e também quem **não** tem foto (404), para
uma lista com o mesmo autor várias vezes não repetir pedidos.

## 4. Validação da imagem

- Só PNG ou JPEG, até 2 MB (decisão de 14/10/2026).
- O formato é conferido nos primeiros bytes do arquivo (`AssinaturaDeImagem`: PNG começa
  com `89 50 4E 47 0D 0A 1A 0A`, JPEG com `FF D8 FF`), não só no `Content-Type`, que é um
  texto que o cliente escolhe.
- O nome no disco é o UUID do registro, como em todo arquivo (ADR-003): o nome enviado
  nunca vira caminho.

## 5. Alternativas descartadas

- **`identidade` chamando a `ArquivoFacade`.** Fecharia o ciclo da seção 2.
- **A mesma coisa com `@Lazy`.** Faria a aplicação subir, mas o ciclo entre os módulos
  continuaria no código. Resolveria o sintoma, não a fronteira.
- **Tirar `arquivo → turma` primeiro** (mover a checagem "o professor ensina o autor?"
  para quem chama o download). Deixaria `identidade → arquivo` limpo, mas mexe no download
  de todas as produções; caberia numa issue própria, sem ganho para o usuário agora.
- **Guardar a imagem na própria `identidade`** (pasta própria ou `bytea`). Duplicaria o
  armazenamento que o ADR-003 já resolve, ou contrariaria a decisão de não guardar bytes
  no banco.
- **Levar o id da foto nos DTOs de cada módulo.** Mexeria em DTOs e Facades de
  `submissao`, `turma` e `comunidade`; a busca pelo id do usuário dispensa isso.

## 6. Consequências

- Nova dependência `arquivo → identidade` pela `IdentidadeFacade` (três métodos:
  `trocarFotoDePerfil`, `removerFotoDePerfil`, `obterFotoDePerfil`).
- A `identidade` continua sem depender de outro módulo.
- Fotos de perfil passam a contar no backup do diretório de arquivos (ADR-003).
