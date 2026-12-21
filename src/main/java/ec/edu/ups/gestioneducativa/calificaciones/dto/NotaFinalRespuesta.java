package ec.edu.ups.gestioneducativa.calificaciones.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record NotaFinalRespuesta(Integer idDetalle, Integer idGrupo, Integer idConfiguracion,
        BigDecimal valor, String estado, OffsetDateTime fechaCalculo) { }
