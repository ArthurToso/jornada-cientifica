package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.jornada.aplicacao.CatalogoDeFasesService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * O unico endpoint publico do modulo jornada.
 *
 * Fica num controller proprio, e fora de /api/jornada, para nao se confundir com os
 * endpoints do aluno, que exigem token. A liberacao sem login mora em SecurityConfig
 * (so para GET nesta rota); sem ela, o filtro do Spring Security responderia 401 antes
 * de a requisicao chegar aqui.
 */
@RestController
public class ApresentacaoDeFasesController {

    private final CatalogoDeFasesService catalogoDeFasesService;

    public ApresentacaoDeFasesController(CatalogoDeFasesService catalogoDeFasesService) {
        this.catalogoDeFasesService = catalogoDeFasesService;
    }

    /**
     * As fases em ordem, com os nomes das etapas, para o painel da tela de cadastro.
     * Os nomes vem do banco, como o resto do conteudo das fases (RNF14). RF01.
     */
    @GetMapping("/api/fases/apresentacao")
    public List<FaseApresentadaDTO> listarFases() {
        return catalogoDeFasesService.listarParaApresentacao();
    }
}
