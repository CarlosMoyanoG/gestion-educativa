package ec.edu.ups.gestioneducativa.common.contract;
import java.util.List;
public record GrupoRef(Integer idAsignatura, String codigoAsignatura, String asignatura,
                       Integer idGrupo, String codigoGrupo, Integer idPeriodo,
                       String codigoPeriodo, Integer cuposDisponibles, List<SesionRef> sesiones) {
 public GrupoRef { sesiones=List.copyOf(sesiones); }
}
