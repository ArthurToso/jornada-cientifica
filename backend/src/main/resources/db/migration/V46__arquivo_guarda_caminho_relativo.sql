-- O arquivo passa a guardar so o nome dentro da pasta configurada, e nao o caminho
-- absoluto (JC0051, ADR-003 secao 5).
--
-- Antes: D:\jornada-cientifica\backend\dados\arquivos\4e5cc6c3-...-f7667e1
-- Depois: 4e5cc6c3-...-f7667e1
--
-- Com o caminho absoluto, um backup restaurado em outra maquina, em outra pasta ou num
-- servidor Linux deixava todas as fichas apontando para um lugar inexistente. O
-- ArquivoService agora monta o caminho completo com jornada.arquivos.diretorio.
--
-- A expressao pega o que vem depois da ultima barra, de qualquer tipo: \ (Windows) ou
-- / (Linux). So mexe em quem ainda tem barra, entao rodar num banco ja convertido nao
-- muda nada. Um backup antigo (antes desta versao) restaurado passa por aqui tambem,
-- porque o Flyway roda a V46 ao subir com o banco na V45.
UPDATE arq_arquivo
SET caminho_armazenamento = substring(caminho_armazenamento FROM '([^\\/]+)$')
WHERE caminho_armazenamento ~ '[\\/]';
