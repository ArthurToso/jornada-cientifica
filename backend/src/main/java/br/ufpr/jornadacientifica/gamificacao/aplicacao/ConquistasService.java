package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.gamificacao.api.ConquistasDTO;
import br.ufpr.jornadacientifica.gamificacao.api.EmblemaDTO;
import br.ufpr.jornadacientifica.gamificacao.api.NivelDTO;
import br.ufpr.jornadacientifica.gamificacao.api.ProgressoDeNivelDTO;
import br.ufpr.jornadacientifica.gamificacao.dominio.Emblema;
import br.ufpr.jornadacientifica.gamificacao.dominio.EmblemaConquistado;
import br.ufpr.jornadacientifica.gamificacao.dominio.Nivel;
import br.ufpr.jornadacientifica.gamificacao.dominio.Pontuacao;
import br.ufpr.jornadacientifica.gamificacao.dominio.TabelaDeNiveis;
import br.ufpr.jornadacientifica.gamificacao.infra.EmblemaConquistadoRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.EmblemaRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.NivelRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.PontuacaoRepository;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Monta a tela de conquistas do aluno. RF06, RF07, RF35.
 *
 * Usa a JornadaFacade so para traduzir alunoId em jornadaId — e a unica coisa que este
 * modulo precisa de {@code jornada} no caminho de leitura, e passa pela Facade publica,
 * como manda a secao 5 do CLAUDE.md. A seta continua apontando num sentido so:
 * gamificacao conhece jornada; jornada nao conhece gamificacao.
 */
@Service
public class ConquistasService {

    private final PontuacaoRepository pontuacaoRepository;
    private final NivelRepository nivelRepository;
    private final EmblemaRepository emblemaRepository;
    private final EmblemaConquistadoRepository emblemaConquistadoRepository;
    private final JornadaFacade jornadaFacade;
    private final BeneficiosDoAlunoService beneficiosDoAlunoService;

    public ConquistasService(
            PontuacaoRepository pontuacaoRepository,
            NivelRepository nivelRepository,
            EmblemaRepository emblemaRepository,
            EmblemaConquistadoRepository emblemaConquistadoRepository,
            JornadaFacade jornadaFacade,
            BeneficiosDoAlunoService beneficiosDoAlunoService) {
        this.pontuacaoRepository = pontuacaoRepository;
        this.nivelRepository = nivelRepository;
        this.emblemaRepository = emblemaRepository;
        this.emblemaConquistadoRepository = emblemaConquistadoRepository;
        this.jornadaFacade = jornadaFacade;
        this.beneficiosDoAlunoService = beneficiosDoAlunoService;
    }

    /**
     * XP, nivel, barra de progresso e emblemas obtidos e bloqueados. O aviso de subida
     * de nivel saiu daqui: desde a JC0086 ele vai para o sino (modulo notificacao).
     */
    @Transactional
    public ConquistasDTO obterConquistas(UUID alunoId) {
        JornadaDTO jornada = jornadaFacade.obterOuIniciarJornada(alunoId);
        List<Nivel> niveis = nivelRepository.findAllByOrderByNumero();
        TabelaDeNiveis tabelaDeNiveis = new TabelaDeNiveis(niveis);

        int xpTotal = xpTotalDaJornada(jornada.id());
        List<EmblemaDTO> emblemas = montarEmblemas(jornada.id());

        return new ConquistasDTO(
                jornada.id(),
                xpTotal,
                montarProgressoDeNivel(xpTotal, tabelaDeNiveis),
                montarEscada(niveis),
                emblemas,
                contarObtidos(emblemas),
                emblemas.size(),
                beneficiosDoAlunoService.listarConquistados(alunoId));
    }

    /** A escada de niveis como a tela desenha: numero, nome e limiar de cada degrau. */
    private List<NivelDTO> montarEscada(List<Nivel> niveis) {
        List<NivelDTO> escada = new ArrayList<>();
        for (Nivel nivel : niveis) {
            escada.add(new NivelDTO(nivel.getNumero(), nivel.getNome(), nivel.getXpMinimo()));
        }
        return escada;
    }

    /**
     * Um aluno que ainda nao teve nenhuma etapa aprovada nao tem linha em
     * gam_pontuacao — a linha nasce no primeiro credito. Ausencia significa zero XP.
     */
    private int xpTotalDaJornada(UUID jornadaId) {
        Optional<Pontuacao> pontuacao = pontuacaoRepository.findByJornadaId(jornadaId);
        if (pontuacao.isEmpty()) {
            return 0;
        }
        return pontuacao.get().getXpTotal();
    }

    /**
     * O nivel e derivado do XP na hora da leitura, e nao lido de gam_pontuacao.
     *
     * E de proposito: os limiares sao configuraveis em banco (RF08), e recalcular aqui
     * faz uma mudanca de limiar valer na proxima tela do aluno. Se a tela lesse a
     * coluna nivel_numero, alunos ficariam no nivel antigo ate ganharem XP de novo.
     */
    private ProgressoDeNivelDTO montarProgressoDeNivel(int xpTotal, TabelaDeNiveis tabelaDeNiveis) {
        Nivel nivelAtual = tabelaDeNiveis.nivelDe(xpTotal);
        Optional<Nivel> proximo = tabelaDeNiveis.proximoDepoisDe(nivelAtual.getNumero());

        if (proximo.isEmpty()) {
            return new ProgressoDeNivelDTO(
                    nivelAtual.getNumero(), nivelAtual.getNome(), nivelAtual.getXpMinimo(), null, null, 0, 100);
        }

        int xpDoDegrau = proximo.get().getXpMinimo() - nivelAtual.getXpMinimo();
        int xpJaAndado = xpTotal - nivelAtual.getXpMinimo();
        int xpFaltando = proximo.get().getXpMinimo() - xpTotal;

        return new ProgressoDeNivelDTO(
                nivelAtual.getNumero(),
                nivelAtual.getNome(),
                nivelAtual.getXpMinimo(),
                proximo.get().getXpMinimo(),
                proximo.get().getNome(),
                xpFaltando,
                percentual(xpJaAndado, xpDoDegrau));
    }

    /**
     * xpDoDegrau nunca e zero na pratica — a migration V11 exige xp_minimo UNIQUE,
     * entao dois niveis nao podem ter o mesmo limiar. A guarda existe porque a tabela
     * e editavel em banco e uma divisao por zero aqui derrubaria a tela do aluno.
     */
    private int percentual(int xpJaAndado, int xpDoDegrau) {
        if (xpDoDegrau <= 0) {
            return 100;
        }
        return (xpJaAndado * 100) / xpDoDegrau;
    }

    /**
     * O catalogo inteiro, com os obtidos marcados: a tela mostra tambem os bloqueados
     * (RF35), para o aluno ver o que ainda da para conquistar.
     */
    private List<EmblemaDTO> montarEmblemas(UUID jornadaId) {
        Map<UUID, Instant> conquistadoEmPorEmblema = new HashMap<>();
        for (EmblemaConquistado conquistado : emblemaConquistadoRepository.findByJornadaId(jornadaId)) {
            conquistadoEmPorEmblema.put(conquistado.getEmblemaId(), conquistado.getConquistadoEm());
        }

        List<EmblemaDTO> emblemas = new ArrayList<>();
        for (Emblema emblema : emblemaRepository.findAllByOrderByOrdemExibicao()) {
            Instant conquistadoEm = conquistadoEmPorEmblema.get(emblema.getId());
            emblemas.add(new EmblemaDTO(
                    emblema.getCodigo(),
                    emblema.getNome(),
                    emblema.getDescricao(),
                    emblema.getIcone(),
                    emblema.getCriterioFaseOrdem(),
                    conquistadoEm != null,
                    conquistadoEm));
        }
        return emblemas;
    }

    private int contarObtidos(List<EmblemaDTO> emblemas) {
        int obtidos = 0;
        for (EmblemaDTO emblema : emblemas) {
            if (emblema.obtido()) {
                obtidos++;
            }
        }
        return obtidos;
    }
}
