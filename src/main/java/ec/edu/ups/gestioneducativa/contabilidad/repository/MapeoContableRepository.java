package ec.edu.ups.gestioneducativa.contabilidad.repository;

import ec.edu.ups.gestioneducativa.contabilidad.model.MapeoContable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MapeoContableRepository extends JpaRepository<MapeoContable, Integer> {
    Optional<MapeoContable> findByTipoAndConcepto(String tipo, String concepto);
}
