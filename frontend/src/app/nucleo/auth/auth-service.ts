import { Injectable, computed, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import { API_BASE } from '../api';
import { Papel, RespostaLogin, Usuario } from '../modelos';

const CHAVE_TOKEN = 'jc.token';
const CHAVE_USUARIO = 'jc.usuario';

/**
 * Guarda a sessao: o JWT e o usuario autenticado.
 *
 * Estado em signal (e nao em BehaviorSubject) porque quem le e o template do
 * shell: signal notifica a deteccao de mudanca do Angular sozinho, sem async pipe.
 *
 * A persistencia e em localStorage para o F5 nao derrubar a sessao. O token nao e
 * segredo do servidor — ele ja e enviado a cada requisicao —, mas fica exposto a
 * XSS; para o escopo do TCC isso e aceitavel e esta registrado aqui de proposito.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly tokenAtual = signal<string | null>(localStorage.getItem(CHAVE_TOKEN));
  private readonly usuarioAtual = signal<Usuario | null>(lerUsuarioSalvo());

  readonly usuario = this.usuarioAtual.asReadonly();
  readonly autenticado = computed(() => this.tokenAtual() !== null);
  readonly papel = computed<Papel | null>(() => this.usuarioAtual()?.papel ?? null);

  constructor(private readonly http: HttpClient) {}

  token(): string | null {
    return this.tokenAtual();
  }

  entrar(email: string, senha: string): Observable<RespostaLogin> {
    return this.http
      .post<RespostaLogin>(`${API_BASE}/auth/login`, { email, senha })
      .pipe(tap((resposta) => this.guardarSessao(resposta)));
  }

  /**
   * Cria a conta e ja abre a sessao: a API responde com o mesmo corpo do login
   * (token + usuario), entao o aluno cai direto no dashboard depois de "Criar Conta".
   * A confirmacao de senha nao vai para a API — ela existe so para o aluno perceber
   * um erro de digitacao, e quem conhece os dois campos digitados e esta tela.
   */
  cadastrar(nomeCompleto: string, email: string, senha: string): Observable<RespostaLogin> {
    return this.http
      .post<RespostaLogin>(`${API_BASE}/auth/cadastro`, { nomeCompleto, email, senha })
      .pipe(tap((resposta) => this.guardarSessao(resposta)));
  }

  /**
   * Troca a senha do usuario autenticado (RF59). Responde 204, sem corpo.
   *
   * Mora aqui, e nao num servico proprio, porque e a credencial da sessao que muda: quem
   * chama precisa, logo em seguida, derrubar a sessao com sair().
   *
   * A confirmacao da senha nova nao vai para a API — ela existe so para o usuario
   * perceber um erro de digitacao, e quem conhece os dois campos e a tela.
   */
  alterarSenha(senhaAtual: string, novaSenha: string): Observable<void> {
    return this.http.put<void>(`${API_BASE}/usuarios/eu/senha`, { senhaAtual, novaSenha });
  }

  /**
   * Troca o nome completo do usuario autenticado (RF57) e atualiza a sessao com o que o
   * servidor devolveu: o menu lateral le o nome deste signal, entao ele muda na hora,
   * sem novo login. O token nao carrega o nome, por isso continua valendo.
   */
  alterarNome(nomeCompleto: string): Observable<Usuario> {
    return this.http
      .put<Usuario>(`${API_BASE}/usuarios/eu/nome`, { nomeCompleto })
      .pipe(tap((usuario) => this.atualizarUsuario(usuario)));
  }

  sair(): void {
    this.tokenAtual.set(null);
    this.usuarioAtual.set(null);
    localStorage.removeItem(CHAVE_TOKEN);
    localStorage.removeItem(CHAVE_USUARIO);
  }

  /** Rota inicial de cada papel, usada pelo login e pelo guard. */
  rotaInicial(): string {
    if (this.papel() === 'PROFESSOR') {
      return '/professor/avaliacoes';
    }
    return '/aluno/dashboard';
  }

  /** Troca so o usuario da sessao, mantendo o token. Grava tambem no localStorage, para o F5 nao trazer o nome antigo. */
  private atualizarUsuario(usuario: Usuario): void {
    this.usuarioAtual.set(usuario);
    localStorage.setItem(CHAVE_USUARIO, JSON.stringify(usuario));
  }

  private guardarSessao(resposta: RespostaLogin): void {
    this.tokenAtual.set(resposta.token);
    this.usuarioAtual.set(resposta.usuario);
    localStorage.setItem(CHAVE_TOKEN, resposta.token);
    localStorage.setItem(CHAVE_USUARIO, JSON.stringify(resposta.usuario));
  }
}

function lerUsuarioSalvo(): Usuario | null {
  const bruto = localStorage.getItem(CHAVE_USUARIO);
  if (bruto === null) {
    return null;
  }
  try {
    return JSON.parse(bruto) as Usuario;
  } catch {
    // localStorage corrompido (edicao manual, versao antiga do app): trata como
    // sessao inexistente em vez de quebrar a inicializacao do app inteiro.
    return null;
  }
}
