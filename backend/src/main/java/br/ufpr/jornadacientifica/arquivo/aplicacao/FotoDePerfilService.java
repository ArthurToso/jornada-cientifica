package br.ufpr.jornadacientifica.arquivo.aplicacao;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.UUID;

/**
 * Foto de perfil do usuario (JC0064, RF58, ADR-013).
 *
 * <p><b>Por que mora no modulo arquivo, e nao em identidade.</b> A foto e do usuario,
 * mas guardar arquivo e trabalho deste modulo (ADR-003). Se a identidade chamasse a
 * ArquivoFacade, nasceria o ciclo identidade -> arquivo -> turma -> identidade
 * (arquivo ja usa a TurmaFacade no download, e turma ja usa a IdentidadeFacade). No
 * sentido contrario, arquivo -> identidade, nao fecha ciclo: identidade nao depende de
 * ninguem. Entao este modulo recebe a imagem e so avisa a identidade qual e a foto.
 */
@Service
public class FotoDePerfilService {

    private final ArquivoService arquivoService;
    private final IdentidadeFacade identidadeFacade;

    public FotoDePerfilService(ArquivoService arquivoService, IdentidadeFacade identidadeFacade) {
        this.arquivoService = arquivoService;
        this.identidadeFacade = identidadeFacade;
    }

    /**
     * Envia ou troca a foto. RF58.
     *
     * <p>A ordem importa, e tudo roda numa transacao so (as chamadas a ArquivoService e a
     * IdentidadeFacade entram nesta mesma transacao):
     * <ol>
     *   <li>guarda a foto nova; se ela for recusada (tipo ou tamanho), nada muda;</li>
     *   <li>aponta o usuario para ela e recebe o id da anterior;</li>
     *   <li>apaga a anterior. O arquivo fisico so sai depois do commit
     *       (ArquivoService.remover); se algo falhar antes, o rollback devolve o usuario
     *       para a foto antiga e o arquivo novo e apagado do disco.</li>
     * </ol>
     *
     * O usuarioId vem do token: ninguem troca a foto de outra pessoa.
     */
    @Transactional
    public void trocar(UUID usuarioId, MultipartFile foto) {
        ArquivoDTO guardada = arquivoService.armazenarFotoDePerfil(foto, usuarioId);
        Optional<UUID> anterior = identidadeFacade.trocarFotoDePerfil(usuarioId, guardada.id());
        if (anterior.isPresent()) {
            arquivoService.remover(anterior.get());
        }
    }

    /** Remove a foto; a tela volta as iniciais. Sem foto, nao faz nada. RF58. */
    @Transactional
    public void remover(UUID usuarioId) {
        Optional<UUID> anterior = identidadeFacade.removerFotoDePerfil(usuarioId);
        if (anterior.isPresent()) {
            arquivoService.remover(anterior.get());
        }
    }

    /**
     * A foto de qualquer usuario, para quem estiver logado. RF58.
     *
     * @throws RecursoNaoEncontradoException sem foto (ou usuario inexistente); a tela
     *         entende o 404 como "mostrar as iniciais"
     */
    @Transactional(readOnly = true)
    public FotoDePerfil abrir(UUID usuarioId) {
        UUID fotoId = identidadeFacade.obterFotoDePerfil(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario sem foto de perfil."));
        ArquivoDTO metadado = arquivoService.obterMetadado(fotoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario sem foto de perfil."));
        return new FotoDePerfil(arquivoService.abrirConteudo(fotoId), metadado.tipoConteudo(), metadado.tamanhoBytes());
    }
}
