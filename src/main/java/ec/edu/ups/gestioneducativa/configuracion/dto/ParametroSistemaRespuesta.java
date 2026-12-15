package ec.edu.ups.gestioneducativa.configuracion.dto;

import java.time.OffsetDateTime;

public record ParametroSistemaRespuesta(Integer idParametro, String ambito, String clave, String valor,
        Integer version, OffsetDateTime fecha, Integer idUsuario) { }
