package ec.edu.ups.gestioneducativa.ofertaacademica.repository;

import ec.edu.ups.gestioneducativa.ofertaacademica.model.Asignatura;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AsignaturaRepository extends JpaRepository<Asignatura, Integer> {

    boolean existsByCodigo(String codigo);

    @Query("""
            SELECT a
            FROM Asignatura a
            JOIN a.nivel n
            WHERE n.idPlan = :idPlan
              AND n.idNivel = :idNivel
            ORDER BY a.codigo
            """)
    List<Asignatura> buscarPorPlanYNivel(
            @Param("idPlan") Integer idPlan,
            @Param("idNivel") Integer idNivel);
}
