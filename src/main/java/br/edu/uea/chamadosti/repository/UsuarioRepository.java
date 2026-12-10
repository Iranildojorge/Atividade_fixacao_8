package br.edu.uea.chamadosti.repository;

import br.edu.uea.chamadosti.model.PerfilUsuario;
import br.edu.uea.chamadosti.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByMatriculaIgnoreCase(String matricula);

    boolean existsByEmailIgnoreCase(String email);

    Optional<Usuario> findByMatriculaIgnoreCase(String matricula);

    Optional<Usuario> findByEmailIgnoreCase(String email);

    List<Usuario> findBySetorContainingIgnoreCase(String setor);

    List<Usuario> findByPerfil(PerfilUsuario perfil);
}
