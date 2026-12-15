package ec.edu.ups.gestioneducativa.calificaciones.repository;

import ec.edu.ups.gestioneducativa.calificaciones.model.Calificacion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CalificacionEvaluacionRepository extends JpaRepository<Calificacion, Integer> {
    boolean existsByIdConfiguracion(Integer idConfiguracion);
    Optional<Calificacion> findByIdDetalleAndIdComponente(Integer idDetalle, Integer idComponente);
    List<Calificacion> findByIdDetalleAndIdConfiguracionOrderByIdComponente(Integer idDetalle, Integer idConfiguracion);
    List<Calificacion> findByIdDetalleOrderByIdComponente(Integer idDetalle);
}
