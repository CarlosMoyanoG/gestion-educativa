package ec.edu.ups.gestioneducativa.common.contract;
import java.util.List;
import java.time.LocalDate;
/** Owner: Mateo. Consumers: Pedro and Carlos. Read-only, valid-in-period rubros for RF-17,19,21; exclude unavailable accounts. */
public interface RubrosConsultaContract {
 /** Vigencia inclusiva en la fecha; implementación excluye cuentas inactivas. */
 List<RubroRef> buscarRubrosAplicables(Integer idPeriodo, LocalDate fechaAplicacion);
}
