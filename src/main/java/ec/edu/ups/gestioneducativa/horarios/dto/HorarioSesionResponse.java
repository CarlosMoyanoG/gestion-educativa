package ec.edu.ups.gestioneducativa.horarios.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record HorarioSesionResponse(
        Integer idSesion,
        Integer idGrupo,
        String codigoGrupo,
        Integer idAsignatura,
        String codigoAsignatura,
        String nombreAsignatura,
        Short diaSemana,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        LocalTime horaInicio,
        LocalTime horaFin,
        Boolean presencial,
        Integer idEspacio,
        String codigoEspacio
) {}