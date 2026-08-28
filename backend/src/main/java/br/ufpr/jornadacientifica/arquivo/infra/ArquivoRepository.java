package br.ufpr.jornadacientifica.arquivo.infra;

import br.ufpr.jornadacientifica.arquivo.dominio.Arquivo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ArquivoRepository extends JpaRepository<Arquivo, UUID> {
}
