package ec.edu.ups.gestioneducativa.common.contract;
import java.math.BigDecimal;
public record RubroRef(Integer idRubro, Integer idPeriodo, Integer idCuenta, String codigo, String concepto, BigDecimal importe) {}
