package ec.edu.ups.gestioneducativa.calificaciones.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record ConfiguracionEvaluacionRespuesta(Integer idConfiguracion, Integer idGrupo, Integer version,
        BigDecimal escalaMin, BigDecimal escalaMax, boolean activa, OffsetDateTime creadaEn,
        Integer idUsuario, List<ComponenteEvaluacionRespuesta> componentes) { }
