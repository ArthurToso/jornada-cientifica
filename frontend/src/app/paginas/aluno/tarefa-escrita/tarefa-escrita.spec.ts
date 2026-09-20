import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { Router, provideRouter } from '@angular/router';

import { TarefaEscrita } from './tarefa-escrita';
import { Decisao, EtapaNaFase, SubmissaoNoHistorico } from '../../../nucleo/modelos';
import { SubmissaoService } from '../../../nucleo/submissao-service';

function etapa(dicas: string | null): EtapaNaFase {
  return {
    id: 'etapa-1',
    ordem: 1,
    nome: 'Título do Artigo',
    enunciado: 'Escreva o título do seu artigo científico.',
    dicas,
    tipoProducao: 'TEXTO_CURTO',
    tamanhoMinimo: 10,
    tamanhoMaximo: 200,
    xpConclusao: 20,
    estado: 'EM_ANDAMENTO',
    desbloqueada: true,
  };
}

function submissao(
  id: string,
  numeroVersao: number,
  decisao: Decisao | null,
): SubmissaoNoHistorico {
  return {
    id,
    numeroVersao,
    formato: 'TEXTO_CURTO',
    conteudo: 'titulo da versao ' + numeroVersao,
    arquivos: [],
    tamanhoCaracteres: 20,
    enviadaEm: '2026-08-29T12:00:00Z',
    valorDoMomento: false,
    feedback:
      decisao === null
        ? null
        : {
            id: 'feedback-' + id,
            submissaoId: id,
            professorId: 'professora-1',
            decisao,
            comentario: 'Especifique melhor o escopo.',
            avaliadoEm: '2026-08-29T13:00:00Z',
          },
  };
}

describe('TarefaEscrita', () => {
  let tela: TarefaEscrita;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TarefaEscrita],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();

    tela = TestBed.createComponent(TarefaEscrita).componentInstance;
  });

  // O backend entrega da mais recente para a mais antiga; a conversa se le ao
  // contrario, terminando no ultimo parecer, logo acima do campo de escrita.
  it('mostra a conversa em ordem cronologica', () => {
    tela.historico.set([
      submissao('c', 3, null),
      submissao('b', 2, 'REVISAO_NECESSARIA'),
      submissao('a', 1, 'REVISAO_NECESSARIA'),
    ]);

    const versoes: number[] = tela.conversa().map((item) => item.numeroVersao);

    expect(versoes).toEqual([1, 2, 3]);
  });

  it('nao altera a lista original ao inverter a ordem', () => {
    const original: SubmissaoNoHistorico[] = [submissao('b', 2, null), submissao('a', 1, null)];
    tela.historico.set(original);

    tela.conversa();

    expect(original.map((item) => item.numeroVersao)).toEqual([2, 1]);
  });

  it('reconhece que ha pedido de revisao na versao mais recente', () => {
    tela.historico.set([submissao('b', 2, 'REVISAO_NECESSARIA'), submissao('a', 1, 'APROVADO')]);

    expect(tela.revisaoPendente()).toBeTrue();
  });

  it('nao acusa revisao pendente quando a versao mais recente ainda nao foi avaliada', () => {
    tela.historico.set([submissao('b', 2, null), submissao('a', 1, 'REVISAO_NECESSARIA')]);

    expect(tela.revisaoPendente()).toBeFalse();
  });

  it('nao acusa revisao pendente na primeira vez, sem historico', () => {
    tela.historico.set([]);

    expect(tela.revisaoPendente()).toBeFalse();
  });

  describe('dicas contextuais', () => {
    /**
     * Desenha a tarefa sem passar pela rota nem pelo HTTP: o ngOnInit le faseId e
     * etapaId da rota e, sem eles, so manda o aluno de volta ao dashboard — o espiao no
     * navigate segura essa ida. Depois os signals sao preenchidos na mao.
     */
    function desenhar(etapaCarregada: EtapaNaFase): ComponentFixture<TarefaEscrita> {
      const fixture = TestBed.createComponent(TarefaEscrita);
      spyOn(TestBed.inject(Router), 'navigate');
      fixture.detectChanges();
      fixture.componentInstance.carregando.set(false);
      fixture.componentInstance.etapa.set(etapaCarregada);
      fixture.detectChanges();
      return fixture;
    }

    it('mostra as dicas configuradas na etapa', () => {
      const fixture = desenhar(etapa('Diga o que foi feito, com o que e em que contexto.'));
      const raiz: HTMLElement = fixture.nativeElement;
      const gatilho: HTMLButtonElement = raiz.querySelector('.jc-dicas__gatilho')!;

      expect(gatilho.textContent).toContain('Dicas para esta produção');
      // Fechadas, o texto nem chega ao DOM.
      expect(raiz.querySelector('.jc-dicas__texto')).toBeNull();
      expect(gatilho.getAttribute('aria-expanded')).toBe('false');

      gatilho.click();
      fixture.detectChanges();

      expect(gatilho.getAttribute('aria-expanded')).toBe('true');
      expect(raiz.querySelector('.jc-dicas__texto')?.textContent).toContain(
        'Diga o que foi feito, com o que e em que contexto.',
      );
    });

    it('nao desenha o bloco quando a etapa nao tem dicas', () => {
      const fixture = desenhar(etapa(null));

      expect(fixture.componentInstance.temDicas()).toBeFalse();
      expect(fixture.nativeElement.querySelector('.jc-dicas')).toBeNull();
    });

    it('nao desenha o bloco quando as dicas vem em branco', () => {
      const fixture = desenhar(etapa('   '));

      expect(fixture.componentInstance.temDicas()).toBeFalse();
      expect(fixture.nativeElement.querySelector('.jc-dicas')).toBeNull();
    });

    it('nao confunde as dicas de etapas diferentes', () => {
      const fixture = desenhar(etapa('Diga o que foi feito.'));
      fixture.componentInstance.alternarDicas();
      fixture.detectChanges();

      expect(fixture.nativeElement.querySelector('.jc-dicas__texto').textContent).toContain(
        'Diga o que foi feito.',
      );

      const introducao = etapa('Comece pelo contexto amplo e feche no seu problema.');
      introducao.nome = 'Introdução';
      fixture.componentInstance.etapa.set(introducao);
      fixture.detectChanges();

      expect(fixture.nativeElement.querySelector('.jc-dicas__texto').textContent).toContain(
        'Comece pelo contexto amplo e feche no seu problema.',
      );
    });

    it('abrir e fechar as dicas nao mexe no rascunho nem envia a producao', () => {
      const enviar = spyOn(TestBed.inject(SubmissaoService), 'submeter');

      tela.etapa.set(etapa('Uma dica qualquer.'));
      tela.texto.set('Um título em construção');

      tela.alternarDicas();
      expect(tela.dicasAbertas()).toBeTrue();

      tela.alternarDicas();
      expect(tela.dicasAbertas()).toBeFalse();

      expect(tela.texto()).toBe('Um título em construção');
      expect(enviar).not.toHaveBeenCalled();
    });
  });
});
