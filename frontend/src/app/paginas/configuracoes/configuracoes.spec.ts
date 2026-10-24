import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpErrorResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { Router, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';

import { Configuracoes } from './configuracoes';
import { AuthService } from '../../nucleo/auth/auth-service';

describe('Configuracoes', () => {
  let tela: Configuracoes;
  let auth: AuthService;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Configuracoes],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();

    tela = TestBed.createComponent(Configuracoes).componentInstance;
    auth = TestBed.inject(AuthService);
    router = TestBed.inject(Router);
  });

  function preencher(senhaAtual: string, novaSenha: string, confirmacao: string): void {
    tela.senhaAtual.set(senhaAtual);
    tela.novaSenha.set(novaSenha);
    tela.confirmacaoSenha.set(confirmacao);
  }

  it('nao envia quando a confirmacao nao confere', () => {
    const alterar = spyOn(auth, 'alterarSenha');
    preencher('senha-atual', 'senha-nova-forte', 'outra-coisa-qualquer');

    tela.alterarSenha();

    expect(tela.erroConfirmacao()).toBe('As senhas não conferem.');
    expect(alterar).not.toHaveBeenCalled();
  });

  it('nao envia quando a nova senha e curta demais', () => {
    const alterar = spyOn(auth, 'alterarSenha');
    preencher('senha-atual', 'curta', 'curta');

    tela.alterarSenha();

    expect(tela.erroNovaSenha()).toBe('A nova senha precisa ter pelo menos 8 caracteres.');
    expect(alterar).not.toHaveBeenCalled();
  });

  it('nao envia sem a senha atual', () => {
    const alterar = spyOn(auth, 'alterarSenha');
    preencher('', 'senha-nova-forte', 'senha-nova-forte');

    tela.alterarSenha();

    expect(tela.erroSenhaAtual()).toBe('Informe sua senha atual.');
    expect(alterar).not.toHaveBeenCalled();
  });

  it('manda apenas a senha atual e a nova para a API', () => {
    const alterar = spyOn(auth, 'alterarSenha').and.returnValue(of(undefined));
    spyOn(auth, 'sair');
    spyOn(router, 'navigate');
    preencher('senha-atual', 'senha-nova-forte', 'senha-nova-forte');

    tela.alterarSenha();

    expect(alterar).toHaveBeenCalledWith('senha-atual', 'senha-nova-forte');
  });

  // A senha trocada e a credencial com que a pessoa entrou: a sessao cai de proposito.
  it('derruba a sessao e leva ao login quando a troca da certo', () => {
    spyOn(auth, 'alterarSenha').and.returnValue(of(undefined));
    const sair = spyOn(auth, 'sair');
    const navegar = spyOn(router, 'navigate');
    preencher('senha-atual', 'senha-nova-forte', 'senha-nova-forte');

    tela.alterarSenha();

    expect(sair).toHaveBeenCalled();
    expect(navegar).toHaveBeenCalledWith(['/login'], { queryParams: { senhaAlterada: true } });
  });

  it('mostra o erro do servidor e mantem a sessao quando a senha atual nao confere', () => {
    const falha = new HttpErrorResponse({
      status: 400,
      error: { detail: 'A senha atual informada nao confere.' },
    });
    spyOn(auth, 'alterarSenha').and.returnValue(throwError(() => falha));
    const sair = spyOn(auth, 'sair');
    const navegar = spyOn(router, 'navigate');
    preencher('senha-errada', 'senha-nova-forte', 'senha-nova-forte');

    tela.alterarSenha();

    expect(tela.erro()).toBe('A senha atual informada nao confere.');
    expect(sair).not.toHaveBeenCalled();
    expect(navegar).not.toHaveBeenCalled();
    expect(tela.enviando()).toBeFalse();
  });

  it('nao envia duas vezes enquanto a chamada esta em voo', () => {
    const alterar = spyOn(auth, 'alterarSenha').and.returnValue(of(undefined));
    spyOn(auth, 'sair');
    spyOn(router, 'navigate');
    preencher('senha-atual', 'senha-nova-forte', 'senha-nova-forte');

    tela.enviando.set(true);
    tela.alterarSenha();

    expect(alterar).not.toHaveBeenCalled();
  });
});

/**
 * RF83: o cartao do WhatsApp so aparece para professor. O AuthService le o usuario do
 * localStorage ao nascer, entao cada caso grava o usuario antes de montar a tela.
 */
describe('Configuracoes: cartao do WhatsApp', () => {
  function desenharComo(papel: 'ALUNO' | 'PROFESSOR'): HTMLElement {
    localStorage.setItem(
      'jc.usuario',
      JSON.stringify({ id: 'u1', nomeCompleto: 'Maria Silva', emailInstitucional: 'maria@ufpr.br', papel }),
    );
    TestBed.configureTestingModule({
      imports: [Configuracoes],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const fixture = TestBed.createComponent(Configuracoes);
    fixture.detectChanges();
    return fixture.nativeElement;
  }

  afterEach(() => localStorage.removeItem('jc.usuario'));

  it('aparece para professor', () => {
    expect(desenharComo('PROFESSOR').querySelector('jc-whatsapp-do-professor')).not.toBeNull();
  });

  it('nao aparece para aluno', () => {
    expect(desenharComo('ALUNO').querySelector('jc-whatsapp-do-professor')).toBeNull();
  });
});

describe('Configuracoes: nome completo (RF57)', () => {
  let tela: Configuracoes;
  let auth: AuthService;

  beforeEach(() => {
    localStorage.setItem(
      'jc.usuario',
      JSON.stringify({ id: 'u1', nomeCompleto: 'Maria Silva', emailInstitucional: 'maria@ufpr.br', papel: 'PROFESSOR' }),
    );
    TestBed.configureTestingModule({
      imports: [Configuracoes],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    tela = TestBed.createComponent(Configuracoes).componentInstance;
    auth = TestBed.inject(AuthService);
  });

  afterEach(() => localStorage.removeItem('jc.usuario'));

  it('abre com o nome atual e so libera o botao quando o nome muda', () => {
    expect(tela.nome()).toBe('Maria Silva');
    expect(tela.podeSalvarNome()).toBeFalse();

    tela.nome.set('Maria Silva Souza');

    expect(tela.podeSalvarNome()).toBeTrue();
  });

  it('nao libera nome em branco nem acima de 150 caracteres', () => {
    tela.nome.set('   ');
    expect(tela.podeSalvarNome()).toBeFalse();

    tela.nome.set('a'.repeat(151));
    expect(tela.podeSalvarNome()).toBeFalse();
  });

  it('envia o nome sem espacos nas pontas e avisa que salvou', () => {
    const alterar = spyOn(auth, 'alterarNome').and.returnValue(
      of({ id: 'u1', nomeCompleto: 'Maria Souza', emailInstitucional: 'maria@ufpr.br', papel: 'PROFESSOR' }),
    );
    tela.nome.set('  Maria Souza  ');

    tela.salvarNome();

    expect(alterar).toHaveBeenCalledWith('Maria Souza');
    expect(tela.nomeSalvo()).toBeTrue();
    expect(tela.erroNome()).toBeNull();
  });

  it('mostra a mensagem do servidor quando a troca falha', () => {
    spyOn(auth, 'alterarNome').and.returnValue(
      throwError(() => new HttpErrorResponse({ status: 400, error: { detail: 'Dados invalidos.' } })),
    );
    tela.nome.set('Maria Souza');

    tela.salvarNome();

    expect(tela.erroNome()).toBe('Dados invalidos.');
    expect(tela.salvandoNome()).toBeFalse();
  });
});
