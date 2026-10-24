import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { iniciaisDoNome } from '../../compartilhado/iniciais';
import { Shell } from './shell';

@Component({ template: '<p>tela</p>' })
class TelaDeTeste {}

describe('Shell', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([
          {
            path: '',
            component: Shell,
            children: [
              { path: 'trabalho', component: TelaDeTeste, data: { fundoCalmo: true } },
              { path: 'celebracao', component: TelaDeTeste },
            ],
          },
        ]),
      ],
    });
  });

  function conteudo(harness: RouterTestingHarness): HTMLElement {
    return harness.routeNativeElement!.querySelector('.jc-conteudo') as HTMLElement;
  }

  it('acalma o fundo so nas rotas marcadas com fundoCalmo e troca ao navegar', async () => {
    const harness = await RouterTestingHarness.create('/trabalho');
    expect(conteudo(harness).classList).toContain('jc-conteudo--calmo');

    await harness.navigateByUrl('/celebracao');
    expect(conteudo(harness).classList).not.toContain('jc-conteudo--calmo');

    await harness.navigateByUrl('/trabalho');
    expect(conteudo(harness).classList).toContain('jc-conteudo--calmo');
  });

  // O sino se atualiza ao trocar de tela (alem do relogio de 60 s): cada NavigationEnd
  // pede o contador de novo.
  it('pede o contador do sino de novo a cada troca de tela', async () => {
    const http = TestBed.inject(HttpTestingController);
    const harness = await RouterTestingHarness.create('/trabalho');
    // Descarta o que a primeira navegacao tenha pedido, para contar so a da troca.
    http.match('http://localhost:8080/api/notificacoes/nao-lidas');

    await harness.navigateByUrl('/celebracao');

    expect(http.match('http://localhost:8080/api/notificacoes/nao-lidas').length).toBe(1);
  });
});

/**
 * JC0113: o pop-up de subida de nivel. O AuthService le o usuario do localStorage ao
 * nascer, entao cada caso grava o papel antes de montar o shell.
 */
describe('Shell: pop-up de subida de nivel', () => {
  const API = 'http://localhost:8080/api';

  const conquistas = {
    jornadaId: 'j1',
    xpTotal: 80,
    nivel: {
      numero: 2,
      nome: 'Aprendiz',
      xpMinimoDoNivelAtual: 70,
      xpMinimoDoProximoNivel: 200,
      nomeDoProximoNivel: 'Pesquisador',
      xpFaltandoParaOProximo: 120,
      percentualParaOProximo: 8,
    },
    niveis: [],
    emblemas: [],
    emblemasObtidos: 0,
    totalDeEmblemas: 0,
    beneficios: [],
  };

  const avisoDeNivel = {
    id: 'n1',
    tipo: 'NIVEL_ALCANCADO',
    titulo: 'Novo nível: Aprendiz',
    texto: 'Você alcançou o nível 2, Aprendiz. Veja suas conquistas.',
    link: '/aluno/conquistas',
    lida: false,
    criadaEm: '2026-10-23T12:00:00Z',
  };

  function entrarComo(papel: 'ALUNO' | 'PROFESSOR'): void {
    localStorage.setItem(
      'jc.usuario',
      JSON.stringify({ id: 'u1', nomeCompleto: 'Marina Alves', emailInstitucional: 'marina@ufpr.br', papel }),
    );
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([{ path: '', component: Shell, children: [{ path: 'tela', component: TelaDeTeste }] }]),
      ],
    });
  }

  afterEach(() => localStorage.removeItem('jc.usuario'));

  /**
   * Responde o contador do sino e deixa o effect do shell reagir.
   *
   * Na primeira tela o NavigationEnd acontece antes de o shell se inscrever no Router,
   * entao o primeiro pedido do contador e o do timer(0), que so dispara na volta seguinte
   * do event loop: por isso o setTimeout antes do match. E o effect do shell e de view,
   * entao roda na deteccao de mudancas da fixture do harness.
   */
  async function contadorDoSinoEm(
    http: HttpTestingController,
    harness: RouterTestingHarness,
    naoLidas: number,
  ): Promise<void> {
    await new Promise((resolver) => setTimeout(resolver, 0));
    for (const requisicao of http.match(`${API}/notificacoes/nao-lidas`)) {
      requisicao.flush({ naoLidas });
    }
    harness.fixture.detectChanges();
  }

  function listaDeNotificacoes(http: HttpTestingController) {
    return http.match((r) => r.url === `${API}/notificacoes`);
  }

  it('abre o pop-up com o nivel novo quando ha aviso de nivel nao lido', async () => {
    entrarComo('ALUNO');
    const http = TestBed.inject(HttpTestingController);
    const harness = await RouterTestingHarness.create('/tela');

    await contadorDoSinoEm(http, harness, 1);
    listaDeNotificacoes(http)[0].flush({ itens: [avisoDeNivel], pagina: 0, tamanho: 10, total: 1 });
    for (const requisicao of http.match(`${API}/gamificacao/conquistas`)) {
      requisicao.flush(conquistas);
    }
    harness.fixture.detectChanges();

    const popup: HTMLElement | null = harness.fixture.nativeElement.querySelector('jc-celebracao-de-nivel');
    expect(popup).not.toBeNull();
    expect(popup!.textContent).toContain('Você chegou ao nível Aprendiz!');
  });

  it('ao fechar, marca o aviso como lido e some', async () => {
    entrarComo('ALUNO');
    const http = TestBed.inject(HttpTestingController);
    const harness = await RouterTestingHarness.create('/tela');
    await contadorDoSinoEm(http, harness, 1);
    listaDeNotificacoes(http)[0].flush({ itens: [avisoDeNivel], pagina: 0, tamanho: 10, total: 1 });
    for (const requisicao of http.match(`${API}/gamificacao/conquistas`)) {
      requisicao.flush(conquistas);
    }
    harness.fixture.detectChanges();

    const fechar: HTMLButtonElement = harness.fixture.nativeElement.querySelector('jc-celebracao-de-nivel jc-botao button');
    fechar.click();
    harness.fixture.detectChanges();

    const marcacao = http.expectOne(`${API}/notificacoes/n1/lida`);
    expect(marcacao.request.method).toBe('POST');
    marcacao.flush(null);
    expect(harness.fixture.nativeElement.querySelector('jc-celebracao-de-nivel')).toBeNull();
  });

  it('nao abre nada quando os avisos nao lidos sao de outro tipo', async () => {
    entrarComo('ALUNO');
    const http = TestBed.inject(HttpTestingController);
    const harness = await RouterTestingHarness.create('/tela');

    await contadorDoSinoEm(http, harness, 1);
    listaDeNotificacoes(http)[0].flush({
      itens: [{ ...avisoDeNivel, id: 'n2', tipo: 'AVALIACAO_APROVADA' }],
      pagina: 0,
      tamanho: 10,
      total: 1,
    });
    harness.fixture.detectChanges();

    expect(harness.fixture.nativeElement.querySelector('jc-celebracao-de-nivel')).toBeNull();
  });

  it('para professor nem procura aviso de nivel', async () => {
    entrarComo('PROFESSOR');
    const http = TestBed.inject(HttpTestingController);
    const harness = await RouterTestingHarness.create('/tela');

    await contadorDoSinoEm(http, harness, 3);

    expect(listaDeNotificacoes(http).length).toBe(0);
  });
});

describe('iniciaisDoNome', () => {
  it('usa a primeira e a ultima palavra do nome', () => {
    expect(iniciaisDoNome('Ana Beatriz Souza')).toBe('AS');
    expect(iniciaisDoNome('  bruno   aluno ')).toBe('BA');
  });

  it('da uma letra para nome de uma palavra e vazio para nome vazio', () => {
    expect(iniciaisDoNome('Carlos')).toBe('C');
    expect(iniciaisDoNome('')).toBe('');
  });
});
