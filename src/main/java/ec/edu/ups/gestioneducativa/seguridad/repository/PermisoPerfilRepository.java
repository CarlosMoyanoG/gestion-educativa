package ec.edu.ups.gestioneducativa.seguridad.repository;

import ec.edu.ups.gestioneducativa.seguridad.model.PermisoPerfil;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PermisoPerfilRepository
        extends JpaRepository<PermisoPerfil, PermisoPerfil.Key> {

    List<PermisoPerfil> findByIdPerfil(Integer idPerfil);
}