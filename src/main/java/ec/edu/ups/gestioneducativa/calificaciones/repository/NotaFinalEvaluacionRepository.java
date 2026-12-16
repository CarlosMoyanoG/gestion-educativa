package ec.edu.ups.gestioneducativa.calificaciones.repository;

import ec.edu.ups.gestioneducativa.calificaciones.model.NotaFinal;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;

public interface NotaFinalEvaluacionRepository extends JpaRepository<NotaFinal, Integer> {
    boolean existsByIdConfiguracion(Integer idConfiguracion);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from NotaFinal n where n.idDetalle = :idDetalle")
    Optional<NotaFinal> bloquearPorDetalle(@Param("idDetalle") Integer idDetalle);

    List<NotaFinal> findAllByIdGrupo(Integer idGrupo);
}
