package br.ufpr.jornadacientifica.jornada.infra;

import br.ufpr.jornadacientifica.jornada.dominio.Etapa;
import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import br.ufpr.jornadacientifica.jornada.dominio.TipoProducao;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Cria o catalogo de fases no perfil local, se ainda nao existir. As 5 fases sao
 * semeadas porque a trilha (GET /api/jornada) mostra todas — mas so a Fase 1 tem
 * etapa cadastrada: o conteudo das fases 2 a 5 ainda nao foi definido.
 */
@Component
@Profile("local")
// Roda antes de qualquer seed de demonstracao, que conta com este catalogo.
@Order(2)
public class SeedCatalogoLocal implements ApplicationRunner {

    private final FaseRepository faseRepository;
    private final EtapaRepository etapaRepository;

    public SeedCatalogoLocal(FaseRepository faseRepository, EtapaRepository etapaRepository) {
        this.faseRepository = faseRepository;
        this.etapaRepository = etapaRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        Fase fase1 = criarFaseSeNaoExistir(
                1,
                "Aprendiz de Título",
                "Primeira fase da jornada: o aluno aprende a formular um título claro "
                        + "e específico para o artigo científico.",
                30,
                50);
        criarEtapaTituloSeNaoExistir(fase1);

        criarFaseSeNaoExistir(
                2,
                "Especialista em Introdução e Fundamentação Teórica",
                "Levantamento de artigos relacionados, escrita da Introdução e da "
                        + "Fundamentação Teórica.",
                180,
                120);
        criarFaseSeNaoExistir(
                3,
                "Mestre em Metodologia",
                "Descrição do método de pesquisa adotado no trabalho.",
                120,
                100);
        criarFaseSeNaoExistir(
                4,
                "Arquiteto de Teses",
                "Montagem da estrutura completa do artigo.",
                150,
                150);
        criarFaseSeNaoExistir(
                5,
                "Boss Fight: O Criador de Artigos",
                "Escrita do artigo final e exportação em LaTeX.",
                300,
                200);
    }

    private Fase criarFaseSeNaoExistir(
            int ordem, String nome, String descricao, int tempoEstimadoMinutos, int xpConclusao) {
        return faseRepository.findByOrdem(ordem).orElseGet(() ->
                faseRepository.save(new Fase(ordem, nome, descricao, tempoEstimadoMinutos, xpConclusao)));
    }

    private void criarEtapaTituloSeNaoExistir(Fase fase) {
        List<Etapa> etapasDaFase = etapaRepository.findByFaseIdOrderByOrdem(fase.getId());
        for (Etapa etapaExistente : etapasDaFase) {
            if (etapaExistente.getOrdem() == 1) {
                return;
            }
        }
        Etapa etapa = new Etapa(
                fase.getId(),
                1,
                "Título do Artigo",
                "Escreva o título do seu artigo científico.",
                "Seja específico: prefira o termo técnico da sua área ao termo coloquial, "
                + "e evite títulos genéricos ou longos demais.",
                TipoProducao.TEXTO_CURTO,
                10,
                200,
                20);
        etapaRepository.save(etapa);
    }
}
