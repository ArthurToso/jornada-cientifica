-- Um arquivo passa a dizer para que ele foi enviado.
--
-- Ate aqui todo arq_arquivo era anexo de orientacao: material do professor, que todo
-- aluno pode baixar e que o professor pode excluir. Com a Fase 2 aparece um segundo
-- tipo, de regras opostas: o PDF que o aluno entrega e privado (so ele e os
-- professores baixam) e NUNCA pode ser excluido, porque faz parte de uma submissao, e
-- submissao e historico permanente (regra 2).
--
-- Por que a origem fica gravada aqui, e nao deduzida de quem referencia o arquivo:
-- perguntar "este arquivo esta em alguma submissao?" obrigaria o modulo `arquivo` a
-- consultar o modulo `submissao`, que por sua vez ja consulta `arquivo` — o Spring
-- recusaria o ciclo de beans no start (allow-circular-references e false por padrao
-- desde o Boot 2.6). Quem faz o upload sabe a origem no momento em que faz; guardar
-- essa informacao resolve as duas regras sem nenhuma dependencia entre modulos.

ALTER TABLE arq_arquivo ADD COLUMN origem VARCHAR(30);

-- Tudo que existe hoje e anexo de orientacao.
UPDATE arq_arquivo SET origem = 'ANEXO_ORIENTACAO';

ALTER TABLE arq_arquivo ALTER COLUMN origem SET NOT NULL;

ALTER TABLE arq_arquivo ADD CONSTRAINT ck_arq_arquivo_origem
    CHECK (origem IN ('ANEXO_ORIENTACAO', 'PRODUCAO_ALUNO'));
