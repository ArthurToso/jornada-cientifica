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
 *
 * O XP segue o criterio da JC0090 (ADR-015):
 * - etapa = 20 + esforco minimo (texto: +1 a cada 50 caracteres do minimo; PDFs: +10 por
 *   PDF minimo; edicao final: +10 por secao do artigo, que sao 8);
 * - bonus da fase = 50 x numero da fase.
 * Banco semeado com os valores antigos e corrigido pela V49, porque este seed so insere.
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
                50);    // 50 x 1
        criarEtapaTituloSeNaoExistir(fase1);

        Fase fase2 = criarFaseSeNaoExistir(
                2,
                "Especialista em Introdução e Fundamentação Teórica",
                "Levantamento de artigos relacionados, escrita da Introdução e da "
                        + "Fundamentação Teórica.",
                180,
                100);   // 50 x 2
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
                50);    // 20 + 1500/50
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
                60);    // 20 + 2000/50
        Fase fase3 = criarFaseSeNaoExistir(
                3,
                "Arquiteto de Metodologia",
                "Descrição do método de pesquisa adotado no trabalho.",
                120,
                150);   // 50 x 3
        criarEtapaMetodologiaSeNaoExistir(fase3);
        Fase fase4 = criarFaseSeNaoExistir(
                4,
                "Mestre de Resultados",
                "Escrita da seção de Resultados do artigo.",
                150,
                200);   // 50 x 4
        criarEtapaResultadosSeNaoExistir(fase4);
        // A descricao mudou em 21/09/2026; banco ja semeado com a antiga e corrigido pela
        // V19, porque este seed so insere. O nome mudou em 28/11/2026, sem o jogo
        // (ADR-017); banco ja semeado corrigido pela V51.
        Fase fase5 = criarFaseSeNaoExistir(
                5,
                "O Criador de Artigos",
                "Escrita do Resumo e da Conclusão, e edição final do artigo completo, exportado em LaTeX.",
                300,
                250);   // 50 x 5
        criarEtapasResumoEConclusaoSeNaoExistirem(fase5);
    }

    private Fase criarFaseSeNaoExistir(
            int ordem, String nome, String descricao, int tempoEstimadoMinutos, int xpConclusao) {
        return faseRepository.findByOrdem(ordem).orElseGet(() ->
                faseRepository.save(new Fase(ordem, nome, descricao, tempoEstimadoMinutos, xpConclusao)));
    }

    /**
     * Etapa 1 da Fase 2: os PDFs de artigos relacionados. RF88.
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
                50);    // 20 + 10 x 3 PDFs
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
     * ATENCAO: as dicas ficam nulas de proposito ("a definir"): com dicas nulas a tela
     * nao mostra o bloco, em vez de mostrar um texto que ninguem aprovou.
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
                50);    // 20 + 1500/50
    }

    /**
     * Etapa unica da Fase 4, definida na reuniao de orientacao de 21/09/2026: a secao de
     * Resultados, no mesmo editor rico da Fase 2, de 1.500 a 10.000 caracteres. JC0038.
     *
     * Dicas nulas ("a definir"), como na Metodologia.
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
                50);    // 20 + 1500/50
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
     * Dicas nulas ("a definir"), como nas fases 3 e 4.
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
                30);    // 20 + 500/50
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
                40);    // 20 + 1000/50
        criarEtapaDeTextoCurtoSeNaoExistir(
                fase,
                3,
                "Palavras-chave",
                "Informe de três a seis palavras-chave que representam o tema do artigo.",
                "Separe os termos por vírgula e prefira expressões específicas do seu problema.",
                10,
                300,
                20);    // 20 + 10/50 (arredonda para baixo)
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
                100));  // 20 + 10 x 8 secoes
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
                20);    // 20 + 10/50 (arredonda para baixo)
        etapaRepository.save(etapa);
    }
}
