package ec.edu.ups.gestioneducativa.calificaciones.repository;

import ec.edu.ups.gestioneducativa.calificaciones.model.Rectificacion;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RectificacionEvaluacionRepository extends JpaRepository<Rectificacion, Integer> {
    @Query("select case when count(r) > 0 then true else false end from Rectificacion r "
            + "where r.idCalificacion = :idCalificacion and r.fecha > :despuesDe")
    boolean existeParaCalificacionPosteriorAlCierre(@Param("idCalificacion") Integer idCalificacion,
            @Param("despuesDe") OffsetDateTime despuesDe);

    @Query("select case when count(r) > 0 then true else false end from Rectificacion r "
            + "left join r.calificacion c where (r.idDetalle = :idDetalle or c.idDetalle = :idDetalle) "
            + "and r.fecha > :despuesDe")
    boolean existePosteriorAlCierre(@Param("idDetalle") Integer idDetalle,
            @Param("despuesDe") OffsetDateTime despuesDe);

    @Query("select r from Rectificacion r left join r.calificacion c left join r.detalleMatricula d "
            + "where c.idGrupo = :idGrupo or d.idGrupo = :idGrupo "
            + "order by r.fecha desc, r.idRectificacion desc")
    List<Rectificacion> historialPorGrupo(@Param("idGrupo") Integer idGrupo);
}
