package ec.edu.ups.gestioneducativa.contabilidad.repository;

import ec.edu.ups.gestioneducativa.contabilidad.model.LineaAsiento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LineaAsientoRepository extends JpaRepository<LineaAsiento, Integer> {
    List<LineaAsiento> findByIdAsientoOrderByIdLinea(Integer idAsiento);
}
