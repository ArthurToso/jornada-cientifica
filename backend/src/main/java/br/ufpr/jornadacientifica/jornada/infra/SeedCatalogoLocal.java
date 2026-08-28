package br.ufpr.jornadacientifica.jornada.infra;

import br.ufpr.jornadacientifica.jornada.dominio.Etapa;
import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import br.ufpr.jornadacientifica.jornada.dominio.TipoProducao;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Cria a Fase 1 ("Aprendiz de Titulo") e sua unica etapa no perfil local, se ainda nao
 * existirem. So a Fase 1 e semeada esta semana — as fases 2 a 5 nao tem conteudo
 * definido ainda, mas o schema ja comporta quando forem cadastradas.
 */
@Component
@Profile("local")
public class SeedCatalogoLocal implements ApplicationRunner {

    private final FaseRepository faseRepository;
    private final EtapaRepository etapaRepository;

    public SeedCatalogoLocal(FaseRepository faseRepository, EtapaRepository etapaRepository) {
        this.faseRepository = faseRepository;
        this.etapaRepository = etapaRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        Fase fase1 = faseRepository.findByOrdem(1).orElseGet(this::criarFase1);
        criarEtapaTituloSeNaoExistir(fase1);
    }

    private Fase criarFase1() {
        Fase fase = new Fase(
                1,
                "Aprendiz de Titulo",
                "Primeira fase da jornada: o aluno aprende a formular um titulo claro "
                        + "e especifico para o artigo cientifico.",
                30,
                50);
        return faseRepository.save(fase);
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
                "Titulo do Artigo",
                "Escreva o titulo do seu artigo cientifico.",
                "Seja especifico: evite titulos genericos ou vagos demais.",
                TipoProducao.TEXTO_CURTO,
                10,
                200,
                20);
        etapaRepository.save(etapa);
    }
}
