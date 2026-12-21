package ec.edu.ups.gestioneducativa.calificaciones.repository;

import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GrupoEvaluacionRepository extends JpaRepository<Grupo, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from Grupo g where g.idGrupo = :id")
    Optional<Grupo> bloquearPorId(@Param("id") Integer id);
}
