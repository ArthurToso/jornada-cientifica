import {
  DestinoDaFase,
  destinoDaEtapa,
  destinoDaMissao,
  etapaAtualDaFase,
  faseEstaConcluida,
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
    const passos = passosDaEtapa('Escrever Título', 'NAO_INICIADA', true);

    expect(passos[0].estado).toBe('ATUAL');
    expect(passos[1].estado).toBe('PENDENTE');
    expect(passos[2].estado).toBe('PENDENTE');
  });

  it('coloca o aluno no passo de feedback enquanto a entrega esta em analise', () => {
    const passos = passosDaEtapa('Escrever Título', 'EM_ANALISE', true);

    expect(passos[1].estado).toBe('CONCLUIDO');
    expect(passos[2].estado).toBe('ATUAL');
  });

  it('conclui os tres passos quando a etapa foi aprovada', () => {
    const passos = passosDaEtapa('Escrever Título', 'APROVADA', true);

    expect(passos.every((passo) => passo.estado === 'CONCLUIDO')).toBeTrue();
  });

  it('volta o aluno para a escrita quando o professor pede revisao', () => {
    const passos = passosDaEtapa('Escrever Título', 'REVISAO_NECESSARIA', true);

    expect(passos[1].estado).toBe('ATUAL');
    expect(passos[2].estado).toBe('PENDENTE');
  });

  it('usa o rotulo recebido no passo do meio', () => {
    const passos = passosDaEtapa('Enviar Artigos de Referência', 'EM_ANDAMENTO', true);

    expect(passos[1].rotulo).toBe('Enviar Artigos de Referência');
  });

  it('com missao, o primeiro passo e assistir a missao', () => {
    const passos = passosDaEtapa('Escrever Título', 'NAO_INICIADA', true);

    expect(passos[0].rotulo).toBe('Assistir à missão');
    expect(passos[0].estado).toBe('ATUAL');
  });

  // JC0128: com a missao desligada, a fase tem dois passos e comeca pela producao.
  it('sem missao, tem dois passos e a producao e a atual antes de comecar', () => {
    const passos = passosDaEtapa('Escrever Título', 'NAO_INICIADA', false);

    expect(passos.length).toBe(2);
    expect(passos[0].rotulo).toBe('Escrever Título');
    expect(passos[0].estado).toBe('ATUAL');
    expect(passos[1].estado).toBe('PENDENTE');
  });

  it('sem missao, nenhum passo fala da missao', () => {
    const passos = passosDaEtapa('Escrever Título', 'EM_ANALISE', false);

    expect(passos.map((passo) => passo.rotulo)).toEqual(['Escrever Título', 'Receber Feedback']);
    expect(passos[1].estado).toBe('ATUAL');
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

  it('manda a edicao final do artigo para a tela de secoes', () => {
    expect(telaDeProducao(etapa({ tipoProducao: 'ARTIGO_FINAL' }))).toBe('edicao-final');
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
    expect(destinoDaEtapa('NAO_INICIADA', true)).toBe('missao');
  });

  it('manda para a escrita quando o professor pede revisao', () => {
    expect(destinoDaEtapa('REVISAO_NECESSARIA', true)).toBe('escrita');
  });

  it('manda para o resultado depois da entrega', () => {
    expect(destinoDaEtapa('EM_ANALISE', true)).toBe('resultado');
    expect(destinoDaEtapa('APROVADA', true)).toBe('resultado');
  });

  // A regressao que este teste existe para impedir: o stepper marcar um passo e o
  // botao levar para outro.
  it('leva sempre para a tela do passo marcado como ATUAL no stepper', () => {
    for (const estado of estados) {
      const passos = passosDaEtapa('Produzir', estado, true);
      const indiceDoAtual = passos.findIndex((passo) => passo.estado === 'ATUAL');

      if (indiceDoAtual === -1) {
        // Etapa aprovada: nenhum passo pendente, o aluno fica no resultado.
        expect(destinoDaEtapa(estado, true)).toBe('resultado');
      } else {
        expect(destinoDaEtapa(estado, true)).toBe(telaDoPasso[indiceDoAtual]);
      }
    }
  });

  // JC0128: sem missao, o aluno que nunca comecou vai direto produzir.
  it('sem missao, manda o aluno que nao comecou direto para a producao', () => {
    expect(destinoDaEtapa('NAO_INICIADA', false)).toBe('escrita');
  });

  it('sem missao, a mesma regra vale: o botao leva ao passo ATUAL do stepper', () => {
    const telaDoPassoSemMissao: DestinoDaFase[] = ['escrita', 'resultado'];
    for (const estado of estados) {
      const passos = passosDaEtapa('Produzir', estado, false);
      const indiceDoAtual = passos.findIndex((passo) => passo.estado === 'ATUAL');

      if (indiceDoAtual === -1) {
        expect(destinoDaEtapa(estado, false)).toBe('resultado');
      } else {
        expect(destinoDaEtapa(estado, false)).toBe(telaDoPassoSemMissao[indiceDoAtual]);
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

describe('faseEstaConcluida', () => {
  const titulo = etapa({ id: 'e1', ordem: 1, estado: 'APROVADA' });
  const resumo = etapa({ id: 'e2', ordem: 2, estado: 'EM_ANDAMENTO' });

  it('esta concluida quando o backend nao aponta etapa atual', () => {
    expect(faseEstaConcluida(fase([titulo], null))).toBeTrue();
  });

  it('nao esta concluida enquanto ha etapa atual', () => {
    expect(faseEstaConcluida(fase([titulo, resumo], 'e2'))).toBeFalse();
  });

  // Regra 3: reenviar uma etapa aprovada a devolve para analise. O backend volta a
  // apontar para ela, e a fase sai da revisita sem a tela guardar estado nenhum.
  it('deixa de estar concluida quando uma etapa aprovada e reaberta', () => {
    const reaberta = etapa({ id: 'e1', ordem: 1, estado: 'EM_ANALISE' });

    expect(faseEstaConcluida(fase([reaberta], 'e1'))).toBeFalse();
  });

  it('fase sem etapa cadastrada nao conta como concluida', () => {
    expect(faseEstaConcluida(fase([], null))).toBeFalse();
  });

  it('nao quebra quando a fase ainda nao carregou', () => {
    expect(faseEstaConcluida(null)).toBeFalse();
  });
});

describe('destinoDaMissao', () => {
  it('leva a producao quando a fase esta em andamento', () => {
    const titulo = etapa({ id: 'e1', estado: 'EM_ANDAMENTO' });

    expect(destinoDaMissao(fase([titulo], 'e1'))).toBe('escrita');
  });

  it('leva a tela de arquivos quando a producao atual e de PDFs', () => {
    const artigos = etapa({ id: 'e1', estado: 'NAO_INICIADA', tipoProducao: 'ARQUIVOS' });

    expect(destinoDaMissao(fase([artigos], 'e1'))).toBe('arquivos');
  });

  // Na revisita a missao nao pode levar direto a escrita: la o aluno reenviaria uma
  // etapa aprovada sem o aviso de que ela volta para analise.
  it('leva ao resultado quando a fase ja foi concluida', () => {
    const titulo = etapa({ id: 'e1', estado: 'APROVADA' });

    expect(destinoDaMissao(fase([titulo], null))).toBe('resultado');
  });

  it('nao tem destino quando a fase nao tem etapa', () => {
    expect(destinoDaMissao(fase([], null))).toBeNull();
  });
});
