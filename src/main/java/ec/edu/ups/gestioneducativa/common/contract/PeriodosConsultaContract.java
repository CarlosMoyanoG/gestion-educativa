package ec.edu.ups.gestioneducativa.common.contract;
import java.util.List;
import java.util.Optional;
/** Owner: Juan. Consumers: Pedro, Carlos, Mateo. Read-only active-period query for RF-04, 17..20 and reports. */
public interface PeriodosConsultaContract {
 Optional<PeriodoRef> buscarPeriodo(Integer idPeriodo);
 Optional<PeriodoRef> buscarPeriodoPorCodigo(String codigo);
 List<PeriodoRef> buscarPeriodosActivos();
}
