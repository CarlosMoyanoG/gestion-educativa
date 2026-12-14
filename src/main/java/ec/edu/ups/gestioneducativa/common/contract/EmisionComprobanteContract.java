package ec.edu.ups.gestioneducativa.common.contract;
/** Owner: Mateo. Consumer: Carlos financial transaction coordinator. Must participate in the caller's local transaction and must not start/commit an independent transaction (RF-21,29,30). */
import java.util.UUID;
public interface EmisionComprobanteContract {
    /** Participa en la transacción local iniciada por Carlos; nunca confirma por separado. */
    String emitir(UUID idTransaccion, ComandoComprobante comprobante);
}
