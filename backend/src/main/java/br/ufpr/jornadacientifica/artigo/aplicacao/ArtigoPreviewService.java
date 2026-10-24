package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.artigo.api.ArtigoMontadoDTO;
import br.ufpr.jornadacientifica.artigo.api.ArtigoPreviewDTO;
import br.ufpr.jornadacientifica.artigo.api.FiguraDTO;
import br.ufpr.jornadacientifica.artigo.api.SecaoPreviewDTO;
import br.ufpr.jornadacientifica.artigo.dominio.Afiliacao;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.PerfilAcademicoDTO;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ArtigoPreviewService {
    private final JornadaFacade jornadaFacade;
    private final MontagemArtigoService montagem;
    private final IdentidadeFacade identidadeFacade;
    private final FiguraService figuraService;
    private final ReferenciaBibliograficaService referenciaService;
    private final ObjectMapper objectMapper;

    public ArtigoPreviewService(
            JornadaFacade jornadaFacade,
            MontagemArtigoService montagem,
            IdentidadeFacade identidadeFacade,
            FiguraService figuraService,
            ReferenciaBibliograficaService referenciaService,
            ObjectMapper objectMapper) {
        this.jornadaFacade = jornadaFacade;
        this.montagem = montagem;
        this.identidadeFacade = identidadeFacade;
        this.figuraService = figuraService;
        this.referenciaService = referenciaService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public ArtigoPreviewDTO gerar(UUID alunoId, int faseLimite) {
        UUID jornadaId = jornadaFacade.obterOuIniciarJornada(alunoId).id();
        ArtigoMontadoDTO artigo = montagem.montarDisponivelAteFase(jornadaId, faseLimite);
        UsuarioDTO usuario = identidadeFacade.obterUsuario(alunoId).orElse(null);
        PerfilAcademicoDTO perfil = identidadeFacade.obterPerfilAcademico(alunoId);
        List<SecaoPreviewDTO> secoes = new ArrayList<>();
        for (br.ufpr.jornadacientifica.artigo.api.SecaoArtigoDTO secao : artigo.secoes()) {
            List<FiguraDTO> figuras = figuraService.listar(alunoId, secao.etapaId());
            secoes.add(new SecaoPreviewDTO(
                    secao.chave(), secao.titulo(), secao.etapaId(), secao.formato(), secao.conteudo(), figuras));
        }
        return new ArtigoPreviewDTO(
                jornadaId,
                faseLimite,
                usuario == null ? "" : usuario.nomeCompleto(),
                usuario == null ? "" : usuario.emailInstitucional(),
                perfil.curso(),
                Afiliacao.UNIVERSIDADE,
                List.copyOf(secoes),
                CitacoesArtigo.selecionar(artigo, referenciaService.listar(alunoId), objectMapper));
    }
}
