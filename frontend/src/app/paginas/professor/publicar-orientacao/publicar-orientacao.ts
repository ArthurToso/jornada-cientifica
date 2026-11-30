import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';

import { Botao } from '../../../compartilhado/botao/botao';
import { CampoLinha } from '../../../compartilhado/campo-linha/campo-linha';
import { CampoTexto } from '../../../compartilhado/campo-texto/campo-texto';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { ArquivoService } from '../../../nucleo/arquivo-service';
import { GamificacaoService } from '../../../nucleo/gamificacao-service';
import { Arquivo, EmblemaDoCatalogo, FaseParaProfessor, TrechoDaFrase } from '../../../nucleo/modelos';
import { DicasDaEtapa, NomeDaEtapa, OrientacaoService } from '../../../nucleo/orientacao-service';
import { imagemDaMedalha } from '../../aluno/medalha-da-fase';
import { Icone } from '../../../compartilhado/icone/icone';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { Modal } from '../../../compartilhado/modal/modal';
import { ItemAnexo, tamanhoLegivel } from '../../../compartilhado/item-anexo/item-anexo';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';

/** 15 MB: o mesmo limite de spring.servlet.multipart.max-file-size no backend. */
const TAMANHO_MAXIMO_BYTES = 15 * 1024 * 1024;

/** O mesmo limite de TrechoDaFrase.TAMANHO_MAXIMO_DO_TEXTO no backend (RF89). */
export const TAMANHO_MAXIMO_DO_TRECHO = 40;

/** O tamanho das colunas de nome no banco (jrn_fase, jrn_etapa, gam_emblema). RF90. */
export const TAMANHO_MAXIMO_DO_NOME = 150;

/** O mesmo limite de Etapa.TAMANHO_MAXIMO_DAS_DICAS no backend (JC0134). */
export const TAMANHO_MAXIMO_DAS_DICAS = 2000;

/**
 * Publicacao da orientacao de uma fase: texto e anexos. RF13.
 *
 * Texto e anexos sao salvos separadamente, em chamadas distintas, porque o servidor
 * tambem os trata separadamente desde a migration V8. Isso e o que permite acrescentar
 * um anexo sem reescrever o texto, e excluir um anexo sem mexer nos outros.
 *
 * A orientacao NAO segue a regra de imutabilidade das submissoes: ela e material do
 * professor, nao producao avaliada do aluno. Republicar reescreve no lugar, sem versao
 * anterior — por isso a tela avisa que a alteracao e definitiva.
 *
 * O cartao "Frase da jornada" (RF89) mora nesta tela porque o professor pensa a frase
 * fase por fase, junto com a orientacao. Mas o dado e de outro modulo do backend
 * (gamificacao, ADR-016): sao chamadas separadas, pelo GamificacaoService.
 *
 * O cartao "Nomes desta fase" (RF90) segue a mesma ideia: o nome da fase e das etapas
 * e do modulo jornada, e o da medalha e da gamificacao. Salvar faz ate duas chamadas,
 * uma de cada vez, e a mensagem de erro diz qual parte nao foi salva.
 *
 * O cartao "Dicas das etapas" (JC0134) edita o quadro "Dicas para esta produção" que o
 * aluno ve na tarefa. E do modulo jornada, como os nomes, mas tem botao proprio: dicas
 * e nomes sao revisados em momentos diferentes.
 */
@Component({
  selector: 'jc-publicar-orientacao',
  imports: [Cartao, Botao, CampoLinha, CampoTexto, DatePipe, Icone, Aviso, Modal, ItemAnexo, CabecalhoTela],
  templateUrl: './publicar-orientacao.html',
  styleUrl: './publicar-orientacao.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PublicarOrientacao implements OnInit {
  private readonly orientacoes = inject(OrientacaoService);
  private readonly arquivos = inject(ArquivoService);
  private readonly gamificacao = inject(GamificacaoService);

  readonly fases = signal<FaseParaProfessor[]>([]);
  readonly faseSelecionadaId = signal<string | null>(null);

  readonly texto = signal('');
  readonly arquivosEscolhidos = signal<File[]>([]);

  readonly carregando = signal(true);
  readonly salvandoTexto = signal(false);
  readonly enviandoAnexos = signal(false);
  readonly baixandoId = signal<string | null>(null);
  readonly excluindoId = signal<string | null>(null);

  readonly erro = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);

  /** Frase da jornada (RF89): o trecho de cada fase e o que esta no campo agora. */
  readonly trechos = signal<TrechoDaFrase[]>([]);
  readonly trecho = signal('');
  readonly salvandoTrecho = signal(false);
  readonly tamanhoMaximoDoTrecho = TAMANHO_MAXIMO_DO_TRECHO;

  /**
   * Nomes desta fase (RF90): o que esta nos campos agora. As etapas guardam o id para o
   * PUT e a ordem para o rotulo "Etapa N".
   */
  readonly emblemas = signal<EmblemaDoCatalogo[]>([]);
  readonly nomeDaFase = signal('');
  readonly nomeDaMedalha = signal('');
  readonly nomesDasEtapas = signal<{ etapaId: string; ordem: number; nome: string }[]>([]);
  readonly salvandoNomes = signal(false);
  readonly tamanhoMaximoDoNome = TAMANHO_MAXIMO_DO_NOME;
  readonly imagemDaMedalha = imagemDaMedalha;

  /** Dicas das etapas (JC0134): o que esta nos campos agora, uma entrada por etapa. */
  readonly dicasDasEtapas = signal<{ etapaId: string; ordem: number; nome: string; dicas: string }[]>([]);
  readonly salvandoDicas = signal(false);
  readonly tamanhoMaximoDasDicas = TAMANHO_MAXIMO_DAS_DICAS;

  /** Anexo que o professor pediu para excluir e ainda nao confirmou. */
  readonly anexoParaExcluir = signal<Arquivo | null>(null);

  readonly faseSelecionada = computed<FaseParaProfessor | null>(() => {
    const id = this.faseSelecionadaId();
    if (id === null) {
      return null;
    }
    return this.fases().find((fase) => fase.id === id) ?? null;
  });

  readonly anexos = computed<Arquivo[]>(() => this.faseSelecionada()?.anexos ?? []);

  readonly jaPublicada = computed(() => this.faseSelecionada()?.orientacaoTexto !== null);

  readonly podeSalvarTexto = computed(() => this.texto().trim().length > 0);

  readonly rotuloDoBotaoDeTexto = computed(() => {
    if (this.jaPublicada()) {
      return 'Salvar texto';
    }
    return 'Publicar orientação';
  });

  /** Ja existe trecho salvo para a fase aberta? Decide se "Limpar" aparece. */
  readonly faseTemTrecho = computed(() => this.textoDoTrecho(this.faseSelecionadaId()) !== null);

  readonly podeSalvarTrecho = computed(() => {
    const limpo = this.trecho().trim();
    return limpo.length > 0 && limpo.length <= TAMANHO_MAXIMO_DO_TRECHO;
  });

  /** O nome da medalha salvo hoje para a fase aberta; null enquanto nao carregou. */
  readonly medalhaSalva = computed<string | null>(() => {
    const fase = this.faseSelecionada();
    if (fase === null) {
      return null;
    }
    return this.nomeDaMedalhaDaOrdem(fase.ordem);
  });

  /** Mudou o nome da fase ou o de alguma etapa? Decide se a chamada da jornada sai. */
  readonly faseOuEtapasMudaram = computed(() => {
    const fase = this.faseSelecionada();
    if (fase === null) {
      return false;
    }
    if (this.nomeDaFase().trim() !== fase.nome) {
      return true;
    }
    return this.etapasQueMudaram().length > 0;
  });

  readonly medalhaMudou = computed(() => {
    const salva = this.medalhaSalva();
    return salva !== null && this.nomeDaMedalha().trim() !== salva;
  });

  readonly podeSalvarNomes = computed(() => {
    if (!this.faseOuEtapasMudaram() && !this.medalhaMudou()) {
      return false;
    }
    if (!nomeValido(this.nomeDaFase())) {
      return false;
    }
    if (this.medalhaSalva() !== null && !nomeValido(this.nomeDaMedalha())) {
      return false;
    }
    for (const etapa of this.nomesDasEtapas()) {
      if (!nomeValido(etapa.nome)) {
        return false;
      }
    }
    return true;
  });

  /** Alguma dica mudou e todas cabem no limite? Campo vazio vale: tira o quadro do aluno. */
  readonly podeSalvarDicas = computed(() => {
    if (this.etapasComDicasAlteradas().length === 0) {
      return false;
    }
    for (const etapa of this.dicasDasEtapas()) {
      if (etapa.dicas.trim().length > TAMANHO_MAXIMO_DAS_DICAS) {
        return false;
      }
    }
    return true;
  });

  ngOnInit(): void {
    this.carregar();
    this.carregarFrase();
    this.carregarEmblemas();
  }

  selecionarFase(faseId: string): void {
    this.faseSelecionadaId.set(faseId);
    this.arquivosEscolhidos.set([]);
    this.erro.set(null);
    this.sucesso.set(null);
    this.texto.set(this.faseSelecionada()?.orientacaoTexto ?? '');
    this.trecho.set(this.textoDoTrecho(faseId) ?? '');
    this.preencherNomes();
    this.preencherDicas();
  }

  // --- texto -------------------------------------------------------------

  salvarTexto(): void {
    const fase = this.faseSelecionada();
    if (fase === null || !this.podeSalvarTexto()) {
      return;
    }

    this.salvandoTexto.set(true);
    this.erro.set(null);
    this.sucesso.set(null);

    this.orientacoes.publicarTexto(fase.id, this.texto().trim()).subscribe({
      next: () => {
        this.salvandoTexto.set(false);
        this.sucesso.set(`Texto da Fase ${fase.ordem} publicado. Os alunos já veem a alteração.`);
        this.carregar();
      },
      error: (erro: unknown) => {
        this.salvandoTexto.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível salvar o texto.'));
      },
    });
  }

  // --- nomes desta fase (RF90) ----------------------------------------------

  trocarNomeDaEtapa(etapaId: string, nome: string): void {
    this.nomesDasEtapas.set(
      this.nomesDasEtapas().map((etapa) => {
        if (etapa.etapaId !== etapaId) {
          return etapa;
        }
        return { ...etapa, nome };
      }),
    );
  }

  /**
   * Primeiro a fase e as etapas (jornada), depois a medalha (gamificacao), cada uma so
   * se mudou. Uma de cada vez, e nao em paralelo, para a mensagem de erro poder dizer
   * com certeza o que ja ficou salvo.
   */
  salvarNomes(): void {
    const fase = this.faseSelecionada();
    if (fase === null || !this.podeSalvarNomes()) {
      return;
    }

    this.salvandoNomes.set(true);
    this.erro.set(null);
    this.sucesso.set(null);

    if (!this.faseOuEtapasMudaram()) {
      this.salvarNomeDaMedalha(fase.ordem, false);
      return;
    }

    this.orientacoes.renomearFase(fase.id, this.nomeDaFase().trim(), this.etapasQueMudaram()).subscribe({
      next: (faseSalva) => {
        this.trocarFase(faseSalva);
        if (this.medalhaMudou()) {
          this.salvarNomeDaMedalha(fase.ordem, true);
          return;
        }
        this.terminarNomes(fase.ordem);
      },
      error: (erro: unknown) => {
        this.salvandoNomes.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível salvar os nomes da fase e das etapas.'));
      },
    });
  }

  private salvarNomeDaMedalha(faseOrdem: number, faseJaSalva: boolean): void {
    this.gamificacao.renomearEmblema(faseOrdem, this.nomeDaMedalha().trim()).subscribe({
      next: (salvo) => {
        this.emblemas.set(
          this.emblemas().map((emblema) => {
            if (emblema.faseOrdem !== salvo.faseOrdem) {
              return emblema;
            }
            return salvo;
          }),
        );
        this.terminarNomes(faseOrdem);
      },
      error: (erro: unknown) => {
        this.salvandoNomes.set(false);
        let padrao = 'Não foi possível salvar o nome da medalha.';
        if (faseJaSalva) {
          padrao = 'Os nomes da fase e das etapas foram salvos, mas o da medalha não. Tente salvar de novo.';
        }
        this.erro.set(mensagemDeErro(erro, padrao));
      },
    });
  }

  private terminarNomes(faseOrdem: number): void {
    this.salvandoNomes.set(false);
    this.preencherNomes();
    this.sucesso.set(`Nomes da Fase ${faseOrdem} salvos. Os alunos já veem os nomes novos.`);
  }

  /** So as etapas cujo nome mudou: o PUT nao precisa reenviar as outras. */
  private etapasQueMudaram(): NomeDaEtapa[] {
    const fase = this.faseSelecionada();
    if (fase === null) {
      return [];
    }
    const mudaram: NomeDaEtapa[] = [];
    for (const campo of this.nomesDasEtapas()) {
      const salva = fase.etapas.find((etapa) => etapa.id === campo.etapaId);
      if (salva !== undefined && campo.nome.trim() !== salva.nome) {
        mudaram.push({ etapaId: campo.etapaId, nome: campo.nome.trim() });
      }
    }
    return mudaram;
  }

  /** Poe nos campos os nomes salvos da fase aberta. */
  private preencherNomes(): void {
    const fase = this.faseSelecionada();
    if (fase === null) {
      return;
    }
    this.nomeDaFase.set(fase.nome);
    this.nomeDaMedalha.set(this.nomeDaMedalhaDaOrdem(fase.ordem) ?? '');
    this.nomesDasEtapas.set(
      fase.etapas.map((etapa) => ({ etapaId: etapa.id, ordem: etapa.ordem, nome: etapa.nome })),
    );
  }

  private nomeDaMedalhaDaOrdem(faseOrdem: number): string | null {
    for (const emblema of this.emblemas()) {
      if (emblema.faseOrdem === faseOrdem) {
        return emblema.nome;
      }
    }
    return null;
  }

  /** Troca a fase na lista sem refazer GET /professor/fases, como os anexos. */
  private trocarFase(faseSalva: FaseParaProfessor): void {
    this.fases.set(
      this.fases().map((fase) => {
        if (fase.id !== faseSalva.id) {
          return fase;
        }
        return faseSalva;
      }),
    );
  }

  /** Mesma ideia de carregarFrase: quem chega por ultimo preenche os campos. */
  private carregarEmblemas(): void {
    this.gamificacao.buscarEmblemasDoProfessor().subscribe({
      next: (emblemas) => {
        this.emblemas.set(emblemas);
        this.nomeDaMedalha.set(this.medalhaSalva() ?? '');
      },
      error: () => {
        this.erro.set('Não foi possível carregar os nomes das medalhas.');
      },
    });
  }

  // --- dicas das etapas (JC0134) ----------------------------------------------

  trocarDicasDaEtapa(etapaId: string, dicas: string): void {
    this.dicasDasEtapas.set(
      this.dicasDasEtapas().map((etapa) => {
        if (etapa.etapaId !== etapaId) {
          return etapa;
        }
        return { ...etapa, dicas };
      }),
    );
  }

  salvarDicas(): void {
    const fase = this.faseSelecionada();
    if (fase === null || !this.podeSalvarDicas()) {
      return;
    }

    this.salvandoDicas.set(true);
    this.erro.set(null);
    this.sucesso.set(null);

    this.orientacoes.alterarDicas(fase.id, this.etapasComDicasAlteradas()).subscribe({
      next: (faseSalva) => {
        this.salvandoDicas.set(false);
        this.trocarFase(faseSalva);
        this.preencherDicas();
        this.sucesso.set(`Dicas da Fase ${fase.ordem} salvas. Os alunos já veem as dicas novas.`);
      },
      error: (erro: unknown) => {
        this.salvandoDicas.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível salvar as dicas.'));
      },
    });
  }

  /**
   * So as etapas cujas dicas mudaram, comparando o texto sem os espacos das pontas. A
   * etapa sem dicas chega do servidor como null, e o campo dela como texto vazio: os dois
   * contam como "sem dicas".
   */
  private etapasComDicasAlteradas(): DicasDaEtapa[] {
    const fase = this.faseSelecionada();
    if (fase === null) {
      return [];
    }
    const mudaram: DicasDaEtapa[] = [];
    for (const campo of this.dicasDasEtapas()) {
      const salva = fase.etapas.find((etapa) => etapa.id === campo.etapaId);
      if (salva === undefined) {
        continue;
      }
      const dicasSalvas = salva.dicas ?? '';
      const dicasDoCampo = campo.dicas.trim();
      if (dicasDoCampo !== dicasSalvas) {
        mudaram.push({ etapaId: campo.etapaId, dicas: dicasDoCampo });
      }
    }
    return mudaram;
  }

  /** Poe nos campos as dicas salvas da fase aberta; etapa sem dicas vira campo vazio. */
  private preencherDicas(): void {
    const fase = this.faseSelecionada();
    if (fase === null) {
      return;
    }
    this.dicasDasEtapas.set(
      fase.etapas.map((etapa) => ({
        etapaId: etapa.id,
        ordem: etapa.ordem,
        nome: etapa.nome,
        dicas: etapa.dicas ?? '',
      })),
    );
  }

  // --- frase da jornada (RF89) -----------------------------------------------

  salvarTrecho(): void {
    const fase = this.faseSelecionada();
    if (fase === null || !this.podeSalvarTrecho()) {
      return;
    }

    this.salvandoTrecho.set(true);
    this.erro.set(null);
    this.sucesso.set(null);

    this.gamificacao.salvarTrecho(fase.id, this.trecho().trim()).subscribe({
      next: (salvo) => {
        this.salvandoTrecho.set(false);
        this.trocarTextoDoTrecho(fase.id, salvo.texto);
        this.trecho.set(salvo.texto ?? '');
        this.sucesso.set(`Palavra da Fase ${fase.ordem} salva. Os alunos já veem a frase nova.`);
      },
      error: (erro: unknown) => {
        this.salvandoTrecho.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível salvar a palavra.'));
      },
    });
  }

  limparTrecho(): void {
    const fase = this.faseSelecionada();
    if (fase === null) {
      return;
    }

    this.salvandoTrecho.set(true);
    this.erro.set(null);
    this.sucesso.set(null);

    this.gamificacao.removerTrecho(fase.id).subscribe({
      next: () => {
        this.salvandoTrecho.set(false);
        this.trocarTextoDoTrecho(fase.id, null);
        this.trecho.set('');
        this.sucesso.set(`A Fase ${fase.ordem} ficou sem palavra.`);
      },
      error: (erro: unknown) => {
        this.salvandoTrecho.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível limpar a palavra.'));
      },
    });
  }

  // --- anexos ------------------------------------------------------------

  aoEscolherArquivos(evento: Event): void {
    const campo = evento.target as HTMLInputElement;
    const escolhidos = Array.from(campo.files ?? []);

    const grandeDemais = escolhidos.find((arquivo) => arquivo.size > TAMANHO_MAXIMO_BYTES);
    if (grandeDemais !== undefined) {
      this.erro.set(`"${grandeDemais.name}" passa de 15 MB, o limite aceito pelo servidor.`);
      campo.value = '';
      this.arquivosEscolhidos.set([]);
      return;
    }

    this.erro.set(null);
    this.arquivosEscolhidos.set(escolhidos);
  }

  enviarAnexos(campoArquivo: HTMLInputElement): void {
    const fase = this.faseSelecionada();
    const escolhidos = this.arquivosEscolhidos();
    if (fase === null || escolhidos.length === 0) {
      return;
    }

    this.enviandoAnexos.set(true);
    this.erro.set(null);
    this.sucesso.set(null);

    this.orientacoes.anexar(fase.id, escolhidos).subscribe({
      next: (anexosAtualizados) => {
        this.enviandoAnexos.set(false);
        this.arquivosEscolhidos.set([]);
        // Limpar o input e obrigatorio: sem isso o navegador segue mostrando os
        // nomes antigos e escolher o mesmo arquivo de novo nao dispara o evento.
        campoArquivo.value = '';
        this.sucesso.set(
          escolhidos.length === 1
            ? 'Anexo adicionado.'
            : `${escolhidos.length} anexos adicionados.`,
        );
        this.atualizarAnexosDaFaseSelecionada(anexosAtualizados);
      },
      error: (erro: unknown) => {
        this.enviandoAnexos.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível enviar os anexos.'));
      },
    });
  }

  descartarEscolha(campoArquivo: HTMLInputElement): void {
    this.arquivosEscolhidos.set([]);
    campoArquivo.value = '';
  }

  baixar(anexo: Arquivo): void {
    this.baixandoId.set(anexo.id);
    this.arquivos.baixar(anexo.id, anexo.nomeOriginal).subscribe({
      next: () => this.baixandoId.set(null),
      error: () => {
        this.baixandoId.set(null);
        this.erro.set(`Não foi possível baixar "${anexo.nomeOriginal}".`);
      },
    });
  }

  /**
   * Excluir apaga o arquivo de vez — metadado e conteudo no disco. Nao ha lixeira,
   * entao a confirmacao existe para o clique errado nao custar o material.
   */
  pedirConfirmacaoDeExclusao(anexo: Arquivo): void {
    this.anexoParaExcluir.set(anexo);
  }

  cancelarExclusao(): void {
    this.anexoParaExcluir.set(null);
  }

  confirmarExclusao(): void {
    const fase = this.faseSelecionada();
    const anexo = this.anexoParaExcluir();
    if (fase === null || anexo === null) {
      return;
    }

    this.anexoParaExcluir.set(null);
    this.excluindoId.set(anexo.id);
    this.erro.set(null);
    this.sucesso.set(null);

    this.orientacoes.excluirAnexo(fase.id, anexo.id).subscribe({
      next: () => {
        this.excluindoId.set(null);
        this.sucesso.set(`"${anexo.nomeOriginal}" foi excluído.`);
        const restantes = this.anexos().filter((candidato) => candidato.id !== anexo.id);
        this.atualizarAnexosDaFaseSelecionada(restantes);
      },
      error: (erro: unknown) => {
        this.excluindoId.set(null);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível excluir o anexo.'));
      },
    });
  }

  // --- apoio -------------------------------------------------------------

  /** A lista de escolhidos (antes do envio) mostra o tamanho como os anexos. */
  readonly tamanhoLegivel = tamanhoLegivel;

  /**
   * Troca a lista de anexos da fase aberta sem refazer GET /professor/fases.
   * O servidor ja devolveu a lista atualizada; recarregar tudo so piscaria a tela.
   */
  private atualizarAnexosDaFaseSelecionada(anexos: Arquivo[]): void {
    const id = this.faseSelecionadaId();
    this.fases.set(
      this.fases().map((fase) => {
        if (fase.id !== id) {
          return fase;
        }
        return { ...fase, anexos };
      }),
    );
  }

  private textoDoTrecho(faseId: string | null): string | null {
    for (const trecho of this.trechos()) {
      if (trecho.faseId === faseId) {
        return trecho.texto;
      }
    }
    return null;
  }

  /** Atualiza a previa sem refazer GET /professor/frase, como os anexos. */
  private trocarTextoDoTrecho(faseId: string, texto: string | null): void {
    this.trechos.set(
      this.trechos().map((trecho) => {
        if (trecho.faseId !== faseId) {
          return trecho;
        }
        return { ...trecho, texto };
      }),
    );
  }

  /**
   * As duas cargas (fases e frase) correm em paralelo e qualquer uma pode chegar
   * primeiro. Por isso as duas preenchem o campo do trecho: quem chega por ultimo ja
   * encontra a outra metade pronta.
   */
  private carregarFrase(): void {
    this.gamificacao.buscarFraseDoProfessor().subscribe({
      next: (trechos) => {
        this.trechos.set(trechos);
        this.trecho.set(this.textoDoTrecho(this.faseSelecionadaId()) ?? '');
      },
      error: () => {
        this.erro.set('Não foi possível carregar a frase da jornada.');
      },
    });
  }

  private carregar(): void {
    this.carregando.set(true);

    this.orientacoes.listarFases().subscribe({
      next: (fases) => {
        this.fases.set(fases);

        // Primeira carga: abre na Fase 1, a unica com conteudo cadastrado hoje.
        if (this.faseSelecionadaId() === null && fases.length > 0) {
          this.faseSelecionadaId.set(fases[0].id);
          this.texto.set(fases[0].orientacaoTexto ?? '');
          this.trecho.set(this.textoDoTrecho(fases[0].id) ?? '');
          this.preencherNomes();
          this.preencherDicas();
        }

        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar as fases.');
        this.carregando.set(false);
      },
    });
  }
}

function nomeValido(nome: string): boolean {
  const limpo = nome.trim();
  return limpo.length > 0 && limpo.length <= TAMANHO_MAXIMO_DO_NOME;
}

function mensagemDeErro(erro: unknown, padrao: string): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  if (erro instanceof HttpErrorResponse && erro.status === 413) {
    return 'O arquivo é grande demais para o servidor.';
  }
  return padrao;
}
