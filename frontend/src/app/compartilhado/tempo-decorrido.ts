const MINUTO = 60 * 1000;
const HORA = 60 * MINUTO;
const DIA = 24 * HORA;

/**
 * "agora", "há 5 minutos", "há 2 horas", "há 3 dias" — para o sino e a lista de
 * notificacoes. Passados 7 dias, a data curta (25/09/2026), no fuso de quem esta vendo.
 *
 * O backend guarda Instant em UTC (CLAUDE.md secao 6); a conversao para o fuso local
 * acontece so aqui, na apresentacao. `agora` e parametro para o teste nao depender do
 * relogio.
 */
export function tempoDecorrido(dataIso: string, agora: Date = new Date()): string {
  const quando = new Date(dataIso);
  const diferenca = agora.getTime() - quando.getTime();

  if (diferenca < MINUTO) {
    return 'agora';
  }
  if (diferenca < HORA) {
    return plural(Math.floor(diferenca / MINUTO), 'minuto', 'minutos');
  }
  if (diferenca < DIA) {
    return plural(Math.floor(diferenca / HORA), 'hora', 'horas');
  }
  if (diferenca < 7 * DIA) {
    return plural(Math.floor(diferenca / DIA), 'dia', 'dias');
  }
  return quando.toLocaleDateString('pt-BR');
}

function plural(quantidade: number, singular: string, varios: string): string {
  if (quantidade === 1) {
    return `há 1 ${singular}`;
  }
  return `há ${quantidade} ${varios}`;
}
