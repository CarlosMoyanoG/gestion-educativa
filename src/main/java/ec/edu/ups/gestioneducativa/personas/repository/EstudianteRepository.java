
package ec.edu.ups.gestioneducativa.personas.repository;

import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstudianteRepository extends JpaRepository<Estudiante, String> {

    Optional<Estudiante> findByCedula(String cedula);

    Optional<Estudiante> findByTipoDocumentoAndNumeroDocumento(
            String tipoDocumento,
            String numeroDocumento
    );

    boolean existsByCedula(String cedula);

    boolean existsByTipoDocumentoAndNumeroDocumento(
            String tipoDocumento,
            String numeroDocumento
    );
}
