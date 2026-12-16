package ec.edu.ups.gestioneducativa.calificaciones.repository;

import ec.edu.ups.gestioneducativa.calificaciones.model.Acta;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActaEvaluacionRepository extends JpaRepository<Acta, Integer> {
    Optional<Acta> findByIdGrupo(Integer idGrupo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Acta a where a.idGrupo = :idGrupo")
    Optional<Acta> bloquearPorGrupo(@Param("idGrupo") Integer idGrupo);
}
