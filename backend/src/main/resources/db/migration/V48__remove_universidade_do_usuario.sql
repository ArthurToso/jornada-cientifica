-- A coluna universidade (V35) ficou sem uso em 24/10/2026: so alunos da UFPR usam a
-- plataforma, e a afiliacao do artigo e uma constante (artigo/dominio/Afiliacao).
-- O valor que algum aluno tenha digitado se perde; nenhum codigo o lia mais.
ALTER TABLE idt_usuario DROP COLUMN universidade;
