package ec.edu.ups.gestioneducativa.certificacion.dto;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
public record CertificadoDto() {
    public record Solicitud(@NotBlank @Size(max=20) @Schema(example="E001") String idEstudiante,
                            @NotNull @Positive @Schema(example="1") Integer idPeriodo) {}
    public record Asignatura(String codigo,String nombre,String grupo,BigDecimal notaPublicada) {}
    public record Respuesta(Integer idCertificado,String idEstudiante,Integer idPeriodo,String codigoVerificacion,
                            OffsetDateTime fechaEmision,List<Asignatura> asignaturas) {}
}
