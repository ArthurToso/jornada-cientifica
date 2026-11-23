import { PassoStepper } from '../../compartilhado/stepper/stepper';
import { DetalheFase, EstadoEtapa, EtapaNaFase } from '../../nucleo/modelos';

/**
 * Os passos de uma etapa, derivados do estado que veio do backend. Toda fase tem a
 * mesma forma — assistir a missao (o trecho do video da fase, ADR-017), produzir,
 * receber o parecer — e o que muda de uma
 * para outra e so o nome do passo de producao.
 *
 * Com a missao desligada (MISSAO_HABILITADA, JC0128) o passo "Assistir à missão" sai e a
 * producao vira o primeiro passo: e ela que fica ATUAL enquanto o aluno nao comecou.
 *
 * Fica fora dos componentes porque as telas da fase (introducao, producao e
 * resultado) desenham o mesmo stepper — se cada uma calculasse do seu jeito, elas
 * discordariam entre si na hora da demonstracao.
 */
export function passosDaEtapa(
  rotuloDaProducao: string,
  estado: EstadoEtapa,
  missaoHabilitada: boolean,
): PassoStepper[] {
  const producao: PassoStepper = { rotulo: rotuloDaProducao, estado: passoDeEscrita(estado) };
  const feedback: PassoStepper = { rotulo: 'Receber Feedback', estado: passoDeFeedback(estado) };

  if (!missaoHabilitada) {
    if (estado === 'NAO_INICIADA') {
      producao.estado = 'ATUAL';
    }
    return [producao, feedback];
  }

  const missao: PassoStepper = { rotulo: 'Assistir à missão', estado: 'CONCLUIDO' };
  if (estado === 'NAO_INICIADA') {
    missao.estado = 'ATUAL';
  }
  return [missao, producao, feedback];
}

/**
 * O nome do passo do meio, montado a partir da etapa — nunca fixado na tela.
 * Antes existia um rotulo por fase ("Escrever Título", "Enviar Artigos"); com varias
 * producoes por fase (RF25) isso viraria uma funcao nova a cada etapa cadastrada, e
 * qualquer etapa nova nasceria com o rotulo da errada.
 */
export function rotuloDaProducao(etapa: EtapaNaFase | null): string {
  if (etapa === null) {
    return 'Produzir';
  }
  if (etapa.tipoProducao === 'ARQUIVOS') {
    return `Enviar ${etapa.nome}`;
  }
  return `Escrever ${etapa.nome}`;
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

/** Tela em que o aluno produz. E tambem o ultimo segmento da rota da etapa. */
export type TelaDeProducao = 'escrita' | 'arquivos' | 'edicao-final';

/** Tela correspondente a cada passo da fase. */
export type DestinoDaFase = 'missao' | 'escrita' | 'arquivos' | 'edicao-final' | 'resultado';

/**
 * Em que tela o aluno produz, conforme o formato que a etapa pede. Uma funcao so,
 * porque a introducao e o dashboard precisam concordar sobre isso — mandar o aluno
 * de uma etapa de PDFs para a tela de escrita mostraria um campo de texto que o
 * servidor vai recusar.
 */
export function telaDeProducao(etapa: EtapaNaFase): TelaDeProducao {
  if (etapa.tipoProducao === 'ARQUIVOS') {
    return 'arquivos';
  }
  // O artigo inteiro, uma secao por editor (JC0066): a tela de escrita so tem um campo.
  if (etapa.tipoProducao === 'ARTIGO_FINAL') {
    return 'edicao-final';
  }
  return 'escrita';
}

/**
 * Para onde o botao de acao da introducao leva o aluno, dado o estado da etapa em que
 * ele esta.
 *
 * Mora ao lado de passosDaEtapa porque as duas funcoes precisam concordar: o destino
 * tem de ser a tela do passo que o stepper marca como ATUAL. Quando essa decisao
 * estava solta dentro do componente, o stepper apontava a missao e o botao
 * pulava direto para a escrita.
 *
 * Sem missao (JC0128), o aluno que nunca comecou vai direto para a producao.
 */
export function destinoDaEtapa(estado: EstadoEtapa, missaoHabilitada: boolean): DestinoDaFase {
  if (estado === 'NAO_INICIADA') {
    if (missaoHabilitada) {
      return 'missao';
    }
    return 'escrita';
  }
  if (estado === 'EM_ANDAMENTO' || estado === 'REVISAO_NECESSARIA') {
    return 'escrita';
  }
  return 'resultado';
}

/**
 * Todas as etapas da fase estao aprovadas agora. Quem responde e o backend: etapaAtualId
 * nulo numa fase com etapas significa exatamente isso (SequenciaDeEtapas.etapaAtual).
 *
 * E tambem o que define a revisita (RF49): o aluno esta revisitando enquanto a fase
 * estiver concluida. Se ele reenviar uma etapa, ela volta para analise, etapaAtualId
 * passa a apontar para ela e a fase deixa de estar concluida — o aluno sai da revisita
 * e volta ao fluxo normal. Nao ha estado "revisitando" guardado em lugar nenhum.
 */
export function faseEstaConcluida(fase: DetalheFase | null): boolean {
  if (fase === null || fase.etapas.length === 0) {
    return false;
  }
  return fase.etapaAtualId === null;
}

/**
 * Para onde o botao da missao leva. Numa fase concluida, leva ao resultado, e nao a
 * tela de producao: entrar direto na escrita de uma etapa aprovada deixaria o aluno
 * reenviar sem passar pelo aviso de que a etapa volta para analise (regra 3). O aviso
 * mora na tela de resultado, no botao "Editar".
 */
export function destinoDaMissao(fase: DetalheFase | null): TelaDeProducao | 'resultado' | null {
  const etapa = etapaAtualDaFase(fase);
  if (etapa === null) {
    return null;
  }
  if (faseEstaConcluida(fase)) {
    return 'resultado';
  }
  return telaDeProducao(etapa);
}

/**
 * A etapa em que o aluno esta agora dentro da fase (RF25).
 *
 * Quem decide e o backend, em etapaAtualId — a tela nao refaz a conta, senao a regra
 * de sequencia passaria a existir em dois lugares e eles divergiriam. Os desvios aqui
 * sao so para nao quebrar a tela:
 *
 *   etapaAtualId nulo  -> todas aprovadas: a ultima etapa e a que o aluno revisita
 *   id desconhecido    -> resposta velha em cache: cai na primeira etapa
 */
export function etapaAtualDaFase(fase: DetalheFase | null): EtapaNaFase | null {
  if (fase === null || fase.etapas.length === 0) {
    return null;
  }
  if (fase.etapaAtualId === null) {
    return fase.etapas[fase.etapas.length - 1];
  }
  const atual = fase.etapas.find((etapa) => etapa.id === fase.etapaAtualId);
  if (atual === undefined) {
    return fase.etapas[0];
  }
  return atual;
}
