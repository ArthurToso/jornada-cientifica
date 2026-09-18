import {
  DestinoDaFase,
  destinoDaEtapa,
  etapaAtualDaFase,
  passosDaEtapa,
  rotuloDaProducao,
  telaDeProducao,
} from './passos-da-fase';
import { DetalheFase, EstadoEtapa, EtapaNaFase } from '../../nucleo/modelos';

function etapa(parcial: Partial<EtapaNaFase>): EtapaNaFase {
  return {
    id: 'etapa-1',
    ordem: 1,
    nome: 'Título do Artigo',
    enunciado: 'Enunciado da etapa.',
    dicas: null,
    tipoProducao: 'TEXTO_CURTO',
    tamanhoMinimo: 10,
    tamanhoMaximo: 200,
    xpConclusao: 20,
    estado: 'NAO_INICIADA',
    desbloqueada: true,
    ...parcial,
  };
}

function fase(etapas: EtapaNaFase[], etapaAtualId: string | null): DetalheFase {
  return {
    id: 'fase-1',
    ordem: 1,
    nome: 'Fase de teste',
    descricao: 'Descrição.',
    tempoEstimadoMinutos: 30,
    xpConclusao: 50,
    desbloqueada: true,
    orientacaoTexto: null,
    anexos: [],
    etapas,
    totalEtapas: etapas.length,
    etapasAprovadas: 0,
    etapaAtualId,
  };
}

describe('passosDaEtapa', () => {
  it('marca o primeiro passo como atual quando o aluno ainda nao comecou', () => {
    const passos = passosDaEtapa('Escrever Título', 'NAO_INICIADA');

    expect(passos[0].estado).toBe('ATUAL');
    expect(passos[1].estado).toBe('PENDENTE');
    expect(passos[2].estado).toBe('PENDENTE');
  });

  it('coloca o aluno no passo de feedback enquanto a entrega esta em analise', () => {
    const passos = passosDaEtapa('Escrever Título', 'EM_ANALISE');

    expect(passos[1].estado).toBe('CONCLUIDO');
    expect(passos[2].estado).toBe('ATUAL');
  });

  it('conclui os tres passos quando a etapa foi aprovada', () => {
    const passos = passosDaEtapa('Escrever Título', 'APROVADA');

    expect(passos.every((passo) => passo.estado === 'CONCLUIDO')).toBeTrue();
  });

  it('volta o aluno para a escrita quando o professor pede revisao', () => {
    const passos = passosDaEtapa('Escrever Título', 'REVISAO_NECESSARIA');

    expect(passos[1].estado).toBe('ATUAL');
    expect(passos[2].estado).toBe('PENDENTE');
  });

  it('usa o rotulo recebido no passo do meio', () => {
    const passos = passosDaEtapa('Enviar Artigos de Referência', 'EM_ANDAMENTO');

    expect(passos[1].rotulo).toBe('Enviar Artigos de Referência');
  });
});

describe('rotuloDaProducao', () => {
  it('diz enviar quando a producao e de arquivos', () => {
    const rotulo = rotuloDaProducao(
      etapa({ nome: 'Artigos de Referência', tipoProducao: 'ARQUIVOS' }),
    );

    expect(rotulo).toBe('Enviar Artigos de Referência');
  });

  it('diz escrever quando a producao e texto curto', () => {
    expect(rotuloDaProducao(etapa({ nome: 'Título do Artigo' }))).toBe('Escrever Título do Artigo');
  });

  it('diz escrever quando a producao e texto rico', () => {
    const rotulo = rotuloDaProducao(etapa({ nome: 'Introdução', tipoProducao: 'TEXTO_RICO' }));

    expect(rotulo).toBe('Escrever Introdução');
  });

  it('nao quebra quando a etapa ainda nao carregou', () => {
    expect(rotuloDaProducao(null)).toBe('Produzir');
  });
});

describe('telaDeProducao', () => {
  it('manda a etapa de PDFs para a tela de arquivos', () => {
    expect(telaDeProducao(etapa({ tipoProducao: 'ARQUIVOS' }))).toBe('arquivos');
  });

  it('manda as etapas de texto para a tela de escrita', () => {
    expect(telaDeProducao(etapa({ tipoProducao: 'TEXTO_CURTO' }))).toBe('escrita');
    expect(telaDeProducao(etapa({ tipoProducao: 'TEXTO_RICO' }))).toBe('escrita');
  });
});

describe('destinoDaEtapa', () => {
  const telaDoPasso: DestinoDaFase[] = ['missao', 'escrita', 'resultado'];

  const estados: EstadoEtapa[] = [
    'NAO_INICIADA',
    'EM_ANDAMENTO',
    'EM_ANALISE',
    'APROVADA',
    'REVISAO_NECESSARIA',
  ];

  it('manda o aluno para a missao antes de qualquer coisa', () => {
    expect(destinoDaEtapa('NAO_INICIADA')).toBe('missao');
  });

  it('manda para a escrita quando o professor pede revisao', () => {
    expect(destinoDaEtapa('REVISAO_NECESSARIA')).toBe('escrita');
  });

  it('manda para o resultado depois da entrega', () => {
    expect(destinoDaEtapa('EM_ANALISE')).toBe('resultado');
    expect(destinoDaEtapa('APROVADA')).toBe('resultado');
  });

  // A regressao que este teste existe para impedir: o stepper marcar um passo e o
  // botao levar para outro.
  it('leva sempre para a tela do passo marcado como ATUAL no stepper', () => {
    for (const estado of estados) {
      const passos = passosDaEtapa('Produzir', estado);
      const indiceDoAtual = passos.findIndex((passo) => passo.estado === 'ATUAL');

      if (indiceDoAtual === -1) {
        // Etapa aprovada: nenhum passo pendente, o aluno fica no resultado.
        expect(destinoDaEtapa(estado)).toBe('resultado');
      } else {
        expect(destinoDaEtapa(estado)).toBe(telaDoPasso[indiceDoAtual]);
      }
    }
  });
});

describe('etapaAtualDaFase', () => {
  const artigos = etapa({ id: 'e1', ordem: 1, nome: 'Artigos', tipoProducao: 'ARQUIVOS' });
  const introducao = etapa({ id: 'e2', ordem: 2, nome: 'Introdução', tipoProducao: 'TEXTO_RICO' });
  const fundamentacao = etapa({ id: 'e3', ordem: 3, nome: 'Fundamentação', tipoProducao: 'TEXTO_RICO' });

  it('segue o que o backend apontou, e nao a primeira etapa da fase', () => {
    const atual = etapaAtualDaFase(fase([artigos, introducao, fundamentacao], 'e2'));

    expect(atual?.id).toBe('e2');
  });

  it('numa fase de uma etapa so, aponta para ela mesma', () => {
    const atual = etapaAtualDaFase(fase([artigos], 'e1'));

    expect(atual?.id).toBe('e1');
  });

  it('cai na ultima etapa quando todas ja foram aprovadas', () => {
    const atual = etapaAtualDaFase(fase([artigos, introducao, fundamentacao], null));

    expect(atual?.id).toBe('e3');
  });

  it('nao tem etapa atual quando a fase nao tem etapa cadastrada', () => {
    expect(etapaAtualDaFase(fase([], null))).toBeNull();
  });

  it('nao quebra quando a fase ainda nao carregou', () => {
    expect(etapaAtualDaFase(null)).toBeNull();
  });
});
