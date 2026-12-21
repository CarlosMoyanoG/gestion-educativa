package ec.edu.ups.gestioneducativa.contabilidad.repository;

import ec.edu.ups.gestioneducativa.contabilidad.model.TransaccionCaja;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface TransaccionCajaRepository extends JpaRepository<TransaccionCaja, UUID> {
}
