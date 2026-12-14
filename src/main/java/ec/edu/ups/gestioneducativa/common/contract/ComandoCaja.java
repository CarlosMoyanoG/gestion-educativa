package ec.edu.ups.gestioneducativa.common.contract;
import java.math.BigDecimal;
import java.util.UUID;
public record ComandoCaja(UUID idTransaccion, Integer idUsuario, String tipo, BigDecimal importe, String concepto, String respaldo) {}
