package ec.edu.ups.gestioneducativa.common.contract;
import java.time.LocalDate;
public record PeriodoRef(Integer idPeriodo, String codigo, LocalDate fechaInicio, LocalDate fechaFin, boolean activo) {}
