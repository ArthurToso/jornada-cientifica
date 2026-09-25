import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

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
});
