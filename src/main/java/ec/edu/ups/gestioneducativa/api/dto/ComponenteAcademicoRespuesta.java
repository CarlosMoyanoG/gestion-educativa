package ec.edu.ups.gestioneducativa.api.dto;

import ec.edu.ups.gestioneducativa.common.contract.EstadoNotaConsulta;
import java.math.BigDecimal;

public record ComponenteAcademicoRespuesta(Integer idComponente, String nombre,
        EstadoNotaConsulta estado, BigDecimal valor) {
}
