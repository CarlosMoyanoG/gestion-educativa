package ec.edu.ups.gestioneducativa.ofertaacademica.repository;

import ec.edu.ups.gestioneducativa.ofertaacademica.model.PlanEstudio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanEstudioRepository extends JpaRepository<PlanEstudio, Integer> {

    boolean existsByCodigo(String codigo);
}