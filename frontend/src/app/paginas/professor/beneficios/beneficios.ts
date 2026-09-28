import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Observable, forkJoin } from 'rxjs';

import { Botao } from '../../../compartilhado/botao/botao';
import { CampoLinha } from '../../../compartilhado/campo-linha/campo-linha';
import { CampoTexto } from '../../../compartilhado/campo-texto/campo-texto';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { Icone } from '../../../compartilhado/icone/icone';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { Modal } from '../../../compartilhado/modal/modal';
import { Vazio } from '../../../compartilhado/vazio/vazio';
import { ItemAnexo } from '../../../compartilhado/item-anexo/item-anexo';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { ArquivoService } from '../../../nucleo/arquivo-service';
import { BeneficioService } from '../../../nucleo/beneficio-service';
import { Beneficio, ConcessaoDoBeneficio, FaseParaProfessor } from '../../../nucleo/modelos';
import { OrientacaoService } from '../../../nucleo/orientacao-service';
import { WhatsappService } from '../../../nucleo/whatsapp-service';
import { RouterLink } from '@angular/router';

/** 50 MB: o mesmo limite de spring.servlet.multipart.max-file-size no backend. */
const TAMANHO_MAXIMO_BYTES = 50 * 1024 * 1024;

/**
 * Cadastro dos beneficios que o professor oferece a quem concluir cada fase. RF76,
 * ADR-009.
 *
 * As fases ficam a esquerda, como na tela de Orientacoes (a lista de selecao do
 * professor, design.md secao 8), e os beneficios da fase escolhida a direita. A lista
 * de fases vem de GET /professor/fases e os beneficios de GET /professor/beneficios:
 * o servidor manda so o faseId, e a tela junta as duas (ADR-005 secao 2).
 *
 * Cada acao devolve o beneficio atualizado, e a tela troca so ele na lista, sem
 * recarregar tudo.
 */
@Component({
  selector: 'jc-beneficios',
  imports: [Cartao, Botao, CampoLinha, CampoTexto, Icone, Aviso, Modal, Vazio, ItemAnexo, CabecalhoTela, DatePipe, RouterLink],
  templateUrl: './beneficios.html',
  styleUrl: './beneficios.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Beneficios implements OnInit {
  private readonly servico = inject(BeneficioService);
  private readonly orientacoes = inject(OrientacaoService);
  private readonly arquivos = inject(ArquivoService);
  private readonly whatsapp = inject(WhatsappService);

  /**
   * O professor tem numero de WhatsApp cadastrado? Sem ele, a opcao de resgate fica
   * desabilitada (o servidor tambem recusa). Comeca falso ate a resposta chegar.
   */
  readonly temWhatsapp = signal(false);

  readonly fases = signal<FaseParaProfessor[]>([]);
  readonly faseSelecionadaId = signal<string | null>(null);
  readonly beneficios = signal<Beneficio[]>([]);

  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);

  // --- formulario de novo beneficio ---
  readonly novoTitulo = signal('');
  readonly novaDescricao = signal('');
  readonly criando = signal(false);

  // --- edicao de um beneficio (um por vez) ---
  readonly editandoId = signal<string | null>(null);
  readonly edicaoFaseId = signal('');
  readonly edicaoTitulo = signal('');
  readonly edicaoDescricao = signal('');

  /** Beneficio com uma acao em andamento: desabilita os botoes dele. */
  readonly ocupadoId = signal<string | null>(null);

  // --- quem recebeu (RF78): um beneficio aberto por vez ---
  readonly concessoesDeId = signal<string | null>(null);
  readonly concessoes = signal<ConcessaoDoBeneficio[]>([]);
  readonly carregandoConcessoes = signal(false);
  /** Concessao cujo botao Marcar/Desfazer esta girando. */
  readonly marcandoId = signal<string | null>(null);

  /** Beneficio que o professor pediu para excluir e ainda nao confirmou. */
  readonly beneficioParaExcluir = signal<Beneficio | null>(null);

  readonly faseSelecionada = computed<FaseParaProfessor | null>(() => {
    const id = this.faseSelecionadaId();
    if (id === null) {
      return null;
    }
    return this.fases().find((fase) => fase.id === id) ?? null;
  });

  readonly beneficiosDaFase = computed<Beneficio[]>(() =>
    this.beneficios().filter((beneficio) => beneficio.faseId === this.faseSelecionadaId()),
  );

  readonly podeCriar = computed(
    () => this.novoTitulo().trim().length > 0 && this.novaDescricao().trim().length > 0,
  );

  readonly podeSalvarEdicao = computed(
    () => this.edicaoTitulo().trim().length > 0 && this.edicaoDescricao().trim().length > 0,
  );

  ngOnInit(): void {
    this.carregar();
    // Fora do forkJoin de proposito: se falhar, a tela aparece inteira e so a opcao de
    // resgate fica desabilitada.
    this.whatsapp.obter().subscribe({
      next: (resposta) => this.temWhatsapp.set(resposta.telefone !== null),
      error: () => this.temWhatsapp.set(false),
    });
  }

  /** Quantos beneficios a fase tem, para a lista da esquerda. */
  quantidadeNaFase(faseId: string): number {
    return this.beneficios().filter((beneficio) => beneficio.faseId === faseId).length;
  }

  selecionarFase(faseId: string): void {
    this.faseSelecionadaId.set(faseId);
    this.cancelarEdicao();
    this.concessoesDeId.set(null);
    this.limparMensagens();
  }

  // --- criar -------------------------------------------------------------

  criar(): void {
    const faseId = this.faseSelecionadaId();
    if (faseId === null || !this.podeCriar()) {
      return;
    }
    this.criando.set(true);
    this.limparMensagens();

    this.servico.criar(faseId, this.novoTitulo().trim(), this.novaDescricao().trim()).subscribe({
      next: (criado) => {
        this.criando.set(false);
        this.beneficios.set([...this.beneficios(), criado]);
        this.novoTitulo.set('');
        this.novaDescricao.set('');
        this.sucesso.set(`"${criado.titulo}" cadastrado. Quem concluir esta fase vai recebê-lo.`);
      },
      error: (erro: unknown) => {
        this.criando.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível cadastrar o benefício.'));
      },
    });
  }

  // --- editar ------------------------------------------------------------

  editar(beneficio: Beneficio): void {
    this.editandoId.set(beneficio.id);
    this.edicaoFaseId.set(beneficio.faseId);
    this.edicaoTitulo.set(beneficio.titulo);
    this.edicaoDescricao.set(beneficio.descricao);
    this.limparMensagens();
  }

  cancelarEdicao(): void {
    this.editandoId.set(null);
  }

  /** O select da fase e um elemento nativo: o valor chega pelo evento de change. */
  aoEscolherFaseDaEdicao(evento: Event): void {
    this.edicaoFaseId.set((evento.target as HTMLSelectElement).value);
  }

  salvarEdicao(): void {
    const id = this.editandoId();
    if (id === null || !this.podeSalvarEdicao()) {
      return;
    }
    this.ocupadoId.set(id);
    this.limparMensagens();
    this.servico
      .editar(id, this.edicaoFaseId(), this.edicaoTitulo().trim(), this.edicaoDescricao().trim())
      .subscribe({
        next: (atualizado) => {
          this.ocupadoId.set(null);
          this.substituir(atualizado);
          // So fecha o formulario quando deu certo: com erro, o que foi digitado fica.
          this.editandoId.set(null);
          this.sucesso.set('Benefício salvo.');
        },
        error: (erro: unknown) => {
          this.ocupadoId.set(null);
          this.erro.set(mensagemDeErro(erro, 'Não foi possível salvar o benefício.'));
        },
      });
  }

  // --- ativar e desativar ------------------------------------------------

  desativar(beneficio: Beneficio): void {
    this.executar(
      beneficio.id,
      this.servico.desativar(beneficio.id),
      `"${beneficio.titulo}" desativado: não vale para quem concluir a fase daqui em diante.`,
      'Não foi possível desativar o benefício.',
    );
  }

  reativar(beneficio: Beneficio): void {
    this.executar(
      beneficio.id,
      this.servico.reativar(beneficio.id),
      `"${beneficio.titulo}" reativado.`,
      'Não foi possível reativar o benefício.',
    );
  }

  // --- anexo -------------------------------------------------------------

  aoEscolherAnexo(beneficio: Beneficio, evento: Event): void {
    const campo = evento.target as HTMLInputElement;
    const arquivo = campo.files?.[0] ?? null;
    // Limpar o input: sem isso, escolher o mesmo arquivo de novo nao dispara change.
    campo.value = '';
    if (arquivo === null) {
      return;
    }
    if (arquivo.size > TAMANHO_MAXIMO_BYTES) {
      this.erro.set(`"${arquivo.name}" passa de 50 MB, o limite aceito pelo servidor.`);
      return;
    }
    this.executar(
      beneficio.id,
      this.servico.anexar(beneficio.id, arquivo),
      `Anexo "${arquivo.name}" salvo.`,
      'Não foi possível salvar o anexo.',
    );
  }

  removerAnexo(beneficio: Beneficio): void {
    this.executar(
      beneficio.id,
      this.servico.removerAnexo(beneficio.id),
      'Anexo removido.',
      'Não foi possível remover o anexo.',
    );
  }

  baixarAnexo(beneficio: Beneficio): void {
    if (beneficio.anexo === null) {
      return;
    }
    const anexo = beneficio.anexo;
    this.arquivos.baixar(anexo.id, anexo.nomeOriginal).subscribe({
      error: () => this.erro.set(`Não foi possível baixar "${anexo.nomeOriginal}".`),
    });
  }

  // --- excluir -----------------------------------------------------------

  pedirConfirmacaoDeExclusao(beneficio: Beneficio): void {
    this.beneficioParaExcluir.set(beneficio);
  }

  cancelarExclusao(): void {
    this.beneficioParaExcluir.set(null);
  }

  confirmarExclusao(): void {
    const alvo = this.beneficioParaExcluir();
    if (alvo === null) {
      return;
    }
    this.beneficioParaExcluir.set(null);
    this.ocupadoId.set(alvo.id);
    this.limparMensagens();

    this.servico.excluir(alvo.id).subscribe({
      next: () => {
        this.ocupadoId.set(null);
        this.beneficios.set(this.beneficios().filter((beneficio) => beneficio.id !== alvo.id));
        this.sucesso.set(`"${alvo.titulo}" excluído.`);
      },
      error: (erro: unknown) => {
        this.ocupadoId.set(null);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível excluir o benefício.'));
      },
    });
  }

  // --- apoio -------------------------------------------------------------

  /**
   * O caminho comum das acoes sobre um beneficio: marca-o como ocupado, chama o
   * servidor, e troca na lista a versao que voltou. Se a fase mudou numa edicao, o
   * beneficio sai da lista da fase aberta sozinho, porque beneficiosDaFase filtra
   * pelo faseId.
   */
  private executar(
    id: string,
    chamada: Observable<Beneficio>,
    mensagemDeSucesso: string,
    mensagemDeFalha: string,
  ): void {
    this.ocupadoId.set(id);
    this.limparMensagens();
    chamada.subscribe({
      next: (atualizado) => {
        this.ocupadoId.set(null);
        this.substituir(atualizado);
        this.sucesso.set(mensagemDeSucesso);
      },
      error: (erro: unknown) => {
        this.ocupadoId.set(null);
        this.erro.set(mensagemDeErro(erro, mensagemDeFalha));
      },
    });
  }

  private substituir(atualizado: Beneficio): void {
    this.beneficios.set(
      this.beneficios().map((beneficio) => {
        if (beneficio.id !== atualizado.id) {
          return beneficio;
        }
        return atualizado;
      }),
    );
  }

  private limparMensagens(): void {
    this.erro.set(null);
    this.sucesso.set(null);
  }

  private carregar(): void {
    this.carregando.set(true);
    // As duas chamadas sao independentes; forkJoin espera as duas para a tela nao
    // aparecer pela metade.
    forkJoin({
      fases: this.orientacoes.listarFases(),
      beneficios: this.servico.listar(),
    }).subscribe({
      next: (resultado) => {
        this.fases.set(resultado.fases);
        this.beneficios.set(resultado.beneficios);
        if (resultado.fases.length > 0) {
          this.faseSelecionadaId.set(resultado.fases[0].id);
        }
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar os benefícios.');
        this.carregando.set(false);
      },
    });
  }

  // --- quem recebeu e o uso (RF78) ----------------------------------------

  /**
   * Abre (ou fecha) a lista de quem recebeu o beneficio. A lista so e pedida ao abrir:
   * a maioria dos cartoes nunca e aberta, e carregar todas de uma vez seria uma
   * chamada por beneficio a cada entrada na tela.
   */
  alternarConcessoes(beneficio: Beneficio): void {
    if (this.concessoesDeId() === beneficio.id) {
      this.concessoesDeId.set(null);
      return;
    }
    this.concessoesDeId.set(beneficio.id);
    this.concessoes.set([]);
    this.carregandoConcessoes.set(true);
    this.servico.listarConcessoes(beneficio.id).subscribe({
      next: (lista) => {
        this.concessoes.set(lista);
        this.carregandoConcessoes.set(false);
      },
      error: (erro: unknown) => {
        this.carregandoConcessoes.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível carregar quem recebeu o benefício.'));
      },
    });
  }

  marcarUso(beneficio: Beneficio, concessao: ConcessaoDoBeneficio): void {
    this.executarUso(
      this.servico.marcarUso(beneficio.id, concessao.concessaoId),
      concessao,
      `Uso registrado para ${concessao.nomeDoAluno}.`,
      'Não foi possível registrar o uso.',
    );
  }

  desfazerUso(beneficio: Beneficio, concessao: ConcessaoDoBeneficio): void {
    this.executarUso(
      this.servico.desfazerUso(beneficio.id, concessao.concessaoId),
      concessao,
      `Uso desfeito para ${concessao.nomeDoAluno}. O registro fica no histórico.`,
      'Não foi possível desfazer o uso.',
    );
  }

  private executarUso(
    chamada: Observable<ConcessaoDoBeneficio>,
    concessao: ConcessaoDoBeneficio,
    mensagemDeSucesso: string,
    mensagemDeFalha: string,
  ): void {
    this.marcandoId.set(concessao.concessaoId);
    this.limparMensagens();
    chamada.subscribe({
      next: (atualizada) => {
        this.marcandoId.set(null);
        this.concessoes.set(
          this.concessoes().map((item) => {
            if (item.concessaoId !== atualizada.concessaoId) {
              return item;
            }
            return atualizada;
          }),
        );
        this.sucesso.set(mensagemDeSucesso);
      },
      error: (erro: unknown) => {
        this.marcandoId.set(null);
        this.erro.set(mensagemDeErro(erro, mensagemDeFalha));
      },
    });
  }

  // --- resgate pelo WhatsApp (RF84) -----------------------------------------

  /**
   * Liga ou desliga pelo estado atual. Vale mesmo depois das concessoes: muda so como o
   * aluno combina o resgate, nao o que ele ganhou.
   */
  alternarResgatePorWhatsapp(beneficio: Beneficio): void {
    if (beneficio.resgatePorWhatsapp) {
      this.executar(
        beneficio.id,
        this.servico.desligarResgatePorWhatsapp(beneficio.id),
        `Resgate pelo WhatsApp desligado em "${beneficio.titulo}".`,
        'Não foi possível desligar o resgate pelo WhatsApp.',
      );
      return;
    }
    this.executar(
      beneficio.id,
      this.servico.ligarResgatePorWhatsapp(beneficio.id),
      `Quem ganhar "${beneficio.titulo}" vai ver o botão Agendar pelo WhatsApp.`,
      'Não foi possível ligar o resgate pelo WhatsApp.',
    );
  }
}

/** O servidor manda o texto pronto em `detail` (RFC 7807); ele diz mais que o padrao. */
function mensagemDeErro(erro: unknown, padrao: string): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  return padrao;
}
