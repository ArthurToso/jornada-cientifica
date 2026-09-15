# ADR-007 — Adotar monólito modular como arquitetura do backend

- **Status:** aceito (registro retroativo)
- **Data do registro:** 2026-09-15
- **Escopo:** backend

## Contexto

A Jornada Científica concentra autenticação, turmas, progressão da jornada, submissões, arquivos, gamificação, geração do artigo, biblioteca e comunidade em uma única aplicação Spring Boot.

Embora esses domínios pertençam ao mesmo produto e compartilhem o mesmo ciclo de implantação, eles possuem regras próprias e precisam evoluir sem acoplamento direto entre entidades, repositórios e services internos.

A especificação inicial e os primeiros diagramas representavam uma separação clássica em controllers e services, sem registrar uma estratégia explícita para fronteiras de domínio. À medida que o sistema evoluiu, passou a ser necessário proteger essas fronteiras e tornar a arquitetura defensável academicamente.

Este ADR é **retroativo**: documenta uma decisão já refletida no código e nas convenções do projeto. Não introduz a arquitetura agora.

## Decisão

Adotar um **monólito modular**.

Cada pacote de primeiro nível sob `br.ufpr.jornadacientifica` representa um módulo de negócio. Exemplos atuais:

- `identidade`
- `turma`
- `jornada`
- `submissao`
- `arquivo`
- `gamificacao`
- `artigo`
- `biblioteca`
- `comunidade`

Cada módulo organiza internamente suas responsabilidades em API, aplicação, domínio e infraestrutura quando necessário.

### Fronteiras obrigatórias

1. Um módulo não importa `dominio`, `infra` ou `aplicacao` de outro módulo.
2. Comunicação síncrona entre módulos passa por uma `Facade` pública e troca DTOs ou valores simples, nunca entidades JPA.
3. Comunicação assíncrona usa eventos Spring.
4. Eventos consumidos por outros módulos ficam em `api/evento/`, pois fazem parte do contrato público do módulo produtor.
5. Tabelas de módulos diferentes não possuem foreign keys entre si.
6. Referências externas ao módulo são armazenadas como UUIDs opacos e validadas/resolvidas pela Facade do módulo dono do dado.
7. Cada módulo usa prefixo próprio nas tabelas para tornar a propriedade dos dados explícita.

## Alternativas consideradas

### Monólito em camadas sem fronteiras de módulo

**Descartado.** Seria mais simples no início, mas permitiria dependências horizontais entre entidades, repositories e services de qualquer domínio. Isso dificultaria explicar onde cada regra pertence e facilitaria ciclos de dependência.

### Microsserviços

**Descartado.** Os domínios são distintos, mas o projeto é um TCC mantido por uma equipe pequena e não possui necessidade operacional que justifique deploy independente, descoberta de serviços, observabilidade distribuída ou consistência entre múltiplos bancos. O custo de infraestrutura e coordenação seria maior que o benefício.

### Modularização Maven multi-module

**Não adotada neste momento.** A separação por pacotes e testes arquiteturais já atende ao objetivo de isolamento lógico sem aumentar a complexidade de build. Pode ser reavaliada se o projeto crescer a ponto de as fronteiras de pacote deixarem de ser suficientes.

## Consequências positivas

- regras de negócio ficam próximas do domínio responsável;
- diminui o risco de acoplamento acidental entre módulos;
- permite testar fronteiras arquiteturais;
- mantém implantação simples como uma única aplicação;
- facilita explicar a arquitetura na banca do TCC;
- prepara o sistema para eventual extração futura de um módulo sem exigir arquitetura distribuída agora.

## Consequências negativas

- exige disciplina: o compilador não impede todo acesso indevido entre pacotes por padrão;
- surgem Facades e DTOs que não seriam necessários em um monólito totalmente acoplado;
- operações que atravessam módulos exigem desenho explícito de integração;
- ausência de foreign keys entre módulos transfere parte da garantia de integridade para regras de aplicação e testes.

## Relação com outros ADRs

- **ADR-003 — Armazenamento de arquivos:** `arquivo` preserva a propriedade de seus dados e consulta outros domínios via contratos públicos.
- **ADR-004 — Delta como formato do texto rico:** define detalhe pertencente ao módulo `submissao`.
- **ADR-005 — Gamificação como dona do XP:** exemplifica comunicação assíncrona entre módulos por eventos.
- **ADR-006 — Turma como dona do vínculo professor-aluno:** exemplifica propriedade de regra e acesso por Facade.

## Critérios de conformidade

Uma mudança está de acordo com este ADR quando:

- não importa camada interna de outro módulo;
- não adiciona FK cruzando módulos;
- resolve dependências síncronas por Facade;
- publica contrato de evento em área pública quando houver consumidor externo ao módulo;
- mantém a propriedade da regra e da tabela no módulo responsável.

## Evidência no código

A decisão já aparece na estrutura atual do backend, nas Facades públicas, nos eventos de `submissao` e `jornada`, na reação de `gamificacao` e nas regras de dependência do módulo `turma`.

Como este é um ADR retroativo, futuras alterações devem tratá-lo como decisão aceita até que um novo ADR o substitua.