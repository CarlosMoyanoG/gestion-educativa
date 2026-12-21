package ec.edu.ups.gestioneducativa.configuracion.repository;

import ec.edu.ups.gestioneducativa.configuracion.model.ParametroSistema;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParametroSistemaRepository extends JpaRepository<ParametroSistema, Integer> {
    Optional<ParametroSistema> findTopByAmbitoAndClaveOrderByVersionDesc(String ambito, String clave);
    List<ParametroSistema> findByAmbitoAndClaveOrderByVersionDesc(String ambito, String clave);
}
