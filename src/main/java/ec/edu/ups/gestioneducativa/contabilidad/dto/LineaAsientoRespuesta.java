package ec.edu.ups.gestioneducativa.contabilidad.dto;

import java.math.BigDecimal;

public record LineaAsientoRespuesta(Integer idCuenta, BigDecimal debito, BigDecimal credito) {
}
