import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { AuthService } from '../../nucleo/auth/auth-service';
import { GamificacaoService } from '../../nucleo/gamificacao-service';
import { Papel } from '../../nucleo/modelos';
import { CabecalhoTela } from './cabecalho-tela';

describe('CabecalhoTela', () => {
  function montar(papel: Papel) {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const auth = TestBed.inject(AuthService);
    spyOn(auth, 'papel').and.returnValue(papel);
    const gamificacao = TestBed.inject(GamificacaoService);
    spyOn(gamificacao, 'conquistas').and.returnValue({ xpTotal: 350 } as never);

    const fixture = TestBed.createComponent(CabecalhoTela);
    fixture.componentRef.setInput('titulo', 'Introdução');
    fixture.componentRef.setInput('voltarPara', ['/aluno/fases', 'f2']);
    fixture.componentRef.setInput('voltarRotulo', 'Fase 2');
    fixture.detectChanges();
    return fixture;
  }

  it('mostra a pilula de XP para o aluno', () => {
    const fixture = montar('ALUNO');
    expect(fixture.nativeElement.querySelector('.jc-cabecalho__xp').textContent).toContain('350 XP');
  });

  it('esconde a pilula de XP do professor', () => {
    const fixture = montar('PROFESSOR');
    expect(fixture.nativeElement.querySelector('.jc-cabecalho__xp')).toBeNull();
  });

  it('o voltar e um link para o destino recebido', () => {
    const fixture = montar('ALUNO');
    const voltar: HTMLAnchorElement = fixture.nativeElement.querySelector('a.jc-cabecalho__voltar');
    expect(voltar.getAttribute('href')).toBe('/aluno/fases/f2');
    expect(voltar.textContent).toContain('Fase 2');
  });
});
