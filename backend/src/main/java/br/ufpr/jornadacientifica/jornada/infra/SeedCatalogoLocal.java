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
 * semeadas porque a trilha (GET /api/jornada) mostra todas — toda fase ja tem etapa
 * cadastrada.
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

        Fase fase2 = criarFaseSeNaoExistir(
                2,
                "Especialista em Introdução e Fundamentação Teórica",
                "Levantamento de artigos relacionados, escrita da Introdução e da "
                        + "Fundamentação Teórica.",
                180,
                120);
        criarEtapaArtigosDeReferenciaSeNaoExistir(fase2);
        criarEtapaDeTextoRicoSeNaoExistir(
                fase2,
                2,
                "Introdução",
                "Escreva a Introdução do seu artigo: contextualize o tema, delimite o "
                        + "problema e enuncie o objetivo do trabalho.",
                "Comece pelo contexto amplo e feche no seu problema específico. O último "
                        + "parágrafo deve dizer, com todas as letras, qual é o objetivo.",
                1500,
                6000,
                60);
        criarEtapaDeTextoRicoSeNaoExistir(
                fase2,
                3,
                "Fundamentação Teórica",
                "Apresente os conceitos e os trabalhos relacionados que sustentam a sua "
                        + "pesquisa, apoiando-se nos artigos que você enviou.",
                "Organize por tema, e não por artigo. Cada parágrafo deve conectar o que "
                        + "você leu ao que você vai fazer.",
                2000,
                12000,
                60);
        Fase fase3 = criarFaseSeNaoExistir(
                3,
                "Arquiteto de Metodologia",
                "Descrição do método de pesquisa adotado no trabalho.",
                120,
                100);
        criarEtapaMetodologiaSeNaoExistir(fase3);
        Fase fase4 = criarFaseSeNaoExistir(
                4,
                "Mestre de Resultados",
                "Escrita da seção de Resultados do artigo.",
                150,
                150);
        criarEtapaResultadosSeNaoExistir(fase4);
        // A descricao mudou em 21/09/2026; banco ja semeado com a antiga e corrigido pela
        // V19, porque este seed so insere.
        Fase fase5 = criarFaseSeNaoExistir(
                5,
                "Boss Fight: O Criador de Artigos",
                "Escrita do Resumo e da Conclusão, e edição final do artigo completo, exportado em LaTeX.",
                300,
                200);
        criarEtapasResumoEConclusaoSeNaoExistirem(fase5);
    }

    private Fase criarFaseSeNaoExistir(
            int ordem, String nome, String descricao, int tempoEstimadoMinutos, int xpConclusao) {
        return faseRepository.findByOrdem(ordem).orElseGet(() ->
                faseRepository.save(new Fase(ordem, nome, descricao, tempoEstimadoMinutos, xpConclusao)));
    }

    /**
     * Etapa 1 da Fase 2: os PDFs de artigos relacionados. RF20.
     *
     * ATENCAO ao significado dos dois numeros no fim: numa etapa do tipo ARQUIVOS,
     * tamanhoMinimo e tamanhoMaximo contam ARQUIVOS, e nao caracteres. Sao as mesmas
     * colunas de jrn_etapa reaproveitadas — "de 3 a 5 PDFs" (reuniao de orientacao de
     * 21/09/2026, JC0079) fica cadastrado como minimo 3 e maximo 5. Quem le esses campos
     * com esse sentido e
     * SubmissaoService.validarArquivos.
     */
    private void criarEtapaArtigosDeReferenciaSeNaoExistir(Fase fase) {
        if (jaTemEtapaNaOrdem(fase, 1)) {
            return;
        }
        Etapa etapa = new Etapa(
                fase.getId(),
                1,
                "Artigos de Referência",
                "Envie de 3 a 5 artigos científicos em PDF que servirão de base "
                        + "para a sua Introdução e Fundamentação Teórica.",
                "Prefira artigos publicados em periódicos ou conferências, dos últimos "
                        + "cinco anos, e que tratem do mesmo problema que o seu.",
                TipoProducao.ARQUIVOS,
                3,
                5,
                40);
        etapaRepository.save(etapa);
    }

    /**
     * Etapas de escrita longa da Fase 2. RF21.
     *
     * Aqui tamanhoMinimo e tamanhoMaximo voltam a contar CARACTERES — mas os do texto
     * que o aluno escreveu, nao os do Delta que o carrega. Quem faz essa distincao e
     * SubmissaoService.montarSubmissaoDeTexto, com ConteudoRico.extrairTextoSimples.
     */
    private void criarEtapaDeTextoRicoSeNaoExistir(
            Fase fase,
            int ordem,
            String nome,
            String enunciado,
            String dicas,
            int minimoCaracteres,
            int maximoCaracteres,
            int xpConclusao) {
        if (jaTemEtapaNaOrdem(fase, ordem)) {
            return;
        }
        Etapa etapa = new Etapa(
                fase.getId(),
                ordem,
                nome,
                enunciado,
                dicas,
                TipoProducao.TEXTO_RICO,
                minimoCaracteres,
                maximoCaracteres,
                xpConclusao);
        etapaRepository.save(etapa);
    }

    /**
     * Etapa unica da Fase 3, definida na reuniao de orientacao de 21/09/2026: a secao de
     * Metodologia, no mesmo editor rico da Fase 2, de 1.500 a 10.000 caracteres. JC0037.
     *
     * ATENCAO, dois valores provisorios:
     * - dicas ficam nulas de proposito ("a definir"): com dicas nulas a tela nao mostra
     *   o bloco, em vez de mostrar um texto que ninguem aprovou;
     * - o XP (60) copia o das etapas de texto rico da Fase 2 ate existir um criterio de
     *   calculo (JC0090, #127).
     */
    private void criarEtapaMetodologiaSeNaoExistir(Fase fase) {
        criarEtapaDeTextoRicoSeNaoExistir(
                fase,
                1,
                "Metodologia",
                "Escreva a Metodologia do seu artigo: descreva o tipo de pesquisa, os "
                        + "participantes ou o material analisado, os instrumentos e os "
                        + "procedimentos, com detalhe suficiente para que outra pessoa "
                        + "consiga repetir o estudo.",
                null,
                1500,
                10000,
                60);
    }

    /**
     * Etapa unica da Fase 4, definida na reuniao de orientacao de 21/09/2026: a secao de
     * Resultados, no mesmo editor rico da Fase 2, de 1.500 a 10.000 caracteres. JC0038.
     *
     * Mesmos dois valores provisorios da Metodologia: dicas nulas ("a definir") e XP 60
     * ate o criterio de calculo da JC0090 (#127).
     */
    private void criarEtapaResultadosSeNaoExistir(Fase fase) {
        criarEtapaDeTextoRicoSeNaoExistir(
                fase,
                1,
                "Resultados",
                "Escreva os Resultados do seu artigo: apresente o que a pesquisa "
                        + "encontrou, na ordem dos objetivos, com os dados que sustentam "
                        + "cada achado, sem ainda interpretá-los à luz da literatura.",
                null,
                1500,
                10000,
                60);
    }

    /**
     * Etapas 1 e 2 da Fase 5, definidas na reuniao de orientacao de 21/09/2026: Resumo
     * (500 a 1.500 caracteres) e Conclusao (1.000 a 6.000), no mesmo editor rico da Fase 2.
     * JC0039, RF85.
     *
     * Depois vem as Palavras-chave (V37) e, por ultimo, a edicao final do artigo
     * (V38): o artigo inteiro, uma secao por etapa de origem. ARTIGO_FINAL desde a V47
     * e sem limite de tamanho na etapa, porque o limite vale por secao, com o da etapa
     * de origem (JC0066, ADR-014).
     *
     * Mesmos provisorios das fases 3 e 4: dicas nulas ("a definir") e XP 60 ate o criterio
     * de calculo da JC0090 (#127).
     */
    private void criarEtapasResumoEConclusaoSeNaoExistirem(Fase fase) {
        criarEtapaDeTextoRicoSeNaoExistir(
                fase,
                1,
                "Resumo",
                "Escreva o Resumo do seu artigo: em um único parágrafo, apresente o "
                        + "objetivo, o método, os principais resultados e a conclusão do "
                        + "trabalho.",
                null,
                500,
                1500,
                60);
        criarEtapaDeTextoRicoSeNaoExistir(
                fase,
                2,
                "Conclusão",
                "Escreva a Conclusão do seu artigo: retome o objetivo, diga o que os "
                        + "resultados permitem afirmar, reconheça as limitações e indique "
                        + "trabalhos futuros.",
                null,
                1000,
                6000,
                60);
        criarEtapaDeTextoCurtoSeNaoExistir(
                fase,
                3,
                "Palavras-chave",
                "Informe de três a seis palavras-chave que representam o tema do artigo.",
                "Separe os termos por vírgula e prefira expressões específicas do seu problema.",
                10,
                300,
                20);
        criarEtapaEdicaoFinalSeNaoExistir(fase);
    }

    private void criarEtapaEdicaoFinalSeNaoExistir(Fase fase) {
        if (jaTemEtapaNaOrdem(fase, 4)) {
            return;
        }
        etapaRepository.save(new Etapa(
                fase.getId(),
                4,
                "Edição final do artigo",
                "Revise o artigo completo, incorporando as seções aprovadas e os ajustes orientados pelo professor.",
                "Confira título, resumo, palavras-chave, seções, figuras, referências e formatação antes de enviar.",
                TipoProducao.ARTIGO_FINAL,
                null,
                null,
                80));
    }

    private void criarEtapaDeTextoCurtoSeNaoExistir(
            Fase fase,
            int ordem,
            String nome,
            String enunciado,
            String dicas,
            int minimoCaracteres,
            int maximoCaracteres,
            int xpConclusao) {
        if (jaTemEtapaNaOrdem(fase, ordem)) {
            return;
        }
        etapaRepository.save(new Etapa(
                fase.getId(), ordem, nome, enunciado, dicas, TipoProducao.TEXTO_CURTO,
                minimoCaracteres, maximoCaracteres, xpConclusao));
    }

    private boolean jaTemEtapaNaOrdem(Fase fase, int ordem) {
        List<Etapa> etapasDaFase = etapaRepository.findByFaseIdOrderByOrdem(fase.getId());
        for (Etapa etapaExistente : etapasDaFase) {
            if (etapaExistente.getOrdem() == ordem) {
                return true;
            }
        }
        return false;
    }

    /**
     * Etapa unica da Fase 1: o titulo do artigo. RF20, RF21, RF22.
     *
     * ATENCAO: o texto das dicas e uma redacao provisoria, escrita para a etapa nao
     * nascer sem conteudo agora que a tela exibe o bloco (RF22). Nao veio do material
     * da professora — trocar quando o texto oficial chegar.
     *
     * TEXTO_RICO desde a V41: o titulo usa o editor rico, com a barra reduzida do
     * frontend (negrito, italico, sub/sobrescrito). Banco ja semeado e corrigido pela
     * V41, porque este seed so insere.
     */
    private void criarEtapaTituloSeNaoExistir(Fase fase) {
        if (jaTemEtapaNaOrdem(fase, 1)) {
            return;
        }
        Etapa etapa = new Etapa(
                fase.getId(),
                1,
                "Título do Artigo",
                "Escreva o título do seu artigo científico.",
                "Diga o que foi feito, com o que e em que contexto. Prefira termos que "
                        + "alguém usaria para procurar o seu trabalho, evite abreviações "
                        + "e promessas que o artigo não cumpre, e leia em voz alta: se "
                        + "precisar de fôlego, ainda está comprido.",
                TipoProducao.TEXTO_RICO,
                10,
                200,
                20);
        etapaRepository.save(etapa);
    }
}
