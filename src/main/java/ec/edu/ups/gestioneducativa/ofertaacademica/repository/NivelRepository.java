package ec.edu.ups.gestioneducativa.ofertaacademica.repository;

import ec.edu.ups.gestioneducativa.ofertaacademica.model.Nivel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NivelRepository extends JpaRepository<Nivel, Integer> {

    boolean existsByIdPlanAndNumero(Integer idPlan, Short numero);
}