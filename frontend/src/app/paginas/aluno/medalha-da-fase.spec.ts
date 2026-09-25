import { Conquistas, EmblemaConquista } from '../../nucleo/modelos';
import { descricaoDaMedalha, emblemaDaFase, imagemDaMedalha } from './medalha-da-fase';

function emblema(faseOrdem: number, nome: string): EmblemaConquista {
  return {
    codigo: `EMBLEMA_${faseOrdem}`,
    nome,
    descricao: 'Descrição.',
    icone: '🏅',
    faseOrdem,
    obtido: false,
    conquistadoEm: null,
  };
}

function conquistas(emblemas: EmblemaConquista[]): Conquistas {
  return {
    jornadaId: 'j1',
    xpTotal: 0,
    nivel: {} as Conquistas['nivel'],
    niveis: [],
    emblemas,
    emblemasObtidos: 0,
    totalDeEmblemas: emblemas.length,
    notificacoesNaoLidas: [],
  };
}

describe('imagemDaMedalha', () => {
  it('usa a medalha da propria fase, e nao a da Fase 1', () => {
    expect(imagemDaMedalha(2)).toBe('medalha-fase2.png');
  });
});

describe('emblemaDaFase', () => {
  const todas = conquistas([emblema(1, 'Aprendiz de Título'), emblema(2, 'Especialista em Introdução')]);

  it('acha o emblema pela ordem da fase', () => {
    expect(emblemaDaFase(todas, 2)?.nome).toBe('Especialista em Introdução');
  });

  it('nao quebra enquanto as conquistas nao carregaram', () => {
    expect(emblemaDaFase(null, 2)).toBeNull();
  });

  it('devolve null quando nenhuma fase casa', () => {
    expect(emblemaDaFase(todas, 9)).toBeNull();
  });
});

describe('descricaoDaMedalha', () => {
  it('usa o nome do emblema quando ele ja chegou', () => {
    expect(descricaoDaMedalha(emblema(2, 'Especialista em Introdução'), 2)).toBe(
      'Emblema Especialista em Introdução',
    );
  });

  it('cai no numero da fase sem o emblema', () => {
    expect(descricaoDaMedalha(null, 2)).toBe('Emblema da Fase 2');
  });
});
