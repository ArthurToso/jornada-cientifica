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
