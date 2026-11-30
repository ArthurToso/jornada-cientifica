/*
 * Espelho em TypeScript dos records devolvidos pela API. Um tipo por DTO do
 * backend, com o mesmo nome de campo — se o backend mudar um contrato, a
 * correcao acontece aqui e o compilador aponta todas as telas afetadas.
 */

export type Papel = 'ALUNO' | 'PROFESSOR';

export type EstadoEtapa =
  | 'NAO_INICIADA'
  | 'EM_ANDAMENTO'
  | 'EM_ANALISE'
  | 'APROVADA'
  | 'REVISAO_NECESSARIA';

export type EstadoFase = 'NAO_INICIADA' | 'EM_ANDAMENTO' | 'CONCLUIDA';

export type Decisao = 'APROVADO' | 'REVISAO_NECESSARIA';

/** identidade/api/UsuarioDTO */
export interface Usuario {
  id: string;
  nomeCompleto: string;
  emailInstitucional: string;
  papel: Papel;
}

/** identidade/api/LoginResponse */
export interface RespostaLogin {
  token: string;
  usuario: Usuario;
}

/** arquivo/api/ArquivoDTO */
export interface Arquivo {
  id: string;
  nomeOriginal: string;
  tipoConteudo: string;
  tamanhoBytes: number;
  enviadoPor: string;
}

/** biblioteca/api/MaterialDTO */
export interface MaterialBiblioteca {
  id: string;
  titulo: string;
  descricao: string;
  faseId: string | null;
  categoria: string | null;
  visivel: boolean;
  publicadoEm: string;
  arquivo: Arquivo;
}

export interface FaseBiblioteca {
  id: string;
  ordem: number;
  nome: string;
}

/** biblioteca/api/OpcoesBibliotecaDTO */
export interface OpcoesBiblioteca {
  fases: FaseBiblioteca[];
  categorias: string[];
}

export interface EstatisticaMaterial {
  materialId: string;
  titulo: string;
  faseId: string | null;
  visualizacoes: number;
  downloads: number;
}

/** biblioteca/api/EstatisticasBibliotecaDTO */
export interface EstatisticasBiblioteca {
  totalMateriais: number;
  totalVisualizacoes: number;
  totalDownloads: number;
  materialMaisAcessado: EstatisticaMaterial | null;
  distribuicaoPorFase: { faseId: string | null; acessos: number }[];
  materiais: EstatisticaMaterial[];
}

/** artigo/api/FiguraDTO */
export interface Figura {
  id: string;
  etapaId: string;
  arquivoId: string;
  legenda: string;
  fonte: string | null;
  ordem: number;
  criadaEm: string;
}

/** artigo/api/ArtigoPreviewDTO */
export interface ArtigoPreview {
  jornadaId: string;
  faseLimite: number;
  autor: string;
  email: string;
  curso: string | null;
  universidade: string | null;
  secoes: SecaoPreview[];
  referencias: ReferenciaBibliografica[];
}

export interface ReferenciaBibliografica {
  id: string;
  titulo: string;
  autores: string;
  ano: number | null;
  veiculo: string | null;
  doi: string | null;
  arquivoId: string | null;
  criadoEm: string;
  tipo: 'ARTIGO' | 'LIVRO' | 'SITE';
  url: string | null;
}

/** artigo/api/SecaoPreviewDTO */
export interface SecaoPreview {
  chave: string;
  titulo: string;
  etapaId: string;
  formato: FormatoConteudo;
  conteudo: string;
  figuras: Figura[];
}

/**
 * submissao/dominio/FormatoConteudo
 *
 * Diz qual campo da submissao carrega a producao: TEXTO_CURTO, TEXTO_RICO e
 * ARTIGO_FINAL usam `conteudo`, ARQUIVOS usa `arquivos`. O outro vem nulo/vazio.
 * Em ARTIGO_FINAL o conteudo e o JSON das secoes do artigo (ADR-014).
 */
export type FormatoConteudo = 'TEXTO_CURTO' | 'TEXTO_RICO' | 'ARQUIVOS' | 'ARTIGO_FINAL';

/** Os dois formatos que uma secao do artigo final pode ter. */
export type FormatoDaSecao = 'TEXTO_CURTO' | 'TEXTO_RICO';

/**
 * artigo/api/SecaoEdicaoFinalDTO — uma secao no editor da edicao final (RF86).
 *
 * formato/conteudo e o que o editor abre (a ultima versao enviada do artigo final ou,
 * na primeira vez, a etapa de origem). formatoDeOrigem/conteudoDeOrigem e o valor do
 * momento atual da origem: e o que o "Reimportar" traz. Limites da etapa de origem.
 */
export interface SecaoEdicaoFinal {
  chave: string;
  titulo: string;
  etapaOrigemId: string;
  formato: FormatoDaSecao;
  conteudo: string;
  formatoDeOrigem: FormatoDaSecao;
  conteudoDeOrigem: string;
  tamanhoMinimo: number | null;
  tamanhoMaximo: number | null;
}

/** artigo/api/EdicaoFinalDTO — GET /api/artigo/edicao-final */
export interface EdicaoFinal {
  etapaId: string;
  /** Nula enquanto o aluno nunca enviou o artigo final. */
  ultimaVersao: number | null;
  secoes: SecaoEdicaoFinal[];
}

/**
 * Uma secao como ela e GRAVADA no conteudo de uma submissao ARTIGO_FINAL
 * (submissao/dominio/ConteudoArtigoFinal). O titulo vai junto so para a tela mostrar o
 * nome da secao ao ler uma versao antiga; o servidor nao o usa.
 */
export interface SecaoGravadaDoArtigoFinal {
  chave: string;
  titulo?: string;
  etapaOrigemId: string;
  formato: FormatoDaSecao;
  conteudo: string;
}

/**
 * jornada/api/FaseApresentadaDTO — GET /api/fases/apresentacao, publico. Uma fase como a
 * tela de cadastro apresenta, para quem ainda nao tem conta: so nome e nomes das etapas.
 */
export interface FaseApresentada {
  ordem: number;
  nome: string;
  etapas: string[];
}

/** jornada/api/FaseNaTrilhaDTO */
export interface FaseNaTrilha {
  id: string;
  ordem: number;
  nome: string;
  descricao: string;
  tempoEstimadoMinutos: number;
  xpConclusao: number;
  desbloqueada: boolean;
  estado: EstadoFase;
  totalEtapas: number;
  etapasAprovadas: number;
  /** Nome e estado de cada etapa, para o card da fase. Vazia em fase bloqueada. */
  etapas: EtapaNaTrilha[];
}

/** jornada/api/EtapaNaTrilhaDTO — so o que o card da fase no dashboard mostra. */
export interface EtapaNaTrilha {
  id: string;
  ordem: number;
  nome: string;
  estado: EstadoEtapa;
}

/**
 * jornada/api/TrilhaDTO
 *
 * Sem xpTotal: o XP e do modulo gamificacao (ADR-005). Quem precisa dele usa
 * GamificacaoService.
 */
export interface Trilha {
  jornadaId: string;
  /**
   * A fase que o aluno retoma pelo botao "Continuar" (RF11). Quem decide e o backend
   * (SequenciaDeFases); a tela so compara ids. Null quando nao ha fase a continuar:
   * tudo que esta desbloqueado ja foi concluido.
   */
  faseAtualId: string | null;
  fases: FaseNaTrilha[];
}

/** jornada/api/EtapaNaFaseDTO */
export interface EtapaNaFase {
  id: string;
  ordem: number;
  nome: string;
  enunciado: string;
  dicas: string | null;
  tipoProducao: 'TEXTO_CURTO' | 'TEXTO_RICO' | 'ARQUIVOS' | 'ARTIGO_FINAL';
  tamanhoMinimo: number | null;
  tamanhoMaximo: number | null;
  xpConclusao: number;
  estado: EstadoEtapa;
  /**
   * O aluno ja pode trabalhar nesta etapa. Quem decide e o backend
   * (jornada/dominio/SequenciaDeEtapas) — a tela so desenha o que veio, e um envio
   * numa etapa com false leva 409 com codigo ETAPA_BLOQUEADA.
   */
  desbloqueada: boolean;
}

/** jornada/api/DetalheFaseDTO */
export interface DetalheFase {
  id: string;
  ordem: number;
  nome: string;
  descricao: string;
  tempoEstimadoMinutos: number;
  xpConclusao: number;
  desbloqueada: boolean;
  orientacaoTexto: string | null;
  anexos: Arquivo[];
  etapas: EtapaNaFase[];
  totalEtapas: number;
  etapasAprovadas: number;
  /**
   * Em qual etapa o aluno esta agora. Nulo quando a fase nao tem etapa cadastrada ou
   * quando todas ja foram aprovadas — nos dois casos nao ha proximo passo na fase.
   */
  etapaAtualId: string | null;
}

/** submissao/api/FeedbackDTO */
export interface Feedback {
  id: string;
  submissaoId: string;
  professorId: string;
  decisao: Decisao;
  comentario: string | null;
  avaliadoEm: string;
}

/**
 * submissao/api/SubmissaoNoHistoricoDTO
 *
 * valorDoMomento marca a versao vigente da etapa (a mais recente aprovada ou, se
 * nenhuma foi aprovada, a mais recente enviada). Exatamente uma vem com true —
 * quem decide isso e o backend, o frontend so exibe.
 */
export interface SubmissaoNoHistorico {
  id: string;
  numeroVersao: number;
  formato: FormatoConteudo;
  conteudo: string | null;
  tamanhoCaracteres: number;
  arquivos: Arquivo[];
  enviadaEm: string;
  valorDoMomento: boolean;
  feedback: Feedback | null;
}

/** submissao/api/SubmissaoDTO */
export interface Submissao {
  id: string;
  jornadaId: string;
  etapaId: string;
  numeroVersao: number;
  formato: FormatoConteudo;
  conteudo: string | null;
  tamanhoCaracteres: number;
  arquivos: Arquivo[];
  enviadaEm: string;
  enviadaPor: string;
}

/** submissao/api/PendenteDeAvaliacaoDTO */
export interface PendenteDeAvaliacao {
  submissaoId: string;
  etapaId: string;
  etapaNome: string;
  faseNome: string;
  alunoNome: string;
  numeroVersao: number;
  enviadaEm: string;
  esperandoHaMinutos: number;
}

/**
 * submissao/api/AvaliacaoRealizadaDTO
 *
 * Um parecer que o professor logado ja registrou. E a contrapartida de
 * PendenteDeAvaliacao: a fila mostra o que falta avaliar, esta lista o que ja
 * foi avaliado.
 */
export interface AvaliacaoRealizada {
  submissaoId: string;
  etapaId: string;
  etapaNome: string;
  alunoNome: string;
  numeroVersao: number;
  enviadaEm: string;
  decisao: Decisao;
  comentario: string;
  avaliadoEm: string;
}

/** submissao/api/DetalheAvaliacaoDTO */
export interface DetalheAvaliacao {
  submissaoId: string;
  etapaId: string;
  etapaNome: string;
  alunoNome: string;
  /** Para o avatar do aluno (foto de perfil, JC0064). */
  alunoId: string;
  ehAVersaoMaisRecente: boolean;
  submissao: SubmissaoNoHistorico;
  historico: SubmissaoNoHistorico[];
}

/**
 * jornada/api/FaseParaProfessorDTO
 *
 * A visao do professor sobre uma fase. Nao tem `estado` nem `desbloqueada`: esses
 * campos so fazem sentido em relacao a um aluno especifico.
 */
export interface FaseParaProfessor {
  id: string;
  ordem: number;
  nome: string;
  descricao: string;
  tempoEstimadoMinutos: number;
  xpConclusao: number;
  totalEtapas: number;
  orientacaoTexto: string | null;
  anexos: Arquivo[];
  orientacaoAtualizadaEm: string | null;
  /** As etapas da fase, na ordem, para o cartao "Nomes desta fase" (RF90). */
  etapas: EtapaDoCatalogo[];
}

/** jornada/api/EtapaDoCatalogoDTO — uma etapa na visao do professor. RF90, JC0134. */
export interface EtapaDoCatalogo {
  id: string;
  ordem: number;
  nome: string;
  /** O quadro "Dicas para esta produção" do aluno; null quando a etapa nao tem dicas. */
  dicas: string | null;
}

/**
 * gamificacao/api/EmblemaDoCatalogoDTO — a medalha de uma fase, pela ORDEM da fase
 * (a gamificacao nao guarda o id da fase, ADR-005). RF90.
 */
export interface EmblemaDoCatalogo {
  faseOrdem: number;
  nome: string;
}

/**
 * gamificacao/api/BeneficioDTO — um beneficio do professor para uma fase. RF76
 *
 * Vem so o faseId: a tela compoe com a lista de fases (GET /professor/fases).
 */
export interface Beneficio {
  id: string;
  faseId: string;
  titulo: string;
  descricao: string;
  anexo: Arquivo | null;
  ativo: boolean;
  criadoEm: string;
  /** Quantos alunos ja ganharam. Acima de zero, so da para desativar (JC0081). */
  quantidadeDeConcessoes: number;
  /** Quem ganhou ve o botao "Agendar pelo WhatsApp". Pode mudar sempre. RF84 */
  resgatePorWhatsapp: boolean;
}

/** jornada/api/OrientacaoDTO */
export interface Orientacao {
  id: string;
  faseId: string;
  texto: string;
  publicadaEm: string;
  atualizadaEm: string;
}

/** gamificacao/api/ProgressoDeNivelDTO — RF06 */
export interface ProgressoDeNivel {
  numero: number;
  nome: string;
  xpMinimoDoNivelAtual: number;
  /** Nulo quando o aluno ja esta no ultimo nivel. */
  xpMinimoDoProximoNivel: number | null;
  nomeDoProximoNivel: string | null;
  xpFaltandoParaOProximo: number;
  percentualParaOProximo: number;
}

/** gamificacao/api/NivelDTO — um degrau da escada de niveis. RF06, RF08 */
export interface NivelDaEscada {
  numero: number;
  nome: string;
  xpMinimo: number;
}

/** gamificacao/api/EmblemaDTO — RF35 */
export interface EmblemaConquista {
  codigo: string;
  nome: string;
  descricao: string;
  icone: string;
  faseOrdem: number;
  obtido: boolean;
  /** Nulo enquanto o emblema esta bloqueado. */
  conquistadoEm: string | null;
}

/**
 * gamificacao/api/ConcessaoDoBeneficioDTO — um aluno que recebeu o beneficio, visto
 * pelo professor dono. RF78
 *
 * podeMarcar e falso quando o aluno ja nao esta numa turma do professor: quem aplica e
 * o professor atual dele.
 */
export interface ConcessaoDoBeneficio {
  concessaoId: string;
  alunoId: string;
  nomeDoAluno: string;
  emailDoAluno: string;
  concedidoEm: string;
  utilizadoEm: string | null;
  podeMarcar: boolean;
}

/**
 * gamificacao/api/BeneficioConquistadoDTO — um beneficio que o aluno ganhou. RF77
 *
 * utilizadoEm e nulo enquanto esta disponivel; a JC0082 passa a preenche-lo.
 */
export interface BeneficioConquistado {
  beneficioId: string;
  faseId: string;
  titulo: string;
  descricao: string;
  anexo: Arquivo | null;
  concedidoEm: string;
  utilizadoEm: string | null;
  /** O professor ligou o resgate pelo WhatsApp neste beneficio. RF84 */
  resgatePorWhatsapp: boolean;
  /** O link wa.me com a mensagem pronta; nulo sem a opcao ou sem telefone. RF84 */
  linkWhatsapp: string | null;
}

/**
 * identidade/api/PerfilAcademicoDTO. So o curso: a universidade da afiliacao e fixa
 * (Universidade Federal do Parana), porque so alunos da UFPR usam a plataforma.
 */
export interface PerfilAcademico {
  curso: string | null;
}

/** comunidade/api/PostagemResumoDTO — uma linha da lista do forum, sem o conteudo. RF43 */
export interface PostagemResumo {
  id: string;
  titulo: string;
  faseId: string;
  ordemFase: number;
  nomeFase: string;
  autorId: string;
  nomeAutor: string;
  publicadaEm: string;
  /** Fixada pelo professor no topo da lista. RF61 */
  fixada: boolean;
}

/** comunidade/api/PostagemDTO — a postagem aberta, com o conteudo em Delta. RF44 */
export interface Postagem extends PostagemResumo {
  conteudo: string;
  /** Quem esta vendo pode excluir? Calculado no servidor. RF46, RF47 */
  podeExcluir: boolean;
  /** Quem esta vendo pode fixar ou desafixar? So professor. RF61 */
  podeFixar: boolean;
}

/** comunidade/api/ComentarioDTO — texto simples, ate 500 caracteres. RF45, RF64, RF65 */
export interface ComentarioDaPostagem {
  id: string;
  postagemId: string;
  autorId: string;
  nomeAutor: string;
  conteudo: string;
  publicadoEm: string;
  /** Quem esta vendo pode excluir? Calculado no servidor. RF46, RF47 */
  podeExcluir: boolean;
}

/** comunidade/api/NovaPostagemRequest — RF42 */
export interface NovaPostagem {
  titulo: string;
  faseId: string;
  conteudo: string;
}

/** jornada/api/FaseResumoDTO — o minimo de uma fase para o seletor de outro modulo. */
export interface FaseResumo {
  id: string;
  ordem: number;
  nome: string;
}
/** gamificacao/api/BeneficioDaFaseDTO — o que o aluno ganha ao concluir a fase. RF13, RF77 */
export interface BeneficioDaFase {
  beneficioId: string;
  titulo: string;
  descricao: string;
  anexo: Arquivo | null;
  conquistado: boolean;
}

/**
 * gamificacao/api/PosicaoDaFraseDTO — RF89. Uma posicao da frase da jornada, como o
 * aluno a ve. `texto` so vem preenchido em fase conquistada que tem trecho cadastrado:
 * o backend nao entrega o que ainda falta.
 */
export interface PosicaoDaFrase {
  faseId: string;
  faseOrdem: number;
  conquistada: boolean;
  texto: string | null;
}

/** gamificacao/api/TrechoDaFraseDTO — RF89. Uma fase na tela do professor. */
export interface TrechoDaFrase {
  faseId: string;
  faseOrdem: number;
  faseNome: string;
  texto: string | null;
}

/** gamificacao/api/ConquistasDTO — RF07 */
export interface Conquistas {
  jornadaId: string;
  xpTotal: number;
  nivel: ProgressoDeNivel;
  /** A escada inteira, em ordem, para a tela desenhar os degraus. */
  niveis: NivelDaEscada[];
  emblemas: EmblemaConquista[];
  emblemasObtidos: number;
  totalDeEmblemas: number;
  /** Os beneficios que o aluno ganhou ao concluir fases. RF77 */
  beneficios: BeneficioConquistado[];
}

/** turma/api/TurmaDTO — a turma na lista do professor. RF87 */
export interface Turma {
  id: string;
  nome: string;
  codigo: string;
  periodo: string;
  quantidadeDeAlunos: number;
  criadaEm: string;
}

/** turma/api/AlunoNaTurmaDTO — RF87 */
export interface AlunoNaTurma {
  alunoId: string;
  nomeCompleto: string;
  emailInstitucional: string;
  matriculadoEm: string;
}

/** turma/api/AlunoSemTurmaDTO — aluno cadastrado sem matrícula ativa. RF75 */
export interface AlunoSemTurma {
  alunoId: string;
  nomeCompleto: string;
  emailInstitucional: string;
}

/** turma/api/DetalheTurmaDTO — a turma com os alunos ativos. RF87 */
export interface DetalheTurma {
  id: string;
  nome: string;
  codigo: string;
  periodo: string;
  criadaEm: string;
  alunos: AlunoNaTurma[];
}

/**
 * turma/api/TurmaDoAlunoDTO — a mesma turma vista pelo ALUNO. RF87
 *
 * Sem a lista de colegas e com o nome do professor: o que o aluno precisa saber e
 * quem o avalia, nao quem mais esta na turma.
 */
export interface TurmaDoAluno {
  id: string;
  nome: string;
  codigo: string;
  periodo: string;
  nomeDoProfessor: string;
  matriculadoEm: string;
}

/** turma/dominio/EstadoMatricula */
export type EstadoMatricula = 'ATIVA' | 'INATIVA';

/** turma/api/MatriculaDTO — resultado de matricular ou desmatricular. RF87 */
export interface Matricula {
  id: string;
  turmaId: string;
  alunoId: string;
  nomeDoAluno: string;
  emailDoAluno: string;
  estado: EstadoMatricula;
  matriculadoEm: string;
}

/** notificacao/dominio/TipoNotificacao — espelha o CHECK de ntf_notificacao.tipo (V29). */
export type TipoNotificacao =
  | 'AVALIACAO_APROVADA'
  | 'AVALIACAO_REVISAO'
  | 'ENTREGA_RECEBIDA'
  | 'MATRICULA_REALIZADA'
  | 'NIVEL_ALCANCADO'
  | 'BENEFICIO_CONCEDIDO';

/** notificacao/api/NotificacaoDTO — RF79. link e a rota do frontend para onde o clique leva. */
export interface Notificacao {
  id: string;
  tipo: TipoNotificacao;
  titulo: string;
  texto: string;
  link: string;
  lida: boolean;
  criadaEm: string;
}

/** notificacao/api/PaginaDeNotificacoesDTO */
export interface PaginaDeNotificacoes {
  itens: Notificacao[];
  pagina: number;
  tamanho: number;
  total: number;
}

/** notificacao/api/ContagemDeNaoLidasDTO */
export interface ContagemDeNaoLidas {
  naoLidas: number;
}
