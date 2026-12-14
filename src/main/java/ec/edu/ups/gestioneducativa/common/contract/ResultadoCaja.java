package ec.edu.ups.gestioneducativa.common.contract;
import java.util.UUID;
public record ResultadoCaja(UUID idTransaccion, String numeroAsiento, String numeroComprobante) {}
