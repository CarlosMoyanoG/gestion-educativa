package ec.edu.ups.gestioneducativa.reportes.dto;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
public record ReporteDto() {
    public record Pagina<T>(Instant generadoEn,int pagina,int tamano,long total,List<T> datos) {}
    public record Asiento(String numero,OffsetDateTime fecha,String referencia,String cuenta,String nombreCuenta,BigDecimal debito,BigDecimal credito) {}
    public record Academico(Integer idPeriodo,String codigoAsignatura,String asignatura,String grupo,BigDecimal notaPublicada) {}
    public record Comprobante(String numero,OffsetDateTime fecha,String estado,BigDecimal importe) {}
    public record Resumen(Instant generadoEn,int pagina,int tamano,long total,List<Comprobante> datos,Map<String,BigDecimal> totalesPorEstado) {}
}
