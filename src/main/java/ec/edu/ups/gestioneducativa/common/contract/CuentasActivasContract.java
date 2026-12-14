package ec.edu.ups.gestioneducativa.common.contract;
import java.util.Optional;
/** Owner: Mateo. Consumer: Carlos. Only active accounts may be selected for new postings (RF-03,30). */
public interface CuentasActivasContract { Optional<Integer> buscarCuentaActiva(String codigo); boolean estaActiva(Integer idCuenta); }
