import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRoute, ActivatedRouteSnapshot, Router, convertToParamMap, provideRouter } from '@angular/router';
import { By } from '@angular/platform-browser';
import { of } from 'rxjs';

import { TarefaEscrita } from './tarefa-escrita';
import { EditorRico } from '../../../compartilhado/editor-rico/editor-rico';
import { Decisao, DetalheFase, EtapaNaFase, SubmissaoNoHistorico } from '../../../nucleo/modelos';
import { SubmissaoService } from '../../../nucleo/submissao-service';
import { JornadaService } from '../../../nucleo/jornada-service';
import { ArtigoService } from '../../../nucleo/artigo-service';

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
     *
     * O comportamento das dicas em si (abrir, fechar, texto em branco) e testado no
     * spec do jc-dicas-etapa; aqui so se confere que a tela as liga a etapa certa.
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

      (raiz.querySelector('.jc-dicas__gatilho') as HTMLButtonElement).click();
      fixture.detectChanges();

      expect(raiz.querySelector('.jc-dicas__texto')?.textContent).toContain(
        'Diga o que foi feito, com o que e em que contexto.',
      );
    });

    it('nao desenha o bloco quando a etapa nao tem dicas', () => {
      const fixture = desenhar(etapa(null));

      expect(fixture.nativeElement.querySelector('.jc-dicas')).toBeNull();
    });

    it('abrir e fechar as dicas nao mexe no rascunho nem envia a producao', () => {
      const enviar = spyOn(TestBed.inject(SubmissaoService), 'submeter');
      const fixture = desenhar(etapa('Uma dica qualquer.'));
      fixture.componentInstance.texto.set('Um título em construção');
      const gatilho = fixture.nativeElement.querySelector('.jc-dicas__gatilho') as HTMLButtonElement;

      gatilho.click();
      fixture.detectChanges();
      gatilho.click();
      fixture.detectChanges();

      expect(fixture.componentInstance.texto()).toBe('Um título em construção');
      expect(enviar).not.toHaveBeenCalled();
    });
  });

  describe('titulo no editor rico (V41)', () => {
    function etapaDoTitulo(): EtapaNaFase {
      return { ...etapa(null), tipoProducao: 'TEXTO_RICO' };
    }

    function faseComEtapa(ordemDaFase: number, etapaDaFase: EtapaNaFase): DetalheFase {
      return {
        id: 'fase-1',
        ordem: ordemDaFase,
        nome: 'Aprendiz de Título',
        descricao: '',
        tempoEstimadoMinutos: 30,
        xpConclusao: 50,
        desbloqueada: true,
        orientacaoTexto: null,
        anexos: [],
        etapas: [etapaDaFase],
        totalEtapas: 1,
        etapasAprovadas: 0,
        etapaAtualId: etapaDaFase.id,
      };
    }

    /**
     * Desenha a tela pelo caminho real do ngOnInit: a rota traz os ids e os tres
     * servicos devolvem os dados na hora (of), sem HTTP.
     */
    async function desenhar(
      fase: DetalheFase,
      historico: SubmissaoNoHistorico[],
    ): Promise<ComponentFixture<TarefaEscrita>> {
      // O beforeEach de fora ja instanciou o modulo, entao overrideProvider nao vale
      // mais aqui: troca-se so o snapshot da rota que a tela vai ler.
      TestBed.inject(ActivatedRoute).snapshot = {
        paramMap: convertToParamMap({ faseId: fase.id, etapaId: 'etapa-1' }),
      } as ActivatedRouteSnapshot;
      spyOn(TestBed.inject(JornadaService), 'obterDetalheDaFase').and.returnValue(of(fase));
      spyOn(TestBed.inject(SubmissaoService), 'listarHistorico').and.returnValue(of(historico));
      spyOn(TestBed.inject(ArtigoService), 'referencias').and.returnValue(of([]));
      const fixture = TestBed.createComponent(TarefaEscrita);
      fixture.detectChanges();
      await fixture.whenStable();
      fixture.detectChanges();
      return fixture;
    }

    /**
     * O modo que a tela entregou ao jc-editor-rico. A barra em si (botoes, formatos,
     * Enter) e testada no spec do editor, com um Quill de verdade: aqui o ngx-quill
     * cria o Quill de forma assincrona e a barra ainda nao esta no DOM.
     */
    function editorDesenhado(fixture: ComponentFixture<TarefaEscrita>): EditorRico {
      return fixture.debugElement.query(By.directive(EditorRico)).componentInstance as EditorRico;
    }

    it('usa a barra reduzida e esconde citacao e figura na etapa do titulo', async () => {
      const fixture = await desenhar(faseComEtapa(1, etapaDoTitulo()), []);
      const raiz: HTMLElement = fixture.nativeElement;

      expect(editorDesenhado(fixture).modo()).toBe('titulo');
      expect(raiz.querySelector('.jc-referencia')).toBeNull();
      expect(raiz.querySelector('.jc-figura')).toBeNull();
    });

    it('mantem a barra academica nas etapas de texto rico das outras fases', async () => {
      const fixture = await desenhar(faseComEtapa(3, etapaDoTitulo()), []);
      const raiz: HTMLElement = fixture.nativeElement;

      expect(editorDesenhado(fixture).modo()).toBe('academico');
      expect(raiz.querySelector('.jc-referencia')).not.toBeNull();
    });

    it('carrega o titulo antigo, enviado como texto puro, como Delta de uma linha', async () => {
      const antiga: SubmissaoNoHistorico = { ...submissao('a', 1, 'APROVADO'), valorDoMomento: true };

      const fixture = await desenhar(faseComEtapa(1, etapaDoTitulo()), [antiga]);
      const esperado = JSON.stringify({ ops: [{ insert: 'titulo da versao 1\n' }] });

      // Sem a conversao o editor abriria vazio e o envio levaria texto puro, que o
      // servidor recusa numa etapa TEXTO_RICO.
      expect(fixture.componentInstance.conteudoInicial()).toBe(esperado);
      expect(fixture.componentInstance.texto()).toBe(esperado);
    });
  });
});
