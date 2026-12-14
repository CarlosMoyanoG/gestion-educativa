package ec.edu.ups.gestioneducativa.common.contract;

import java.math.BigDecimal;

/** Valores visibles solo para estado publicada; cero es un valor válido. */
public record ComponenteAcademicoRef(Integer idComponente, String nombre,
                                     EstadoNotaConsulta estado, BigDecimal valorVisible) {
    public ComponenteAcademicoRef {
        if (estado == null) throw new IllegalArgumentException("El estado es obligatorio");
        if (estado == EstadoNotaConsulta.publicada && valorVisible == null)
            throw new IllegalArgumentException("Una nota publicada requiere valor, incluido cero");
        if (estado != EstadoNotaConsulta.publicada && valorVisible != null)
            throw new IllegalArgumentException("Una nota no publicada no expone valor");
    }
}
