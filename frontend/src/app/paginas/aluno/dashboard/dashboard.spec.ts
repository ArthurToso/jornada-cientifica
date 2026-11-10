import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { Router, provideRouter } from '@angular/router';

import { Dashboard } from './dashboard';
import { EstadoFase, FaseNaTrilha, Trilha } from '../../../nucleo/modelos';

function fase(ordem: number, estado: EstadoFase, desbloqueada: boolean): FaseNaTrilha {
  return {
    id: `fase-${ordem}`,
    ordem,
    nome: `Fase ${ordem}`,
    descricao: 'Descrição.',
    tempoEstimadoMinutos: 60,
    xpConclusao: 100,
    desbloqueada,
    estado,
    totalEtapas: 1,
    etapasAprovadas: 0,
    etapas: [],
  };
}

function trilha(faseAtualId: string | null, fases: FaseNaTrilha[]): Trilha {
  return { jornadaId: 'j1', faseAtualId, fases };
}

describe('Dashboard', () => {
  let tela: Dashboard;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Dashboard],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();

    tela = TestBed.createComponent(Dashboard).componentInstance;
    router = TestBed.inject(Router);
  });

  it('oferece continuar na fase atual', () => {
    const atual = fase(1, 'EM_ANDAMENTO', true);
    tela.trilha.set(trilha(atual.id, [atual]));

    expect(tela.ehFaseAtual(atual)).toBeTrue();
    expect(tela.rotuloDaAcao(atual)).toBe('Continuar');
    expect(tela.varianteDaAcao(atual)).toBe('primario');
  });

  it('oferece continuar tambem na jornada recem-iniciada', () => {
    const primeira = fase(1, 'NAO_INICIADA', true);
    tela.trilha.set(trilha(primeira.id, [primeira]));

    expect(tela.rotuloDaAcao(primeira)).toBe('Continuar');
  });

  it('oferece revisitar a fase concluida', () => {
    const concluida = fase(1, 'CONCLUIDA', true);
    const atual = fase(2, 'EM_ANDAMENTO', true);
    tela.trilha.set(trilha(atual.id, [concluida, atual]));

    expect(tela.rotuloDaAcao(concluida)).toBe('Revisitar');
    expect(tela.varianteDaAcao(concluida)).toBe('secundario');
  });

  // A fase reaberta volta a EM_ANDAMENTO, mas quem diz onde o aluno parou e o backend.
  it('nao chama de atual a fase em andamento que o backend nao elegeu', () => {
    const reaberta = fase(1, 'EM_ANDAMENTO', true);
    const atual = fase(3, 'EM_ANDAMENTO', true);
    tela.trilha.set(trilha(atual.id, [reaberta, atual]));

    expect(tela.ehFaseAtual(reaberta)).toBeFalse();
    expect(tela.rotuloDaAcao(reaberta)).toBe('Abrir fase');
    expect(tela.varianteDaAcao(reaberta)).toBe('secundario');
  });

  it('nao aponta fase atual quando o backend nao manda nenhuma', () => {
    const concluida = fase(1, 'CONCLUIDA', true);
    tela.trilha.set(trilha(null, [concluida]));

    expect(tela.ehFaseAtual(concluida)).toBeFalse();
    expect(tela.rotuloDaAcao(concluida)).toBe('Revisitar');
  });

  it('continuar abre a mesma tela da fase', () => {
    const navegar = spyOn(router, 'navigate');

    tela.abrirFase(fase(2, 'EM_ANDAMENTO', true));

    expect(navegar).toHaveBeenCalledWith(['/aluno/fases', 'fase-2']);
  });

  it('revisitar abre a mesma tela da fase', () => {
    const navegar = spyOn(router, 'navigate');

    tela.abrirFase(fase(1, 'CONCLUIDA', true));

    expect(navegar).toHaveBeenCalledWith(['/aluno/fases', 'fase-1']);
  });

  it('nao abre fase bloqueada', () => {
    const navegar = spyOn(router, 'navigate');

    tela.abrirFase(fase(3, 'NAO_INICIADA', false));

    expect(navegar).not.toHaveBeenCalled();
  });

  describe('na tela desenhada', () => {
    /**
     * Desenha a trilha sem passar pelo HTTP: o primeiro detectChanges dispara o ngOnInit
     * (que pede a trilha e as conquistas, e o HttpClient de teste engole as duas
     * chamadas), e so depois os signals sao preenchidos na mao.
     */
    function desenhar(trilhaPronta: Trilha): HTMLElement {
      const fixture = TestBed.createComponent(Dashboard);
      fixture.detectChanges();
      fixture.componentInstance.carregando.set(false);
      fixture.componentInstance.trilha.set(trilhaPronta);
      fixture.detectChanges();
      return fixture.nativeElement;
    }

    it('marca a fase atual e oferece a acao num botao de verdade', () => {
      const tela: HTMLElement = desenhar(
        trilha('fase-2', [fase(1, 'CONCLUIDA', true), fase(2, 'EM_ANDAMENTO', true), fase(3, 'NAO_INICIADA', false)]),
      );

      const itens: HTMLElement[] = Array.from(tela.querySelectorAll('.jc-fase'));
      const marcados = itens.filter((item) => item.getAttribute('aria-current') === 'step');

      expect(marcados.length).toBe(1);
      expect(marcados[0].classList).toContain('jc-fase--atual');

      // A acao precisa ser alcancavel pelo teclado: um <button> de verdade, nao o clique
      // no cartao inteiro.
      const botao: HTMLButtonElement | null = marcados[0].querySelector('button');
      expect(botao).not.toBeNull();
      expect(botao?.textContent).toContain('Continuar');
      expect(botao?.textContent).toContain('Fase 2');
    });

    it('nao desenha acao na fase bloqueada, e a ultima diz quando abre', () => {
      const tela: HTMLElement = desenhar(
        trilha('fase-1', [
          fase(1, 'EM_ANDAMENTO', true),
          fase(2, 'NAO_INICIADA', false),
          fase(3, 'NAO_INICIADA', false),
        ]),
      );

      const cards = tela.querySelectorAll('.jc-fase');
      const bloqueada = cards[1] as HTMLElement;
      const ultima = cards[2] as HTMLElement;

      expect(bloqueada.querySelector('button')).toBeNull();
      expect(bloqueada.textContent).toContain('Fase 2 · Bloqueada');
      expect(ultima.querySelector('button')).toBeNull();
      expect(ultima.textContent).toContain('Liberada após a Fase 2');
    });
  });

  // RF89: a faixa "Frase da jornada" entre o mapa e os cards.
  it('mostra a faixa da frase quando a gamificacao responde', () => {
    const fixture = TestBed.createComponent(Dashboard);
    fixture.detectChanges();
    const atual = fase(2, 'EM_ANDAMENTO', true);
    fixture.componentInstance.trilha.set(trilha(atual.id, [fase(1, 'CONCLUIDA', true), atual]));
    fixture.componentInstance.carregando.set(false);
    fixture.componentInstance.frase.set([
      { faseId: 'fase-1', faseOrdem: 1, conquistada: true, texto: 'Grandes' },
      { faseId: 'fase-2', faseOrdem: 2, conquistada: false, texto: null },
    ]);
    fixture.detectChanges();

    const faixa = (fixture.nativeElement as HTMLElement).querySelector('jc-frase-da-jornada');
    expect(faixa?.textContent).toContain('Grandes');
    expect(faixa?.textContent).toContain('1 de 2 palavras');
  });

  it('sem resposta da frase, a trilha aparece sem a faixa', () => {
    const fixture = TestBed.createComponent(Dashboard);
    fixture.detectChanges();
    const atual = fase(1, 'EM_ANDAMENTO', true);
    fixture.componentInstance.trilha.set(trilha(atual.id, [atual]));
    fixture.componentInstance.carregando.set(false);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).querySelector('jc-frase-da-jornada')).toBeNull();
    expect((fixture.nativeElement as HTMLElement).querySelector('.jc-trilha')).not.toBeNull();
  });
});
