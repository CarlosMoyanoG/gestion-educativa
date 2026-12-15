package ec.edu.ups.gestioneducativa.calificaciones.repository;

import ec.edu.ups.gestioneducativa.calificaciones.model.NotaFinal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotaFinalEvaluacionRepository extends JpaRepository<NotaFinal, Integer> {
    boolean existsByIdConfiguracion(Integer idConfiguracion);
}
