package ec.edu.ups.gestioneducativa.common.contract;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
public record SesionRef(Integer idSesion, Integer idGrupo, Integer idEspacio, DayOfWeek dia, LocalDate fechaInicio, LocalDate fechaFin, LocalTime horaInicio, LocalTime horaFin, boolean presencial) {}
