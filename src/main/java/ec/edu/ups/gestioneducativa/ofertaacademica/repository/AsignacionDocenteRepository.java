
package ec.edu.ups.gestioneducativa.ofertaacademica.repository;

import ec.edu.ups.gestioneducativa.ofertaacademica.model.AsignacionDocente;
import ec.edu.ups.gestioneducativa.personas.dto.GrupoDocenteResponse;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AsignacionDocenteRepository
        extends JpaRepository<AsignacionDocente, Integer> {

    boolean existsByIdGrupoAndIdDocenteAndVigenciaInicio(
            Integer idGrupo,
            String idDocente,
            java.time.LocalDate vigenciaInicio);

    List<AsignacionDocente> findByIdDocente(String idDocente);

    List<AsignacionDocente> findByIdGrupo(Integer idGrupo);
    @Query("""
            SELECT new ec.edu.ups.gestioneducativa.personas.dto.GrupoDocenteResponse(
                g.idGrupo, g.codigo, g.modalidad, g.cupo, g.cuposDisponibles,
                a.idAsignatura, a.codigo, a.nombre, p.idPeriodo, p.codigo,
                ad.rol, ad.vigenciaInicio, ad.vigenciaFin)
            FROM AsignacionDocente ad
            JOIN ad.grupo g
            JOIN g.asignatura a
            JOIN g.periodoLectivo p
            WHERE ad.idDocente = :idDocente
              AND p.idPeriodo = :idPeriodo
              AND ad.vigenciaInicio <= p.fechaFin
              AND ad.vigenciaFin >= p.fechaInicio
            ORDER BY a.nombre, g.codigo
            """)
    List<GrupoDocenteResponse> consultarGruposPorDocenteYPeriodo(
            @Param("idDocente") String idDocente,
            @Param("idPeriodo") Integer idPeriodo);
}
