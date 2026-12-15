package ec.edu.ups.gestioneducativa.calificaciones.repository;

import ec.edu.ups.gestioneducativa.ofertaacademica.model.AsignacionDocente;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AsignacionDocenteCalificacionRepository extends JpaRepository<AsignacionDocente, Integer> {
    @Query("select case when count(a) > 0 then true else false end from AsignacionDocente a join a.docente d "
            + "where a.idGrupo = :idGrupo and a.idDocente = :idDocente and d.estado = 'ACTIVO' "
            + "and a.vigenciaInicio <= :fecha and a.vigenciaFin >= :fecha")
    boolean existeAsignacionVigente(@Param("idGrupo") Integer idGrupo, @Param("idDocente") String idDocente,
            @Param("fecha") LocalDate fecha);
}
