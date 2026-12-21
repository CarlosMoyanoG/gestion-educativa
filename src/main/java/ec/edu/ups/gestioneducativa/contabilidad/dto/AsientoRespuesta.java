package ec.edu.ups.gestioneducativa.contabilidad.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record AsientoRespuesta(Integer idAsiento, String numero, OffsetDateTime fecha,
                               String referencia, List<LineaAsientoRespuesta> lineas) {
    public AsientoRespuesta { lineas = List.copyOf(lineas); }
}
