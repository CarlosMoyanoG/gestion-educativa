package ec.edu.ups.gestioneducativa.calificaciones.repository;

import ec.edu.ups.gestioneducativa.calificaciones.model.Calificacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CalificacionEvaluacionRepository extends JpaRepository<Calificacion, Integer> {
    boolean existsByIdConfiguracion(Integer idConfiguracion);
}
