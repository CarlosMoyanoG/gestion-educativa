package ec.edu.ups.gestioneducativa.calificaciones.repository;

import ec.edu.ups.gestioneducativa.calificaciones.model.ConfiguracionEvaluacion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConfiguracionEvaluacionRepository extends JpaRepository<ConfiguracionEvaluacion, Integer> {
    Optional<ConfiguracionEvaluacion> findByIdGrupoAndActivaTrue(Integer idGrupo);
    List<ConfiguracionEvaluacion> findByIdGrupoOrderByVersionDesc(Integer idGrupo);
    Optional<ConfiguracionEvaluacion> findByIdGrupoAndVersion(Integer idGrupo, Integer version);
    Optional<ConfiguracionEvaluacion> findTopByIdGrupoOrderByVersionDesc(Integer idGrupo);
}
