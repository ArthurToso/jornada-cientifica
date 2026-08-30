import { DestinoDaFase, destinoDaFase1, passosDaFase1 } from './passos-da-fase';
import { EstadoEtapa } from '../../nucleo/modelos';

describe('passosDaFase1', () => {
  it('marca o primeiro passo como atual quando o aluno ainda nao comecou', () => {
    const passos = passosDaFase1('NAO_INICIADA');

    expect(passos[0].estado).toBe('ATUAL');
    expect(passos[1].estado).toBe('PENDENTE');
    expect(passos[2].estado).toBe('PENDENTE');
  });

  it('coloca o aluno no passo de feedback enquanto a entrega esta em analise', () => {
    const passos = passosDaFase1('EM_ANALISE');

    expect(passos[1].estado).toBe('CONCLUIDO');
    expect(passos[2].estado).toBe('ATUAL');
  });

  it('conclui os tres passos quando a etapa foi aprovada', () => {
    const passos = passosDaFase1('APROVADA');

    expect(passos.every((passo) => passo.estado === 'CONCLUIDO')).toBeTrue();
  });

  it('volta o aluno para a escrita quando o professor pede revisao', () => {
    const passos = passosDaFase1('REVISAO_NECESSARIA');

    expect(passos[1].estado).toBe('ATUAL');
    expect(passos[2].estado).toBe('PENDENTE');
  });
});

describe('destinoDaFase1', () => {
  const telaDoPasso: DestinoDaFase[] = ['missao', 'escrita', 'resultado'];

  const estados: EstadoEtapa[] = [
    'NAO_INICIADA',
    'EM_ANDAMENTO',
    'EM_ANALISE',
    'APROVADA',
    'REVISAO_NECESSARIA',
  ];

  it('manda o aluno para a missao antes de qualquer coisa', () => {
    expect(destinoDaFase1('NAO_INICIADA')).toBe('missao');
  });

  it('manda para a escrita quando o professor pede revisao', () => {
    expect(destinoDaFase1('REVISAO_NECESSARIA')).toBe('escrita');
  });

  it('manda para o resultado depois da entrega', () => {
    expect(destinoDaFase1('EM_ANALISE')).toBe('resultado');
    expect(destinoDaFase1('APROVADA')).toBe('resultado');
  });

  // A regressao que este teste existe para impedir: o stepper marcar um passo e o
  // botao levar para outro.
  it('leva sempre para a tela do passo marcado como ATUAL no stepper', () => {
    for (const estado of estados) {
      const passos = passosDaFase1(estado);
      const indiceDoAtual = passos.findIndex((passo) => passo.estado === 'ATUAL');

      if (indiceDoAtual === -1) {
        // Etapa aprovada: nenhum passo pendente, o aluno fica no resultado.
        expect(destinoDaFase1(estado)).toBe('resultado');
      } else {
        expect(destinoDaFase1(estado)).toBe(telaDoPasso[indiceDoAtual]);
      }
    }
  });
});
