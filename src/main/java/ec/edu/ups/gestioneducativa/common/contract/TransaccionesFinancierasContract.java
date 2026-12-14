package ec.edu.ups.gestioneducativa.common.contract;
/** Owner/coordinator: Carlos. Mateo supplies internal receipt operation. One local transaction must include cash movement, optional receipt, balanced journal entry and audit; UUID retry is idempotent, incompatible payload conflicts (RF-29,30, DA-04). */
public interface TransaccionesFinancierasContract { ResultadoCaja confirmar(ComandoCaja movimiento, ComandoComprobante comprobanteOpcional); }
