package ec.edu.ups.gestioneducativa.certificacion.repository;
import ec.edu.ups.gestioneducativa.certificacion.model.DetalleCertificado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DetalleCertificadoRepository extends JpaRepository<DetalleCertificado,Integer> {
    List<DetalleCertificado> findByIdCertificadoOrderByIdAsc(Integer id);
}
