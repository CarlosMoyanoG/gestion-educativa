package ec.edu.ups.gestioneducativa.calificaciones.service;

import ec.edu.ups.gestioneducativa.common.contract.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Read-only projection over the owning modules' tables; published-only values are mapped to the API contract. */
@Service
public class ConsultaAcademicaCompletaService implements ConsultaAcademicaCompletaContract, NotasPublicadasContract {
    private final JdbcTemplate jdbc;

    public ConsultaAcademicaCompletaService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public ConsultaAcademicaCompletaRef consultar(String idEstudiante, Integer idPeriodo, String idSolicitud) {
        String sql = """
                SELECT a.id_asignatura, a.codigo AS codigo_asignatura, a.nombre AS nombre_asignatura,
                       g.id_grupo, g.codigo AS codigo_grupo, dm.id_detalle,
                       ce.id_configuracion, c.id_componente, c.nombre AS nombre_componente,
                       COALESCE(cal.estado, 'no_registrada') AS estado_componente,
                       CASE WHEN cal.estado = 'publicada' THEN cal.valor ELSE NULL END AS valor_componente,
                       CASE WHEN nf.id_detalle IS NULL OR nf.estado = 'no_registrada' THEN 'no_registrada'
                            WHEN nf.estado = 'publicada' AND nf.id_configuracion = ce.id_configuracion THEN 'publicada'
                            ELSE 'registrada_no_publicada' END AS estado_final,
                       CASE WHEN nf.estado = 'publicada' AND nf.id_configuracion = ce.id_configuracion
                            THEN nf.valor ELSE NULL END AS valor_final
                FROM detalle_matricula dm
                JOIN grupo g ON g.id_grupo = dm.id_grupo AND g.id_periodo = dm.id_periodo
                JOIN asignatura a ON a.id_asignatura = g.id_asignatura
                LEFT JOIN configuracion_evaluacion ce ON ce.id_grupo = g.id_grupo AND ce.activa = true
                LEFT JOIN componente_evaluacion c ON c.id_configuracion = ce.id_configuracion AND c.id_grupo = g.id_grupo
                LEFT JOIN calificacion cal ON cal.id_detalle = dm.id_detalle
                    AND cal.id_componente = c.id_componente AND cal.id_grupo = g.id_grupo
                LEFT JOIN nota_final nf ON nf.id_detalle = dm.id_detalle AND nf.id_grupo = g.id_grupo
                WHERE dm.id_estudiante = ? AND dm.id_periodo = ?
                ORDER BY a.codigo, g.codigo, c.id_componente
                """;
        Map<Integer, SubjectRows> subjects = new LinkedHashMap<>();
        jdbc.query(sql, rs -> {
            int subjectId = rs.getInt("id_asignatura");
            SubjectRows subject = subjects.computeIfAbsent(subjectId, ignored -> new SubjectRows(subjectId,
                    rsValue(rs, "codigo_asignatura"), rsValue(rs, "nombre_asignatura"),
                    rsInt(rs, "id_grupo"), rsValue(rs, "codigo_grupo"),
                    publishedValue(rs, "estado_final", "valor_final"), state(rsValue(rs, "estado_final"))));
            Integer componentId = rsInt(rs, "id_componente");
            if (componentId != null) {
                subject.components.add(new ComponenteAcademicoRef(componentId, rsValue(rs, "nombre_componente"),
                        state(rsValue(rs, "estado_componente")),
                        publishedValue(rs, "estado_componente", "valor_componente")));
            }
        }, idEstudiante, idPeriodo);
        List<AsignaturaAcademicaRef> result = subjects.values().stream().map(SubjectRows::toContract).toList();
        return new ConsultaAcademicaCompletaRef(idSolicitud, OffsetDateTime.now(ZoneOffset.UTC), idEstudiante,
                idPeriodo, result);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotaPublicadaRef> consultarNotasPublicadas(String idEstudiante, Integer idPeriodo) {
        String sql = """
                SELECT a.codigo AS codigo_asignatura, a.nombre AS nombre_asignatura,
                       g.codigo AS codigo_grupo, nf.valor
                FROM nota_final nf
                JOIN detalle_matricula dm ON dm.id_detalle = nf.id_detalle
                    AND dm.id_grupo = nf.id_grupo
                JOIN grupo g ON g.id_grupo = dm.id_grupo AND g.id_periodo = dm.id_periodo
                JOIN asignatura a ON a.id_asignatura = g.id_asignatura
                WHERE dm.id_estudiante = ? AND dm.id_periodo = ? AND nf.estado = 'publicada'
                  AND nf.valor IS NOT NULL
                ORDER BY a.codigo, g.codigo
                """;
        return jdbc.query(sql, (rs, rowNum) -> new NotaPublicadaRef(
                rs.getString("codigo_asignatura"), rs.getString("nombre_asignatura"),
                rs.getString("codigo_grupo"), EstadoNotaConsulta.publicada,
                rs.getBigDecimal("valor")), idEstudiante, idPeriodo);
    }

    private static String rsValue(java.sql.ResultSet rs, String column) {
        try { return rs.getString(column); } catch (java.sql.SQLException ex) { throw new IllegalStateException(ex); }
    }
    private static Integer rsInt(java.sql.ResultSet rs, String column) {
        try { int value = rs.getInt(column); return rs.wasNull() ? null : value; }
        catch (java.sql.SQLException ex) { throw new IllegalStateException(ex); }
    }
    private static EstadoNotaConsulta state(String value) {
        return EstadoNotaConsulta.valueOf(value);
    }
    private static BigDecimal publishedValue(java.sql.ResultSet rs, String stateColumn, String valueColumn) {
        try { return "publicada".equals(rs.getString(stateColumn)) ? rs.getBigDecimal(valueColumn) : null; }
        catch (java.sql.SQLException ex) { throw new IllegalStateException(ex); }
    }

    private static final class SubjectRows {
        final Integer subjectId;
        final String subjectCode, subjectName, groupCode;
        final Integer groupId;
        final BigDecimal finalValue;
        final EstadoNotaConsulta finalState;
        final List<ComponenteAcademicoRef> components = new ArrayList<>();
        SubjectRows(Integer subjectId, String subjectCode, String subjectName, Integer groupId,
                    String groupCode, BigDecimal finalValue, EstadoNotaConsulta finalState) {
            this.subjectId = subjectId; this.subjectCode = subjectCode; this.subjectName = subjectName;
            this.groupId = groupId; this.groupCode = groupCode; this.finalValue = finalValue; this.finalState = finalState;
        }
        AsignaturaAcademicaRef toContract() {
            return new AsignaturaAcademicaRef(subjectId, subjectCode, subjectName, groupId, groupCode,
                    components, finalValue, finalState);
        }
    }
}
