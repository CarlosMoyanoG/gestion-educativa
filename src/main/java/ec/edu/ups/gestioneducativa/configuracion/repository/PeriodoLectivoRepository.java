package ec.edu.ups.gestioneducativa.configuracion.repository;

import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PeriodoLectivoRepository extends JpaRepository<PeriodoLectivo, Integer> {

    Optional<PeriodoLectivo> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    List<PeriodoLectivo> findByEstado(String estado);
}