package ec.edu.ups.gestioneducativa.calificaciones.dto;

import java.math.BigDecimal;

public record CalificacionComponenteRespuesta(Integer idComponente, String nombre, BigDecimal peso,
        Integer idCalificacion, BigDecimal valor, String estado) { }
