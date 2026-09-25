import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';

import { Cadastro } from './cadastro';
import { FaseApresentada } from '../../nucleo/modelos';

describe('Cadastro', () => {
  let http: HttpTestingController;

  beforeEach(async () => {
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [Cadastro],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    localStorage.clear();
  });

  const URL_FASES = 'http://localhost:8080/api/fases/apresentacao';

  const FASES: FaseApresentada[] = [
    { ordem: 1, nome: 'Aprendiz de Título', etapas: ['Título'] },
    {
      ordem: 2,
      nome: 'Especialista em Introdução e Fundamentação Teórica',
      etapas: ['Artigos de Referência', 'Introdução', 'Fundamentação Teórica'],
    },
  ];

  /* A tela busca as fases ao abrir; quem monta responde, senao o http.verify() reclama. */
  function montarComFixture() {
    const fixture = TestBed.createComponent(Cadastro);
    fixture.detectChanges();
    http.expectOne(URL_FASES).flush(FASES);
    fixture.detectChanges();
    return fixture;
  }

  function montar() {
    return montarComFixture().componentInstance;
  }

  function preencherFormularioValido(tela: Cadastro) {
    tela.nomeCompleto.set('Ana Maria Silva');
    tela.email.set('ana.silva@ufpr.br');
    tela.senha.set('senha-bem-forte');
    tela.confirmacaoSenha.set('senha-bem-forte');
  }

  it('nao chama a API enquanto o formulario esta invalido', () => {
    const tela = montar();

    tela.criarConta();

    http.expectNone('http://localhost:8080/api/auth/cadastro');
    expect(tela.tentouEnviar()).toBeTrue();
  });

  it('exige que a confirmacao seja igual a senha', () => {
    const tela = montar();
    preencherFormularioValido(tela);
    tela.confirmacaoSenha.set('outra-coisa');

    expect(tela.erroConfirmacao()).toBe('As senhas não conferem.');
    expect(tela.formularioValido()).toBeFalse();
  });

  it('exige senha de pelo menos 8 caracteres, como o backend', () => {
    const tela = montar();
    preencherFormularioValido(tela);
    tela.senha.set('curta');
    tela.confirmacaoSenha.set('curta');

    expect(tela.erroSenha()).toBe('A senha precisa ter pelo menos 8 caracteres.');
  });

  /*
   * Regressao: o botao e type="submit" dentro do <form>, entao um clique ja dispara
   * o (ngSubmit). Se alguem religar o output (acionado) do jc-botao, ou se a trava de
   * reentrada sumir, voltam a sair dois POST por clique — o primeiro cria a conta e o
   * segundo recebe 409 reclamando dela.
   */
  it('manda um POST so mesmo se criarConta for chamado duas vezes', () => {
    const tela = montar();
    preencherFormularioValido(tela);

    tela.criarConta();
    tela.criarConta();

    const requisicoes = http.match('http://localhost:8080/api/auth/cadastro');
    expect(requisicoes.length).toBe(1);

    requisicoes[0].flush({
      token: 'token-fake',
      usuario: {
        id: 'id-fake',
        nomeCompleto: 'Ana Maria Silva',
        emailInstitucional: 'ana.silva@ufpr.br',
        papel: 'ALUNO',
      },
    });
  });

  it('nao manda a confirmacao de senha para a API', () => {
    const tela = montar();
    preencherFormularioValido(tela);

    tela.criarConta();

    const requisicao = http.expectOne('http://localhost:8080/api/auth/cadastro');
    expect(requisicao.request.body).toEqual({
      nomeCompleto: 'Ana Maria Silva',
      email: 'ana.silva@ufpr.br',
      senha: 'senha-bem-forte',
    });

    requisicao.flush({
      token: 'token-fake',
      usuario: {
        id: 'id-fake',
        nomeCompleto: 'Ana Maria Silva',
        emailInstitucional: 'ana.silva@ufpr.br',
        papel: 'ALUNO',
      },
    });
  });

  it('mostra a mensagem de e-mail ja cadastrado quando a API responde 409', () => {
    const tela = montar();
    preencherFormularioValido(tela);

    tela.criarConta();

    http.expectOne('http://localhost:8080/api/auth/cadastro')
      .flush({ detail: 'Ja existe uma conta com este e-mail institucional.' },
        { status: 409, statusText: 'Conflict' });

    expect(tela.erro()).toBe('Já existe uma conta com este e-mail institucional.');
    expect(tela.enviando()).toBeFalse();
  });

  it('lista as fases do banco no painel, com as etapas separadas por ponto', () => {
    const tela: HTMLElement = montarComFixture().nativeElement;

    const fases = tela.querySelectorAll('.jc-cadastro__fase');
    expect(fases.length).toBe(2);
    expect(tela.querySelector('.jc-cadastro__titulo-fases')?.textContent).toContain('2 fases até o artigo');
    expect(fases[1].textContent).toContain('Especialista em Introdução e Fundamentação Teórica');
    expect(fases[1].textContent).toContain('Artigos de Referência · Introdução · Fundamentação Teórica');
  });

  it('continua cadastrando quando a lista de fases nao carrega', () => {
    const fixture = TestBed.createComponent(Cadastro);
    fixture.detectChanges();
    http.expectOne(URL_FASES).flush(null, { status: 500, statusText: 'Server Error' });
    fixture.detectChanges();

    const tela: HTMLElement = fixture.nativeElement;
    expect(tela.querySelector('.jc-cadastro__lista')).toBeNull();
    expect(tela.querySelector('.jc-cadastro__titulo-fases')?.textContent).toContain('Do título ao artigo completo');

    preencherFormularioValido(fixture.componentInstance);
    fixture.componentInstance.criarConta();
    http.expectOne('http://localhost:8080/api/auth/cadastro').flush({
      token: 'token-fake',
      usuario: {
        id: 'id-fake',
        nomeCompleto: 'Ana Maria Silva',
        emailInstitucional: 'ana.silva@ufpr.br',
        papel: 'ALUNO',
      },
    });
  });
});
