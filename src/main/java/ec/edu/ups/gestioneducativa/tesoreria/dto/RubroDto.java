package ec.edu.ups.gestioneducativa.tesoreria.dto;
import ec.edu.ups.gestioneducativa.tesoreria.model.Rubro;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import io.swagger.v3.oas.annotations.media.Schema;
public record RubroDto() {
    public record Solicitud(@NotNull @Positive Integer idPeriodo,@NotNull @Positive Integer idCuenta,
        @NotBlank @Size(max=15) @Schema(example="MAT") String codigo,
        @NotBlank @Size(max=100) String concepto,
        @NotNull @DecimalMin("0.00") @Digits(integer=8,fraction=2) BigDecimal importe,
        @NotNull LocalDate vigenciaInicio,@NotNull LocalDate vigenciaFin) {}
    public record Respuesta(Integer idRubro,Integer idPeriodo,Integer idCuenta,String codigo,String concepto,
                            BigDecimal importe,LocalDate vigenciaInicio,LocalDate vigenciaFin) {
        public static Respuesta de(Rubro r) { return new Respuesta(r.getIdRubro(),r.getIdPeriodo(),r.getIdCuenta(),r.getCodigo(),r.getConcepto(),r.getImporte(),r.getVigenciaInicio(),r.getVigenciaFin()); }
    }
}
