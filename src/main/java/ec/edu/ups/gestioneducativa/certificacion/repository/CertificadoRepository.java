package ec.edu.ups.gestioneducativa.certificacion.repository;
import ec.edu.ups.gestioneducativa.certificacion.model.Certificado;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CertificadoRepository extends JpaRepository<Certificado,Integer> {
    Optional<Certificado> findByCodigoVerificacion(String codigo);
}
