package ec.edu.ups.gestioneducativa.ofertaacademica.repository;

import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GrupoRepository extends JpaRepository<Grupo, Integer> {

    boolean existsByIdAsignaturaAndIdPeriodoAndCodigo(
            Integer idAsignatura,
            Integer idPeriodo,
            String codigo);
}
