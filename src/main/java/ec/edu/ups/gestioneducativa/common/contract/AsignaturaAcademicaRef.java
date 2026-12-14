package ec.edu.ups.gestioneducativa.common.contract;

import java.math.BigDecimal;
import java.util.List;

/** Incluye toda matrícula y cada componente previsto, aunque no tenga calificación. */
public record AsignaturaAcademicaRef(Integer idAsignatura, String codigoAsignatura,
                                     String nombreAsignatura, Integer idGrupo, String grupo,
                                     List<ComponenteAcademicoRef> componentes,
                                     BigDecimal notaFinal, EstadoNotaConsulta estadoNotaFinal) {
    public AsignaturaAcademicaRef {
        componentes = List.copyOf(componentes);
        if (estadoNotaFinal == null) throw new IllegalArgumentException("El estado de nota final es obligatorio");
        if (estadoNotaFinal == EstadoNotaConsulta.publicada && notaFinal == null)
            throw new IllegalArgumentException("La nota final publicada requiere valor");
        if (estadoNotaFinal != EstadoNotaConsulta.publicada && notaFinal != null)
            throw new IllegalArgumentException("La nota final no publicada no expone valor");
    }
}
