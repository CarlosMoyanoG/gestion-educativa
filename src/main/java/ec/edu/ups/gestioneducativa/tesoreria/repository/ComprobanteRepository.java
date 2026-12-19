package ec.edu.ups.gestioneducativa.tesoreria.repository;
import ec.edu.ups.gestioneducativa.tesoreria.model.Comprobante;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ComprobanteRepository extends JpaRepository<Comprobante,Integer> {
    boolean existsByNumero(String numero);
    boolean existsByIdTransaccion(UUID idTransaccion);
    List<Comprobante> findByFechaGreaterThanEqualAndFechaLessThanOrderByFechaAscNumeroAsc(OffsetDateTime inicio,OffsetDateTime fin);
}
