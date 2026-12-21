package ec.edu.ups.gestioneducativa.contabilidad.repository;

import ec.edu.ups.gestioneducativa.contabilidad.model.Asiento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface AsientoRepository extends JpaRepository<Asiento, Integer> {
    Optional<Asiento> findByIdTransaccion(UUID idTransaccion);
}
