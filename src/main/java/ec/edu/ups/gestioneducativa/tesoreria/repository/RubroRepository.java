package ec.edu.ups.gestioneducativa.tesoreria.repository;
import ec.edu.ups.gestioneducativa.tesoreria.model.Rubro;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface RubroRepository extends JpaRepository<Rubro,Integer> {
    boolean existsByIdPeriodoAndCodigo(Integer idPeriodo,String codigo);
    List<Rubro> findByIdPeriodoOrderByCodigo(Integer idPeriodo);
    @Query("select r from Rubro r join r.cuentaContable c where r.idPeriodo=:periodo and c.activa=true and r.vigenciaInicio<=:fecha and r.vigenciaFin>=:fecha order by r.codigo")
    List<Rubro> aplicables(@Param("periodo") Integer periodo,@Param("fecha") LocalDate fecha);
}
