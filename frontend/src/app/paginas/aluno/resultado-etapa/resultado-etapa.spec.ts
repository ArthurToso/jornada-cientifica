import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { Router, provideRouter } from '@angular/router';

import { ResultadoEtapa } from './resultado-etapa';
import { DetalheFase, EstadoEtapa, EtapaNaFase, FaseNaTrilha, Trilha } from '../../../nucleo/modelos';

function etapa(id: string, ordem: number, nome: string, estado: EstadoEtapa): EtapaNaFase {
  return {
    id,
    ordem,
    nome,
    enunciado: 'Enunciado da etapa.',
    dicas: null,
    tipoProducao: 'TEXTO_RICO',
    tamanhoMinimo: 100,
    tamanhoMaximo: 6000,
    xpConclusao: 60,
    estado,
    desbloqueada: true,
  };
}

function fase(etapas: EtapaNaFase[], etapaAtualId: string | null): DetalheFase {
  return {
    id: 'fase-2',
    ordem: 2,
    nome: 'Especialista em Introdução e Fundamentação Teórica',
    descricao: 'Descrição.',
    tempoEstimadoMinutos: 180,
    xpConclusao: 120,
    desbloqueada: true,
    orientacaoTexto: null,
    anexos: [],
    etapas,
    totalEtapas: etapas.length,
    etapasAprovadas: 1,
    etapaAtualId,
  };
}

describe('ResultadoEtapa', () => {
  let tela: ResultadoEtapa;

  const artigos = etapa('e1', 1, 'Artigos de Referência', 'APROVADA');
  const introducao = etapa('e2', 2, 'Introdução', 'NAO_INICIADA');
  const fundamentacao = etapa('e3', 3, 'Fundamentação Teórica', 'NAO_INICIADA');

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ResultadoEtapa],
      providers: [provideHttpClient(), provideRouter([])],
    }).compileComponents();

    tela = TestBed.createComponent(ResultadoEtapa).componentInstance;
  });

  it('oferece a proxima producao depois de aprovar uma etapa intermediaria', () => {
    tela.fase.set(fase([artigos, introducao, fundamentacao], 'e2'));
    tela.etapa.set(artigos);

    expect(tela.proximaEtapa()?.id).toBe('e2');
    expect(tela.rotuloDaProximaEtapa()).toBe('Continuar para: Introdução');
  });

  it('nao oferece proxima producao quando todas as etapas foram aprovadas', () => {
    tela.fase.set(fase([artigos, introducao, fundamentacao], null));
    tela.etapa.set(fundamentacao);

    expect(tela.proximaEtapa()).toBeNull();
  });

  // Revisao pendente: o aluno tem de ficar onde esta, corrigindo.
  it('nao oferece proxima producao quando a etapa atual e esta mesma', () => {
    tela.fase.set(fase([artigos, introducao, fundamentacao], 'e1'));
    tela.etapa.set(artigos);

    expect(tela.proximaEtapa()).toBeNull();
  });

  it('avisa que o aluno esta voltando quando a etapa atual e anterior a esta', () => {
    const artigosEmRevisao = etapa('e1', 1, 'Artigos de Referência', 'REVISAO_NECESSARIA');
    tela.fase.set(fase([artigosEmRevisao, introducao, fundamentacao], 'e1'));
    tela.etapa.set(etapa('e2', 2, 'Introdução', 'APROVADA'));

    expect(tela.proximaEtapa()?.id).toBe('e1');
    expect(tela.rotuloDaProximaEtapa()).toBe('Voltar para: Artigos de Referência');
  });

  it('numa fase de uma etapa so, nao oferece continuacao', () => {
    const titulo = etapa('t1', 1, 'Título do Artigo', 'APROVADA');
    tela.fase.set(fase([titulo], null));
    tela.etapa.set(titulo);

    expect(tela.proximaEtapa()).toBeNull();
    expect(tela.etapaSeguinteLiberada()).toBeNull();
  });

  describe('ao concluir a fase', () => {
    function trilha(faseSeguinteDesbloqueada: boolean): Trilha {
      return {
        jornadaId: 'j1',
        faseAtualId: null,
        fases: [
          faseNaTrilha(2, 'Especialista em Introdução e Fundamentação Teórica', true),
          faseNaTrilha(3, 'Arquiteto de Metodologia', faseSeguinteDesbloqueada),
        ],
      };
    }

    function faseNaTrilha(ordem: number, nome: string, desbloqueada: boolean): FaseNaTrilha {
      return {
        id: `fase-${ordem}`,
        ordem,
        nome,
        descricao: 'Descrição.',
        tempoEstimadoMinutos: 60,
        xpConclusao: 100,
        desbloqueada,
        estado: 'EM_ANDAMENTO',
        totalEtapas: 1,
        etapasAprovadas: 0,
        etapas: [],
      };
    }

    const fundamentacaoAprovada = etapa('e3', 3, 'Fundamentação Teórica', 'APROVADA');

    it('marca a fase como concluida quando o backend nao aponta mais etapa atual', () => {
      tela.fase.set(fase([artigos, introducao, fundamentacaoAprovada], null));
      tela.etapa.set(fundamentacaoAprovada);

      expect(tela.faseConcluida()).toBeTrue();
      expect(tela.imagemDaMedalha()).toBe('medalha-fase2.svg');
    });

    // Aprovar uma etapa do meio nao da emblema: a medalha nao pode aparecer.
    it('nao marca a fase como concluida numa aprovacao intermediaria', () => {
      tela.fase.set(fase([artigos, introducao, fundamentacao], 'e2'));
      tela.etapa.set(artigos);

      expect(tela.faseConcluida()).toBeFalse();
    });

    it('anuncia a fase seguinte quando o backend ja a liberou', () => {
      tela.fase.set(fase([artigos, introducao, fundamentacaoAprovada], null));
      tela.trilha.set(trilha(true));

      expect(tela.faseSeguinteLiberada()?.ordem).toBe(3);
    });

    it('nao anuncia a fase seguinte enquanto ela segue bloqueada', () => {
      tela.fase.set(fase([artigos, introducao, fundamentacaoAprovada], null));
      tela.trilha.set(trilha(false));

      expect(tela.faseSeguinteLiberada()).toBeNull();
    });
  });

  describe('com a entrega ainda em analise', () => {
    const artigosEmAnalise = etapa('e1', 1, 'Artigos de Referência', 'EM_ANALISE');

    // JC0089: com esta em analise, a seguinte normalmente esta fechada. So fica
    // liberada para quem ja a tinha comecado pela regra antiga; nesse caso, a porta.
    it('oferece a producao seguinte que o backend ja liberou', () => {
      tela.fase.set(fase([artigosEmAnalise, introducao, fundamentacao], 'e1'));
      tela.etapa.set(artigosEmAnalise);

      expect(tela.etapaSeguinteLiberada()?.id).toBe('e2');
      expect(tela.proximaEtapa()).toBeNull();
    });

    it('nao oferece a seguinte quando o backend ainda a mantem bloqueada', () => {
      const introducaoBloqueada = { ...introducao, desbloqueada: false };
      tela.fase.set(fase([artigosEmAnalise, introducaoBloqueada, fundamentacao], 'e1'));
      tela.etapa.set(artigosEmAnalise);

      expect(tela.etapaSeguinteLiberada()).toBeNull();
    });

    it('avisa que a seguinte abre depois da aprovacao quando ela esta bloqueada', () => {
      const introducaoBloqueada = { ...introducao, desbloqueada: false };
      tela.fase.set(fase([artigosEmAnalise, introducaoBloqueada, fundamentacao], 'e1'));
      tela.etapa.set(artigosEmAnalise);

      expect(tela.etapaSeguinteAguardandoAprovacao()?.nome).toBe('Introdução');
    });

    it('nao avisa nada quando a seguinte ja esta liberada', () => {
      tela.fase.set(fase([artigosEmAnalise, introducao, fundamentacao], 'e1'));
      tela.etapa.set(artigosEmAnalise);

      expect(tela.etapaSeguinteAguardandoAprovacao()).toBeNull();
    });

    it('nao oferece a seguinte quando ela tambem ja foi entregue', () => {
      const introducaoEntregue = etapa('e2', 2, 'Introdução', 'EM_ANALISE');
      tela.fase.set(fase([artigosEmAnalise, introducaoEntregue, fundamentacao], 'e1'));
      tela.etapa.set(artigosEmAnalise);

      expect(tela.etapaSeguinteLiberada()).toBeNull();
    });

    it('nao oferece nada depois da ultima producao da fase', () => {
      const fundamentacaoEmAnalise = etapa('e3', 3, 'Fundamentação Teórica', 'EM_ANALISE');
      tela.fase.set(fase([artigos, introducao, fundamentacaoEmAnalise], 'e2'));
      tela.etapa.set(fundamentacaoEmAnalise);

      expect(tela.etapaSeguinteLiberada()).toBeNull();
      expect(tela.etapaSeguinteAguardandoAprovacao()).toBeNull();
    });
  });
});

// JC0127: a aprovacao que fecha a ultima fase da trilha encerra a jornada.
describe('ResultadoEtapa, conclusao da jornada', () => {
  function faseNaTrilha(ordem: number, desbloqueada: boolean): FaseNaTrilha {
    return {
      id: `fase-${ordem}`,
      ordem,
      nome: `Fase ${ordem}`,
      descricao: 'Descrição.',
      tempoEstimadoMinutos: 60,
      xpConclusao: 100,
      desbloqueada,
      estado: 'EM_ANDAMENTO',
      totalEtapas: 1,
      etapasAprovadas: 0,
      etapas: [],
    };
  }

  function trilhaAte(ultimaOrdem: number, ultimaDesbloqueada: boolean): Trilha {
    const fases: FaseNaTrilha[] = [];
    for (let ordem = 1; ordem <= ultimaOrdem; ordem++) {
      fases.push(faseNaTrilha(ordem, ordem < ultimaOrdem || ultimaDesbloqueada));
    }
    return { jornadaId: 'j1', faseAtualId: null, fases };
  }

  function faseConcluidaDeOrdem(ordem: number, etapas: EtapaNaFase[]): DetalheFase {
    return { ...fase(etapas, null), id: `fase-${ordem}`, ordem, nome: `Fase ${ordem}` };
  }

  const edicaoFinal = etapa('ef', 3, 'Edição final do artigo', 'APROVADA');
  let navegar: jasmine.Spy;

  async function desenhar(faseDaTela: DetalheFase, trilha: Trilha) {
    await TestBed.configureTestingModule({
      imports: [ResultadoEtapa],
      providers: [provideHttpClient(), provideRouter([])],
    }).compileComponents();
    navegar = spyOn(TestBed.inject(Router), 'navigate').and.resolveTo(true);
    const fixture = TestBed.createComponent(ResultadoEtapa);
    // Sem parametros na rota, o ngOnInit desiste e manda ao dashboard; os sinais
    // sao preenchidos aqui, no lugar do carregamento.
    fixture.detectChanges();
    navegar.calls.reset();
    fixture.componentInstance.fase.set(faseDaTela);
    fixture.componentInstance.etapa.set(edicaoFinal);
    fixture.componentInstance.trilha.set(trilha);
    fixture.componentInstance.carregando.set(false);
    fixture.detectChanges();
    return fixture;
  }

  function botaoDeExportar(elemento: HTMLElement): HTMLButtonElement | undefined {
    return [...elemento.querySelectorAll('button')].find((botao) => botao.textContent?.includes('Ver o artigo e exportar'));
  }

  it('na ultima fase concluida anuncia o fim e leva ao preview para exportar', async () => {
    const fixture = await desenhar(faseConcluidaDeOrdem(5, [edicaoFinal]), trilhaAte(5, true));

    expect(fixture.componentInstance.jornadaConcluida()).toBeTrue();
    expect(fixture.nativeElement.textContent).toContain('Jornada concluída!');
    botaoDeExportar(fixture.nativeElement)!.click();

    expect(navegar).toHaveBeenCalledWith(['/aluno/artigo/preview'], { queryParams: { fase: 5, voltar: 'fase-5' } });
  });

  it('ao concluir uma fase intermediaria mantem a tela de fase concluida', async () => {
    const fixture = await desenhar(faseConcluidaDeOrdem(4, [edicaoFinal]), trilhaAte(5, true));

    expect(fixture.componentInstance.jornadaConcluida()).toBeFalse();
    expect(fixture.nativeElement.textContent).toContain('Fase concluída!');
    expect(fixture.nativeElement.textContent).not.toContain('Jornada concluída!');
    expect(botaoDeExportar(fixture.nativeElement)).toBeUndefined();
  });

  // A jornada so acaba quando nao existe fase depois desta, aberta ou nao.
  it('nao encerra a jornada se ainda existe fase seguinte bloqueada', async () => {
    const fixture = await desenhar(faseConcluidaDeOrdem(4, [edicaoFinal]), trilhaAte(5, false));

    expect(fixture.componentInstance.jornadaConcluida()).toBeFalse();
  });

  it('nao encerra a jornada numa aprovacao intermediaria da ultima fase', async () => {
    const resumo = etapa('r', 1, 'Resumo', 'APROVADA');
    const faseEmCurso = { ...faseConcluidaDeOrdem(5, [resumo, edicaoFinal]), etapaAtualId: 'ef' };
    const fixture = await desenhar(faseEmCurso, trilhaAte(5, true));

    expect(fixture.componentInstance.jornadaConcluida()).toBeFalse();
  });

  // RF89: a frase da jornada aparece inteira so no fim (opcao E do canvas).
  it('na conclusao da jornada mostra a frase inteira', async () => {
    const fixture = await desenhar(faseConcluidaDeOrdem(5, [edicaoFinal]), trilhaAte(5, true));
    fixture.componentInstance.fraseCompleta.set('Grandes ideias merecem ser escritas.');
    fixture.detectChanges();

    const frase = fixture.nativeElement.querySelector('.jc-frase-final');
    expect(frase?.textContent).toContain('A mensagem do seu professor');
    expect(frase?.textContent).toContain('Grandes ideias merecem ser escritas.');
  });

  it('ao concluir uma fase intermediaria nao mostra a frase', async () => {
    const fixture = await desenhar(faseConcluidaDeOrdem(4, [edicaoFinal]), trilhaAte(5, true));
    fixture.componentInstance.fraseCompleta.set('Grandes ideias merecem ser');
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.jc-frase-final')).toBeNull();
  });

  it('sem nenhum trecho cadastrado a conclusao fica como antes', async () => {
    const fixture = await desenhar(faseConcluidaDeOrdem(5, [edicaoFinal]), trilhaAte(5, true));

    expect(fixture.nativeElement.querySelector('.jc-frase-final')).toBeNull();
    expect(fixture.nativeElement.textContent).toContain('Jornada concluída!');
  });
});
