package ec.edu.ups.gestioneducativa.calificaciones.repository;

import ec.edu.ups.gestioneducativa.matricula.model.DetalleMatricula;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DetalleCalificacionRepository extends JpaRepository<DetalleMatricula, Integer> {
    List<DetalleMatricula> findAllByIdGrupoOrderByIdDetalle(Integer idGrupo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DetalleMatricula d where d.idDetalle = :idDetalle")
    Optional<DetalleMatricula> bloquearPorId(@Param("idDetalle") Integer idDetalle);
}
