import { PassoStepper } from '../../compartilhado/stepper/stepper';
import { EstadoEtapa, EtapaNaFase } from '../../nucleo/modelos';

/**
 * Os tres passos de uma etapa, derivados do estado que veio do backend. Toda fase
 * tem a mesma forma — jogar a missao, produzir, receber o parecer — e o que muda
 * de uma para outra e so o nome do passo do meio.
 *
 * Fica fora dos componentes porque as tres telas da fase (introducao, producao e
 * resultado) desenham o mesmo stepper — se cada uma calculasse do seu jeito, elas
 * discordariam entre si na hora da demonstracao.
 */
export function passosDaEtapa(rotuloDaProducao: string, estado: EstadoEtapa): PassoStepper[] {
  return [
    { rotulo: 'Jogar Missão', estado: estado === 'NAO_INICIADA' ? 'ATUAL' : 'CONCLUIDO' },
    { rotulo: rotuloDaProducao, estado: passoDeEscrita(estado) },
    { rotulo: 'Receber Feedback', estado: passoDeFeedback(estado) },
  ];
}

/** Fase 1: a producao e o titulo do artigo. */
export function passosDaFase1(estado: EstadoEtapa): PassoStepper[] {
  return passosDaEtapa('Escrever Título', estado);
}

/** Fase 2, etapa 1: a producao sao os PDFs de artigos relacionados. */
export function passosDosArtigosDeReferencia(estado: EstadoEtapa): PassoStepper[] {
  return passosDaEtapa('Enviar Artigos', estado);
}

function passoDeEscrita(estado: EstadoEtapa): PassoStepper['estado'] {
  if (estado === 'NAO_INICIADA') {
    return 'PENDENTE';
  }
  if (estado === 'EM_ANDAMENTO' || estado === 'REVISAO_NECESSARIA') {
    return 'ATUAL';
  }
  return 'CONCLUIDO';
}

function passoDeFeedback(estado: EstadoEtapa): PassoStepper['estado'] {
  if (estado === 'EM_ANALISE') {
    return 'ATUAL';
  }
  if (estado === 'APROVADA') {
    return 'CONCLUIDO';
  }
  return 'PENDENTE';
}

/** Tela correspondente a cada passo da fase. */
export type DestinoDaFase = 'missao' | 'escrita' | 'arquivos' | 'resultado';

/**
 * Em que tela o aluno produz, conforme o formato que a etapa pede. Uma funcao so,
 * porque a introducao e o dashboard precisam concordar sobre isso — mandar o aluno
 * de uma etapa de PDFs para a tela de escrita mostraria um campo de texto que o
 * servidor vai recusar.
 */
export function telaDeProducao(etapa: EtapaNaFase): 'escrita' | 'arquivos' {
  if (etapa.tipoProducao === 'ARQUIVOS') {
    return 'arquivos';
  }
  return 'escrita';
}

/**
 * Para onde o botao de acao da introducao leva o aluno.
 *
 * Mora ao lado de passosDaFase1 porque as duas funcoes precisam concordar: o
 * destino tem de ser a tela do passo que o stepper marca como ATUAL. Quando essa
 * decisao estava solta dentro do componente, o stepper apontava "Jogar Missao" e
 * o botao pulava direto para a escrita.
 */
export function destinoDaFase1(estado: EstadoEtapa): DestinoDaFase {
  if (estado === 'NAO_INICIADA') {
    return 'missao';
  }
  if (estado === 'EM_ANDAMENTO' || estado === 'REVISAO_NECESSARIA') {
    return 'escrita';
  }
  return 'resultado';
}
