package ec.edu.ups.gestioneducativa.tesoreria.dto;
import ec.edu.ups.gestioneducativa.tesoreria.model.CuentaContable;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
public record CuentaDto() {
    public record Solicitud(@NotBlank @Size(max=20) @Schema(example="1101") String codigo,
                            @NotBlank @Size(max=100) @Schema(example="Caja") String nombre,
                            @NotNull Boolean activa) {}
    public record Respuesta(Integer idCuenta,String codigo,String nombre,Boolean activa) {
        public static Respuesta de(CuentaContable c) { return new Respuesta(c.getIdCuenta(),c.getCodigo(),c.getNombre(),c.getActiva()); }
    }
}
