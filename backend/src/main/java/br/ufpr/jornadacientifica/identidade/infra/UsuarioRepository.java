package br.ufpr.jornadacientifica.identidade.infra;

import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    Optional<Usuario> findByEmailInstitucional(String emailInstitucional);

    List<Usuario> findByPapelOrderByNomeCompletoAsc(Papel papel);
}
