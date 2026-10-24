import { Routes } from '@angular/router';

import { exigePapel } from './nucleo/auth/papel-guard';
import { Shell } from './layout/shell/shell';
import { Login } from './paginas/login/login';
import { Cadastro } from './paginas/cadastro/cadastro';
import { Configuracoes } from './paginas/configuracoes/configuracoes';
import { Conquistas } from './paginas/aluno/conquistas/conquistas';
import { Dashboard } from './paginas/aluno/dashboard/dashboard';
import { FaseIntroducao } from './paginas/aluno/fase-introducao/fase-introducao';
import { Missao } from './paginas/aluno/missao/missao';
import { TarefaArquivos } from './paginas/aluno/tarefa-arquivos/tarefa-arquivos';
import { EdicaoFinal } from './paginas/aluno/edicao-final/edicao-final';
import { TarefaEscrita } from './paginas/aluno/tarefa-escrita/tarefa-escrita';
import { ResultadoEtapa } from './paginas/aluno/resultado-etapa/resultado-etapa';
import { HistoricoEtapa } from './paginas/aluno/historico-etapa/historico-etapa';
import { MinhaTurma } from './paginas/aluno/minha-turma/minha-turma';
import { SemTurma } from './paginas/aluno/sem-turma/sem-turma';
import { FilaAvaliacao } from './paginas/professor/fila-avaliacao/fila-avaliacao';
import { AvaliarSubmissao } from './paginas/professor/avaliar-submissao/avaliar-submissao';
import { PublicarOrientacao } from './paginas/professor/publicar-orientacao/publicar-orientacao';
import { Turmas } from './paginas/professor/turmas/turmas';
import { Beneficios } from './paginas/professor/beneficios/beneficios';
import { Notificacoes } from './paginas/notificacoes/notificacoes';
import { PreviewArtigo } from './paginas/aluno/preview-artigo/preview-artigo';
import { Biblioteca } from './paginas/biblioteca/biblioteca';
import { Comunidade } from './paginas/comunidade/comunidade';
import { NovaPostagem } from './paginas/comunidade/nova-postagem/nova-postagem';
import { Postagem } from './paginas/comunidade/postagem/postagem';

/**
 * O guard esta na rota-mae (a que desenha o Shell), entao ele vale para toda
 * rota-filha: /aluno/** exige papel ALUNO, /professor/** exige PROFESSOR.
 * Nao ha como esquecer de proteger uma tela nova — basta pendura-la aqui dentro.
 *
 * `data: { fundoCalmo: true }` marca as telas de trabalho (design.md secao 5): o Shell
 * le esse dado e cobre as estrelas atras do conteudo. Tela nova de leitura ou escrita
 * longa entra com ele; tela de celebracao (dashboard, conquistas, resultado) fica sem.
 */
export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: 'login', component: Login },
  // Publica, como o login: quem ainda nao tem conta precisa chegar aqui sem token.
  { path: 'cadastro', component: Cadastro },

  /*
   * Fora do Shell de propósito, e não por descuido: o Shell do aluno carrega a
   * trilha e as conquistas ao abrir, e as duas respondem 409 para quem está sem
   * turma. Aqui dentro, esta tela dispararia o mesmo erro que veio explicar.
   * Continua exigindo papel ALUNO — só não ganha o menu lateral.
   */
  { path: 'sem-turma', component: SemTurma, canActivate: [exigePapel('ALUNO')] },

  {
    path: 'aluno',
    component: Shell,
    canActivate: [exigePapel('ALUNO')],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      { path: 'dashboard', component: Dashboard },
      { path: 'conquistas', component: Conquistas },
      { path: 'turma', component: MinhaTurma },
      { path: 'biblioteca', component: Biblioteca, data: { fundoCalmo: true } },
      // O forum e um so; as tres telas existem nos dois ramos, como Configuracoes.
      { path: 'comunidade', component: Comunidade, data: { fundoCalmo: true } },
      { path: 'comunidade/nova', component: NovaPostagem, data: { fundoCalmo: true } },
      { path: 'comunidade/:postagemId', component: Postagem, data: { fundoCalmo: true } },
      { path: 'artigo/preview', component: PreviewArtigo, data: { fundoCalmo: true } },
      { path: 'fases/:faseId', component: FaseIntroducao, data: { fundoCalmo: true } },
      { path: 'fases/:faseId/missao', component: Missao },
      {
        path: 'fases/:faseId/etapas/:etapaId/escrita',
        component: TarefaEscrita,
        data: { fundoCalmo: true },
      },
      {
        path: 'fases/:faseId/etapas/:etapaId/arquivos',
        component: TarefaArquivos,
        data: { fundoCalmo: true },
      },
      {
        path: 'fases/:faseId/etapas/:etapaId/edicao-final',
        component: EdicaoFinal,
        data: { fundoCalmo: true },
      },
      { path: 'fases/:faseId/etapas/:etapaId/resultado', component: ResultadoEtapa },
      {
        path: 'fases/:faseId/etapas/:etapaId/historico',
        component: HistoricoEtapa,
        data: { fundoCalmo: true },
      },
      // Mesma tela do professor, registrada nos dois ramos: assim o guard de papel
      // continua sendo o da rota-mae, sem um terceiro jeito de proteger tela.
      { path: 'configuracoes', component: Configuracoes },
      { path: 'notificacoes', component: Notificacoes },
    ],
  },

  {
    path: 'professor',
    component: Shell,
    canActivate: [exigePapel('PROFESSOR')],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'avaliacoes' },
      { path: 'avaliacoes', component: FilaAvaliacao, data: { fundoCalmo: true } },
      {
        path: 'avaliacoes/:submissaoId',
        component: AvaliarSubmissao,
        data: { fundoCalmo: true },
      },
      { path: 'orientacoes', component: PublicarOrientacao, data: { fundoCalmo: true } },
      { path: 'turmas', component: Turmas },
      { path: 'beneficios', component: Beneficios },
      { path: 'biblioteca', component: Biblioteca, data: { fundoCalmo: true } },
      { path: 'comunidade', component: Comunidade, data: { fundoCalmo: true } },
      { path: 'comunidade/nova', component: NovaPostagem, data: { fundoCalmo: true } },
      { path: 'comunidade/:postagemId', component: Postagem, data: { fundoCalmo: true } },
      { path: 'configuracoes', component: Configuracoes },
      { path: 'notificacoes', component: Notificacoes },
    ],
  },

  { path: '**', redirectTo: 'login' },
];
