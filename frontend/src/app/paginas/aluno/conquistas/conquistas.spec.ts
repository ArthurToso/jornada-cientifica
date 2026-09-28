import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { Conquistas as ConquistasDoAluno } from '../../../nucleo/modelos';
import { Conquistas } from './conquistas';

function dados(): ConquistasDoAluno {
  return {
    jornadaId: 'j1',
    xpTotal: 120,
    nivel: {
      numero: 2,
      nome: 'Aprendiz',
      xpMinimoDoNivelAtual: 70,
      xpMinimoDoProximoNivel: 200,
      nomeDoProximoNivel: 'Pesquisador',
      xpFaltandoParaOProximo: 80,
      percentualParaOProximo: 38,
    },
    niveis: [
      { numero: 1, nome: 'Iniciante', xpMinimo: 0 },
      { numero: 2, nome: 'Aprendiz', xpMinimo: 70 },
      { numero: 3, nome: 'Pesquisador', xpMinimo: 200 },
    ],
    emblemas: [
      {
        codigo: 'E1', nome: 'Aprendiz de Título', descricao: 'Fase 1.', icone: 'x',
        faseOrdem: 1, obtido: true, conquistadoEm: '2026-09-10T10:00:00Z',
      },
      {
        codigo: 'E2', nome: 'Especialista em Introdução', descricao: 'Fase 2.', icone: 'x',
        faseOrdem: 2, obtido: false, conquistadoEm: null,
      },
    ],
    emblemasObtidos: 1,
    totalDeEmblemas: 2,
    beneficios: [],
  };
}

describe('Conquistas', () => {
  function desenhar(): HTMLElement {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const fixture = TestBed.createComponent(Conquistas);
    // O primeiro detectChanges roda o ngOnInit (a chamada fica pendente no testing
    // controller); os dados entram direto no signal, como se o servidor respondesse.
    fixture.detectChanges();
    fixture.componentInstance.conquistas.set(dados());
    fixture.componentInstance.carregando.set(false);
    fixture.detectChanges();
    return fixture.nativeElement;
  }

  it('marca na escada os niveis passados, o atual e os proximos', () => {
    const tela = desenhar();
    const degraus: HTMLElement[] = Array.from(tela.querySelectorAll('.jc-escada__degrau'));

    expect(degraus.length).toBe(3);
    expect(degraus[0].classList).toContain('jc-escada__degrau--passado');
    expect(degraus[1].classList).toContain('jc-escada__degrau--atual');
    expect(degraus[1].getAttribute('aria-current')).toBe('step');
    expect(degraus[2].classList).toContain('jc-escada__degrau--futuro');
  });

  it('mostra cada emblema com a medalha da fase, o bloqueado em cinza', () => {
    const tela = desenhar();
    const emblemas: HTMLElement[] = Array.from(tela.querySelectorAll('.jc-emblema'));

    expect(emblemas[0].querySelector('img')?.getAttribute('src')).toBe('medalha-fase1.png');
    expect(emblemas[0].classList).not.toContain('jc-emblema--bloqueado');
    expect(emblemas[1].classList).toContain('jc-emblema--bloqueado');
    expect(emblemas[1].textContent).toContain('Bloqueado');
  });

  // RF77: a secao Beneficios mostra o que o aluno ganhou, com o estado em texto.
  it('lista os beneficios ganhos com o estado de cada um', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const fixture = TestBed.createComponent(Conquistas);
    fixture.detectChanges();
    const comBeneficios = dados();
    comBeneficios.beneficios = [
      {
        beneficioId: 'b1', faseId: 'f1', titulo: 'Ponto extra', descricao: 'Meio ponto.', anexo: null,
        concedidoEm: '2026-09-20T12:00:00Z', utilizadoEm: null,
        resgatePorWhatsapp: false, linkWhatsapp: null,
      },
      {
        beneficioId: 'b2', faseId: 'f1', titulo: 'Orientação', descricao: 'Trinta minutos.', anexo: null,
        concedidoEm: '2026-09-20T12:00:00Z', utilizadoEm: '2026-09-25T12:00:00Z',
        resgatePorWhatsapp: false, linkWhatsapp: null,
      },
    ];
    fixture.componentInstance.conquistas.set(comBeneficios);
    fixture.componentInstance.carregando.set(false);
    fixture.detectChanges();

    const itens: HTMLElement[] = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('.jc-beneficio'));
    expect(itens.length).toBe(2);
    expect(itens[0].textContent).toContain('Disponível');
    expect(itens[1].textContent).toContain('Utilizado em 25/09/2026');
  });

  it('sem beneficios, explica quando eles aparecem', () => {
    const tela = desenhar();

    expect(tela.querySelector('.jc-beneficios__vazio')?.textContent).toContain('Você ainda não ganhou benefícios');
  });

  // RF84: o botao abre o link pronto em outra aba; sem telefone, a frase alternativa.
  it('mostra Agendar pelo WhatsApp com o link, ou a frase quando nao ha telefone', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const fixture = TestBed.createComponent(Conquistas);
    fixture.detectChanges();
    const comResgate = dados();
    comResgate.beneficios = [
      {
        beneficioId: 'b1', faseId: 'f1', titulo: 'Orientação', descricao: '15 min.', anexo: null,
        concedidoEm: '2026-09-20T12:00:00Z', utilizadoEm: null,
        resgatePorWhatsapp: true, linkWhatsapp: 'https://wa.me/5541999998888?text=Ol%C3%A1',
      },
      {
        beneficioId: 'b2', faseId: 'f1', titulo: 'Ponto extra', descricao: 'Meio ponto.', anexo: null,
        concedidoEm: '2026-09-20T12:00:00Z', utilizadoEm: null,
        resgatePorWhatsapp: true, linkWhatsapp: null,
      },
    ];
    fixture.componentInstance.conquistas.set(comResgate);
    fixture.componentInstance.carregando.set(false);
    fixture.detectChanges();

    const itens: HTMLElement[] = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('.jc-beneficio'));
    const link = itens[0].querySelector('a.jc-beneficio__whatsapp') as HTMLAnchorElement;
    expect(link.getAttribute('href')).toBe('https://wa.me/5541999998888?text=Ol%C3%A1');
    expect(link.getAttribute('target')).toBe('_blank');
    expect(itens[1].querySelector('a.jc-beneficio__whatsapp')).toBeNull();
    expect(itens[1].textContent).toContain('Combine o resgate diretamente com seu professor.');
  });
});
