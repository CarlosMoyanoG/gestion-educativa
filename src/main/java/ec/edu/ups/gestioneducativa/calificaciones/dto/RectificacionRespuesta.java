package ec.edu.ups.gestioneducativa.calificaciones.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record RectificacionRespuesta(Integer idRectificacion, String tipo, Integer idCalificacion,
        Integer idDetalle, BigDecimal valorAnterior, BigDecimal valorNuevo, Integer idAutor,
        Integer idAutorizador, OffsetDateTime fecha, String motivo, String estadoResultante) { }
