package br.ufpr.jornadacientifica.biblioteca.api;

import java.util.List;

public record EstatisticasBibliotecaDTO(
        long totalMateriais,
        long totalVisualizacoes,
        long totalDownloads,
        MaterialEstatisticaDTO materialMaisAcessado,
        List<DistribuicaoAcessosPorFaseDTO> distribuicaoPorFase,
        List<MaterialEstatisticaDTO> materiais) {
}
