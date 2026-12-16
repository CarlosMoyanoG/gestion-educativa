package ec.edu.ups.gestioneducativa.api.dto;

import ec.edu.ups.gestioneducativa.common.contract.EstadoNotaConsulta;
import java.math.BigDecimal;
import java.util.List;

public record AsignaturaAcademicaRespuesta(Integer idAsignatura, String codigoAsignatura,
        String nombreAsignatura, Integer idGrupo, String grupo,
        List<ComponenteAcademicoRespuesta> componentes, BigDecimal notaFinal,
        EstadoNotaConsulta estadoNotaFinal) {
    public AsignaturaAcademicaRespuesta { componentes = List.copyOf(componentes); }
}
