package ec.edu.ups.gestioneducativa.calificaciones.repository;

import ec.edu.ups.gestioneducativa.calificaciones.model.Acta;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActaEvaluacionRepository extends JpaRepository<Acta, Integer> {
    Optional<Acta> findByIdGrupo(Integer idGrupo);
}
