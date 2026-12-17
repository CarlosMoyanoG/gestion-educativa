package ec.edu.ups.gestioneducativa.seguridad.repository;

import ec.edu.ups.gestioneducativa.seguridad.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository
        extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByIdentificador(String identificador);

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByIdentificador(String identificador);

    boolean existsByCorreo(String correo);

    boolean existsByCorreoIgnoreCase(String correo);
}