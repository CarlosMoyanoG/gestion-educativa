package ec.edu.ups.gestioneducativa.common.contract;

import java.time.OffsetDateTime;
import java.util.List;

public record ConsultaAcademicaCompletaRef(String idSolicitud, OffsetDateTime consultadoEn,
                                           String idEstudiante, Integer idPeriodo,
                                           List<AsignaturaAcademicaRef> asignaturas) {
    public ConsultaAcademicaCompletaRef { asignaturas = List.copyOf(asignaturas); }
}
