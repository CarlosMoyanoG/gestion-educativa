package ec.edu.ups.gestioneducativa.calificaciones.repository;

import ec.edu.ups.gestioneducativa.calificaciones.model.ComponenteEvaluacion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComponenteEvaluacionRepository extends JpaRepository<ComponenteEvaluacion, Integer> {
    List<ComponenteEvaluacion> findByIdConfiguracionOrderByIdComponente(Integer idConfiguracion);
    Optional<ComponenteEvaluacion> findByIdComponenteAndIdConfiguracionAndIdGrupo(
            Integer idComponente, Integer idConfiguracion, Integer idGrupo);
}
