package ec.edu.ups.gestioneducativa.contabilidad.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TransaccionCajaRespuesta(UUID idTransaccion, OffsetDateTime fecha, String tipo,
        BigDecimal importe, String concepto, String respaldo, Integer idUsuario,
        String numeroComprobante, AsientoRespuesta asiento) {
}
