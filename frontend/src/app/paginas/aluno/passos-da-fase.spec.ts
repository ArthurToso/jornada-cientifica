import { passosDaFase1 } from './passos-da-fase';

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
