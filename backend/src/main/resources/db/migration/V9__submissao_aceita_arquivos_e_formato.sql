-- A submissao passa a comportar producao que nao e texto: um conjunto de PDFs.
--
-- Duas mudancas em sub_submissao e uma tabela nova.
--
-- 1. Coluna `formato`: como o conteudo daquela submissao deve ser lido.
--
--    Poderia ser deduzido de jrn_etapa.tipo_producao, mas nao deve. A etapa e
--    configuravel em banco (RNF14): se o professor trocar o tipo_producao de uma
--    etapa, toda submissao antiga passaria a ser interpretada com a chave errada.
--    Submissao e imutavel — ela carrega o proprio formato, gravado no envio.
--
--    O backfill marca TEXTO_CURTO porque e o unico formato que existiu ate aqui.
--
-- 2. `conteudo` deixa de ser NOT NULL: numa submissao de arquivos a producao SAO os
--    arquivos, e nao ha texto nenhum. O invariante "ou tem conteudo, ou tem arquivos"
--    nao cabe num CHECK (cruzaria as duas tabelas) — ele mora no construtor de
--    Submissao e no SubmissaoService.

ALTER TABLE sub_submissao ADD COLUMN formato VARCHAR(20);

UPDATE sub_submissao SET formato = 'TEXTO_CURTO';

ALTER TABLE sub_submissao ALTER COLUMN formato SET NOT NULL;

ALTER TABLE sub_submissao ALTER COLUMN conteudo DROP NOT NULL;

ALTER TABLE sub_submissao ADD CONSTRAINT ck_sub_submissao_formato
    CHECK (formato IN ('TEXTO_CURTO', 'TEXTO_RICO', 'ARQUIVOS'));

-- Os arquivos de uma submissao. Mesma forma de jrn_orientacao_anexo (V8), pela mesma
-- razao: arquivo_id NAO tem foreign key porque arq_arquivo pertence ao modulo
-- `arquivo`, e nao existe FK entre tabelas de modulos diferentes (secao 5 do
-- CLAUDE.md). Guardamos o UUID e resolvemos o metadado pela ArquivoFacade.
--
-- Nao existe DELETE previsto para esta tabela: submissao e historico permanente
-- (regra 2). O que ela referencia tambem nao pode sumir — por isso
-- ArquivoService.remover passou a recusar arquivo citado aqui.

CREATE TABLE sub_submissao_arquivo (
    id           UUID PRIMARY KEY,
    submissao_id UUID NOT NULL REFERENCES sub_submissao (id),
    arquivo_id   UUID NOT NULL,
    ordem        INT NOT NULL,
    anexado_em   TIMESTAMPTZ NOT NULL,

    -- O mesmo arquivo nao entra duas vezes na mesma submissao.
    CONSTRAINT uk_sub_submissao_arquivo UNIQUE (submissao_id, arquivo_id)
);

CREATE INDEX idx_sub_submissao_arquivo_submissao ON sub_submissao_arquivo (submissao_id);

-- Consultado pela guarda de ArquivoService.remover, que pergunta "algum arquivo com
-- este id esta em alguma submissao?" — busca por arquivo_id, nao por submissao_id.
CREATE INDEX idx_sub_submissao_arquivo_arquivo ON sub_submissao_arquivo (arquivo_id);
