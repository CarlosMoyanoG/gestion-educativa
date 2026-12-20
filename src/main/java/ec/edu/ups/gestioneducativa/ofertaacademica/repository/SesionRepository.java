
package ec.edu.ups.gestioneducativa.ofertaacademica.repository;

import ec.edu.ups.gestioneducativa.ofertaacademica.model.Sesion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SesionRepository extends JpaRepository<Sesion, Integer> {

    List<Sesion> findByIdGrupo(Integer idGrupo);

    List<Sesion> findByIdEspacio(Integer idEspacio);
}
