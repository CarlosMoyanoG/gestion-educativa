package ec.edu.ups.gestioneducativa.common.contract;
import java.math.BigDecimal;
import java.util.List;
public record ComandoComprobante(String numero, String idEstudiante, String adquirente, List<Linea> lineas, BigDecimal total) {
 public ComandoComprobante { lineas=List.copyOf(lineas); }
 public record Linea(Integer idRubro, String concepto, BigDecimal valor) {}
}
