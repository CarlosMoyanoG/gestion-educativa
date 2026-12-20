
package ec.edu.ups.gestioneducativa.ofertaacademica.repository;

import ec.edu.ups.gestioneducativa.ofertaacademica.model.AsignacionDocente;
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
}
