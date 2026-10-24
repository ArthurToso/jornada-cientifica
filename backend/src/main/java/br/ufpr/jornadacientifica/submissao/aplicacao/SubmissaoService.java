package br.ufpr.jornadacientifica.submissao.aplicacao;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.artigo.ArtigoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.submissao.api.SecaoDoArtigoFinalDTO;
import br.ufpr.jornadacientifica.submissao.api.SubmissaoDTO;
import br.ufpr.jornadacientifica.submissao.api.evento.SubmissaoRegistradaEvent;
import br.ufpr.jornadacientifica.submissao.dominio.ArquivoDaSubmissao;
import br.ufpr.jornadacientifica.submissao.dominio.ConteudoArtigoFinal;
import br.ufpr.jornadacientifica.submissao.dominio.ConteudoRico;
import br.ufpr.jornadacientifica.submissao.dominio.Decisao;
import br.ufpr.jornadacientifica.submissao.dominio.FormatoConteudo;
import br.ufpr.jornadacientifica.submissao.dominio.SecaoDoArtigoFinal;
import br.ufpr.jornadacientifica.submissao.dominio.Submissao;
import br.ufpr.jornadacientifica.submissao.infra.ArquivoDaSubmissaoRepository;
import br.ufpr.jornadacientifica.submissao.infra.SubmissaoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class SubmissaoService {

    // Comparados como String literal, nao como o enum TipoProducao — submissao nao pode
    // importar jornada.dominio (regra de fronteira). Os valores sao conhecidos aqui so
    // como dado do contrato publico (EtapaDTO.tipoProducao()), nao como tipo.
    private static final String TIPO_TEXTO_CURTO = "TEXTO_CURTO";
    private static final String TIPO_TEXTO_RICO = "TEXTO_RICO";
    private static final String TIPO_ARQUIVOS = "ARQUIVOS";
    private static final String TIPO_ARTIGO_FINAL = "ARTIGO_FINAL";

    private static final String TIPO_CONTEUDO_PDF = "application/pdf";

    private final SubmissaoRepository submissaoRepository;
    private final ArquivoDaSubmissaoRepository arquivoDaSubmissaoRepository;
    private final JornadaFacade jornadaFacade;
    private final ArquivoFacade arquivoFacade;
    private final ArtigoFacade artigoFacade;

    /**
     * O mesmo ObjectMapper que o Spring ja usa para ler e escrever JSON nas
     * requisicoes, injetado em vez de criado com `new`: nao pode haver duas
     * configuracoes de JSON diferentes no mesmo processo. So ConteudoRico e
     * ConteudoArtigoFinal o usam.
     */
    private final ObjectMapper objectMapper;

    private final VerificacaoVinculoProfessorAluno verificacaoVinculo;
    private final IdentidadeFacade identidadeFacade;
    private final ApplicationEventPublisher eventPublisher;

    public SubmissaoService(
            SubmissaoRepository submissaoRepository,
            ArquivoDaSubmissaoRepository arquivoDaSubmissaoRepository,
            JornadaFacade jornadaFacade,
            ArquivoFacade arquivoFacade,
            ArtigoFacade artigoFacade,
            ObjectMapper objectMapper,
            VerificacaoVinculoProfessorAluno verificacaoVinculo,
            IdentidadeFacade identidadeFacade,
            ApplicationEventPublisher eventPublisher) {
        this.submissaoRepository = submissaoRepository;
        this.arquivoDaSubmissaoRepository = arquivoDaSubmissaoRepository;
        this.jornadaFacade = jornadaFacade;
        this.arquivoFacade = arquivoFacade;
        this.artigoFacade = artigoFacade;
        this.objectMapper = objectMapper;
        this.verificacaoVinculo = verificacaoVinculo;
        this.identidadeFacade = identidadeFacade;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Registra uma nova tentativa de producao ESCRITA do aluno para uma etapa. Chama
     * JornadaFacade.registrarEnvio ao final, DENTRO desta mesma transacao (propagacao
     * REQUIRED, padrao do Spring) — a Submissao e o novo estado EM_ANALISE da etapa
     * commitam juntos, ou nenhum dos dois commita.
     *
     * Corrida de concorrencia (dois envios simultaneos calculando o mesmo
     * numeroVersao): a UNIQUE(jornada_id, etapa_id, numero_versao) da migration faz a
     * segunda transacao falhar na constraint em vez de corromper a ordenacao. Esse
     * erro nao e tratado/reenviado automaticamente ainda — fica para quando o
     * controller existir (ver plano da fatia).
     */
    @Transactional
    public SubmissaoDTO registrarSubmissao(UUID jornadaId, UUID etapaId, UUID alunoId, String conteudo) {
        EtapaDTO etapa = buscarEtapa(etapaId);

        int proximaVersao = calcularProximaVersao(jornadaId, etapaId);
        Submissao submissao =
                montarSubmissaoDeTexto(etapa, jornadaId, etapaId, alunoId, conteudo, proximaVersao);
        submissaoRepository.save(submissao);

        jornadaFacade.registrarEnvio(jornadaId, etapaId);
        publicarRegistro(submissao, etapa);

        return SubmissaoDTO.de(submissao);
    }

    /**
     * Registra uma nova tentativa cuja producao sao ARQUIVOS (os PDFs de artigos de
     * referencia da Fase 2). RF20.
     *
     * Os arquivos ja foram gravados antes, um por requisicao, e chegam aqui so como
     * ids. A submissao e as linhas de ArquivoDaSubmissao sao salvas na mesma transacao
     * que leva a etapa para EM_ANALISE — as tres coisas commitam juntas ou nenhuma.
     *
     * Vale para arquivos tudo o que vale para texto: nova tentativa e sempre uma nova
     * versao (regra 1), e reenviar uma etapa ja APROVADA a devolve para EM_ANALISE
     * (regra 3) — quem faz isso e o mesmo jornadaFacade.registrarEnvio do metodo acima.
     */
    @Transactional
    public SubmissaoDTO registrarSubmissaoDeArquivos(
            UUID jornadaId, UUID etapaId, UUID alunoId, List<UUID> arquivoIds) {

        EtapaDTO etapa = buscarEtapa(etapaId);
        exigirTipoDeProducao(etapa, TIPO_ARQUIVOS);

        List<ArquivoDTO> arquivos = validarArquivos(etapa, arquivoIds, alunoId);

        int proximaVersao = calcularProximaVersao(jornadaId, etapaId);
        Submissao submissao = Submissao.deArquivos(jornadaId, etapaId, proximaVersao, alunoId);
        submissaoRepository.save(submissao);

        int ordem = 1;
        for (ArquivoDTO arquivo : arquivos) {
            arquivoDaSubmissaoRepository.save(new ArquivoDaSubmissao(submissao.getId(), arquivo.id(), ordem));
            ordem = ordem + 1;
        }

        jornadaFacade.registrarEnvio(jornadaId, etapaId);
        publicarRegistro(submissao, etapa);

        return SubmissaoDTO.de(submissao, arquivos);
    }

    /** Regra 5: historico completo sempre consultavel. Mais recente primeiro. */
    @Transactional(readOnly = true)
    public List<SubmissaoDTO> listarHistorico(UUID jornadaId, UUID etapaId) {
        List<Submissao> submissoes =
                submissaoRepository.findByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId);
        List<SubmissaoDTO> dtos = new ArrayList<>();
        for (Submissao submissao : submissoes) {
            dtos.add(SubmissaoDTO.de(submissao, listarArquivosDe(submissao)));
        }
        return dtos;
    }

    /** Usado pela SubmissaoFacade. */
    @Transactional(readOnly = true)
    public Optional<SubmissaoDTO> buscarPorIdSeExistir(UUID submissaoId) {
        Optional<Submissao> submissao = submissaoRepository.findById(submissaoId);
        if (submissao.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(SubmissaoDTO.de(submissao.get(), listarArquivosDe(submissao.get())));
    }

    /**
     * Regra 4 — "valor do momento" de uma etapa: o conteudo da submissao mais recente
     * APROVADA; se nenhuma foi aprovada ainda, o da mais recente enviada.
     *
     * Este e o UNICO lugar onde essa decisao de dois passos existe. Nenhum controller,
     * nenhuma outra service e nenhuma tela pode recalcular isso — quem precisar do
     * valor atual de uma etapa chama aqui. Vale igual para os dois formatos: numa etapa
     * de arquivos, o "valor do momento" e o conjunto de PDFs daquela submissao.
     */
    @Transactional(readOnly = true)
    public Optional<SubmissaoDTO> valorDoMomento(UUID jornadaId, UUID etapaId) {
        List<Submissao> aprovadas = submissaoRepository.buscarComDecisaoMaisRecentesPrimeiro(
                jornadaId, etapaId, Decisao.APROVADO, Limit.of(1));
        if (!aprovadas.isEmpty()) {
            Submissao aprovada = aprovadas.get(0);
            return Optional.of(SubmissaoDTO.de(aprovada, listarArquivosDe(aprovada)));
        }
        Optional<Submissao> maisRecente =
                submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId);
        if (maisRecente.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(SubmissaoDTO.de(maisRecente.get(), listarArquivosDe(maisRecente.get())));
    }

    /**
     * As secoes de um conteudo ARTIGO_FINAL, para o modulo artigo, pela SubmissaoFacade.
     * O artigo recebe DTO e nunca le o JSON sozinho: so ConteudoArtigoFinal entende essa
     * forma (mesmo raciocinio do ADR-001 §7 para o Delta).
     */
    public List<SecaoDoArtigoFinalDTO> lerSecoesDoArtigoFinal(String conteudo) {
        List<SecaoDoArtigoFinalDTO> dtos = new ArrayList<>();
        for (SecaoDoArtigoFinal secao : ConteudoArtigoFinal.ler(conteudo, objectMapper)) {
            dtos.add(new SecaoDoArtigoFinalDTO(
                    secao.chave(), secao.etapaOrigemId(), secao.formato().name(), secao.conteudo()));
        }
        return dtos;
    }

    /**
     * A versao mais recente enviada, aprovada ou nao. NAO e o valor do momento (regra 4):
     * serve a quem precisa continuar de onde o aluno parou, como o rascunho da edicao
     * final do artigo, que parte sempre da ultima versao enviada (ADR-014).
     */
    @Transactional(readOnly = true)
    public Optional<SubmissaoDTO> maisRecente(UUID jornadaId, UUID etapaId) {
        Optional<Submissao> submissao =
                submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId);
        if (submissao.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(SubmissaoDTO.de(submissao.get(), listarArquivosDe(submissao.get())));
    }

    /** Metadados dos PDFs de uma submissao, na ordem em que o aluno os enviou. */
    @Transactional(readOnly = true)
    public List<ArquivoDTO> listarArquivosDe(Submissao submissao) {
        if (submissao.getFormato() != FormatoConteudo.ARQUIVOS) {
            return List.of();
        }

        List<ArquivoDaSubmissao> vinculos =
                arquivoDaSubmissaoRepository.findBySubmissaoIdOrderByOrdem(submissao.getId());

        List<ArquivoDTO> arquivos = new ArrayList<>();
        for (ArquivoDaSubmissao vinculo : vinculos) {
            Optional<ArquivoDTO> metadado = arquivoFacade.obterMetadado(vinculo.getArquivoId());
            // Ausente nao deveria acontecer: producao de aluno nao pode ser excluida
            // (Arquivo.podeSerExcluido). Se acontecer, o historico continua listando as
            // demais em vez de derrubar a tela inteira.
            if (metadado.isPresent()) {
                arquivos.add(metadado.get());
            }
        }
        return arquivos;
    }

    /**
     * Decide como o texto enviado deve ser lido, a partir do tipo configurado na etapa.
     *
     * Os dois formatos de texto entram pelo mesmo endpoint porque para o aluno e a
     * mesma acao — escrever e entregar. O que muda e o que ha dentro da string: em
     * TEXTO_CURTO ela E o texto; em TEXTO_RICO ela e um Delta do Quill, e ai o limite
     * de tamanho da etapa precisa valer sobre o texto extraido dele, nunca sobre o
     * JSON (ver o Javadoc de Submissao.deTextoRico).
     */
    private Submissao montarSubmissaoDeTexto(
            EtapaDTO etapa,
            UUID jornadaId,
            UUID etapaId,
            UUID alunoId,
            String conteudo,
            int proximaVersao) {

        if (TIPO_TEXTO_CURTO.equals(etapa.tipoProducao())) {
            validarTamanho(etapa, conteudo.trim().length());
            return Submissao.deTextoCurto(jornadaId, etapaId, proximaVersao, conteudo, alunoId);
        }

        if (TIPO_TEXTO_RICO.equals(etapa.tipoProducao())) {
            ConteudoRico.validar(conteudo, objectMapper);
            artigoFacade.validarReferencias(alunoId, ConteudoRico.extrairReferencias(conteudo, objectMapper));
            String textoSimples = ConteudoRico.extrairTextoSimples(conteudo, objectMapper);
            validarTamanho(etapa, textoSimples.trim().length());
            return Submissao.deTextoRico(
                    jornadaId, etapaId, proximaVersao, conteudo, textoSimples.length(), alunoId);
        }

        if (TIPO_ARTIGO_FINAL.equals(etapa.tipoProducao())) {
            int tamanhoTotal = validarSecoesDoArtigoFinal(conteudo, alunoId);
            return Submissao.deArtigoFinal(jornadaId, etapaId, proximaVersao, conteudo, tamanhoTotal, alunoId);
        }

        throw new ConteudoInvalidoException(
                "Esta etapa espera producao do tipo " + etapa.tipoProducao() + ".");
    }

    /**
     * Valida cada secao do artigo final contra a etapa de onde ela veio, e devolve a
     * soma do texto de todas, que vira o tamanho da submissao.
     *
     * Os limites de tamanho sao os da etapa de ORIGEM: a Introducao do artigo final
     * respeita o minimo e o maximo da etapa Introducao. A etapa de edicao final nao tem
     * limite proprio (V47).
     *
     * Quais secoes o artigo precisa ter nao e checado aqui: quem monta o rascunho com
     * todas elas e o modulo artigo, e o professor ve o artigo inteiro ao avaliar.
     */
    private int validarSecoesDoArtigoFinal(String conteudo, UUID alunoId) {
        List<SecaoDoArtigoFinal> secoes = ConteudoArtigoFinal.ler(conteudo, objectMapper);
        int tamanhoTotal = 0;
        for (SecaoDoArtigoFinal secao : secoes) {
            tamanhoTotal = tamanhoTotal + validarSecaoDoArtigoFinal(secao, alunoId);
        }
        return tamanhoTotal;
    }

    private int validarSecaoDoArtigoFinal(SecaoDoArtigoFinal secao, UUID alunoId) {
        EtapaDTO origem = jornadaFacade.obterEtapa(secao.etapaOrigemId())
                .orElseThrow(() -> new ConteudoInvalidoException(
                        "A secao '" + secao.chave() + "' aponta para uma etapa que nao existe."));
        boolean origemEhTexto =
                TIPO_TEXTO_CURTO.equals(origem.tipoProducao()) || TIPO_TEXTO_RICO.equals(origem.tipoProducao());
        if (!origemEhTexto) {
            throw new ConteudoInvalidoException(
                    "A secao '" + secao.chave() + "' precisa vir de uma etapa de escrita.");
        }

        int tamanho;
        if (secao.formato() == FormatoConteudo.TEXTO_RICO) {
            ConteudoRico.validar(secao.conteudo(), objectMapper);
            artigoFacade.validarReferencias(
                    alunoId, ConteudoRico.extrairReferencias(secao.conteudo(), objectMapper));
            tamanho = ConteudoRico.extrairTextoSimples(secao.conteudo(), objectMapper).trim().length();
        } else {
            tamanho = secao.conteudo().trim().length();
        }
        validarTamanhoDaSecao(origem, tamanho);
        return tamanho;
    }

    private void validarTamanhoDaSecao(EtapaDTO origem, int tamanho) {
        if (origem.tamanhoMinimo() != null && tamanho < origem.tamanhoMinimo()) {
            throw new ConteudoInvalidoException("A secao " + origem.nome() + " esta abaixo do minimo de "
                    + origem.tamanhoMinimo() + " caracteres.");
        }
        if (origem.tamanhoMaximo() != null && tamanho > origem.tamanhoMaximo()) {
            throw new ConteudoInvalidoException("A secao " + origem.nome() + " esta acima do maximo de "
                    + origem.tamanhoMaximo() + " caracteres.");
        }
    }

    /**
     * Avisa quem quiser reagir a uma entrega nova (hoje, notificacao avisa o professor,
     * RF80). O evento so chega aos ouvintes depois do commit (@TransactionalEventListener):
     * se esta transacao falhar, ninguem e avisado de uma entrega que nao existe.
     *
     * Professor e nome do aluno vao resolvidos no evento, e nao consultados por quem
     * escuta: assim notificacao continua so escutando eventos (ADR-010).
     */
    private void publicarRegistro(Submissao submissao, EtapaDTO etapa) {
        UUID alunoId = submissao.getEnviadaPor();
        UUID professorId = verificacaoVinculo.professorQueAvalia(alunoId).orElse(null);
        String alunoNome = identidadeFacade.obterUsuario(alunoId).map(UsuarioDTO::nomeCompleto).orElse("Aluno");

        eventPublisher.publishEvent(new SubmissaoRegistradaEvent(
                submissao.getId(),
                alunoId,
                alunoNome,
                professorId,
                submissao.getEtapaId(),
                etapa.nome(),
                submissao.getNumeroVersao(),
                submissao.getEnviadaEm()));
    }

    private EtapaDTO buscarEtapa(UUID etapaId) {
        return jornadaFacade.obterEtapa(etapaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Etapa nao encontrada."));
    }

    private void exigirTipoDeProducao(EtapaDTO etapa, String tipoEsperado) {
        if (!tipoEsperado.equals(etapa.tipoProducao())) {
            throw new ConteudoInvalidoException(
                    "Esta etapa espera producao do tipo " + etapa.tipoProducao() + ".");
        }
    }

    private void validarTamanho(EtapaDTO etapa, int tamanho) {
        if (etapa.tamanhoMinimo() != null && tamanho < etapa.tamanhoMinimo()) {
            throw new ConteudoInvalidoException(
                    "Conteudo abaixo do tamanho minimo de " + etapa.tamanhoMinimo() + " caracteres.");
        }
        if (etapa.tamanhoMaximo() != null && tamanho > etapa.tamanhoMaximo()) {
            throw new ConteudoInvalidoException(
                    "Conteudo acima do tamanho maximo de " + etapa.tamanhoMaximo() + " caracteres.");
        }
    }

    /**
     * Devolve os metadados na mesma ordem em que os ids chegaram, ja validados.
     *
     * ATENCAO ao significado de tamanhoMinimo/tamanhoMaximo aqui: numa etapa do tipo
     * ARQUIVOS eles contam ARQUIVOS, nao caracteres. E o mesmo par de colunas de
     * jrn_etapa reaproveitado — a Fase 2 pede de 3 a 5 PDFs (RF20, JC0079), cadastrados
     * como tamanhoMinimo = 3 e tamanhoMaximo = 5 no SeedCatalogoLocal.
     */
    private List<ArquivoDTO> validarArquivos(EtapaDTO etapa, List<UUID> arquivoIds, UUID alunoId) {
        if (arquivoIds == null || arquivoIds.isEmpty()) {
            throw new ConteudoInvalidoException("Envie ao menos um arquivo.");
        }

        Set<UUID> semRepetidos = new HashSet<>(arquivoIds);
        if (semRepetidos.size() != arquivoIds.size()) {
            throw new ConteudoInvalidoException("O mesmo arquivo foi enviado mais de uma vez.");
        }

        int quantidade = arquivoIds.size();
        if (etapa.tamanhoMinimo() != null && quantidade < etapa.tamanhoMinimo()) {
            throw new ConteudoInvalidoException(
                    "Esta etapa exige ao menos " + etapa.tamanhoMinimo() + " arquivos.");
        }
        if (etapa.tamanhoMaximo() != null && quantidade > etapa.tamanhoMaximo()) {
            throw new ConteudoInvalidoException(
                    "Esta etapa aceita no maximo " + etapa.tamanhoMaximo() + " arquivos.");
        }

        List<ArquivoDTO> arquivos = new ArrayList<>();
        for (UUID arquivoId : arquivoIds) {
            arquivos.add(validarUmArquivo(arquivoId, alunoId));
        }
        return arquivos;
    }

    private ArquivoDTO validarUmArquivo(UUID arquivoId, UUID alunoId) {
        ArquivoDTO arquivo = arquivoFacade.obterMetadado(arquivoId)
                .orElseThrow(() -> new ConteudoInvalidoException("Arquivo nao encontrado: " + arquivoId));

        // Sem esta checagem, um aluno anexaria o PDF de outro a propria submissao so
        // adivinhando o UUID, e passaria a ve-lo pelo historico da etapa dele (regra 6).
        if (!arquivo.enviadoPor().equals(alunoId)) {
            throw new ConteudoInvalidoException("Um dos arquivos nao foi enviado por voce.");
        }

        if (!TIPO_CONTEUDO_PDF.equals(arquivo.tipoConteudo())) {
            throw new ConteudoInvalidoException(
                    "\"" + arquivo.nomeOriginal() + "\" nao e um PDF. Envie apenas arquivos PDF.");
        }

        return arquivo;
    }

    private int calcularProximaVersao(UUID jornadaId, UUID etapaId) {
        Optional<Submissao> ultimaSubmissao =
                submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId);
        if (ultimaSubmissao.isPresent()) {
            return ultimaSubmissao.get().getNumeroVersao() + 1;
        }
        return 1;
    }
}
