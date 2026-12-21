package ec.edu.ups.gestioneducativa.tesoreria.repository;
import ec.edu.ups.gestioneducativa.tesoreria.model.CuentaContable;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CuentaContableRepository extends JpaRepository<CuentaContable,Integer> {
    Optional<CuentaContable> findByCodigo(String codigo);
    Optional<CuentaContable> findByCodigoAndActivaTrue(String codigo);
}
