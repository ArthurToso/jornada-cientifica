package br.ufpr.jornadacientifica.gamificacao.dominio;

/**
 * De onde veio um credito de XP. Junto com o id da origem (o etapaId ou o faseId que
 * chegou no evento), forma a chave que impede creditar o mesmo XP duas vezes.
 */
public enum OrigemDoXp {
    ETAPA,
    FASE
}
