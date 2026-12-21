package ec.edu.ups.gestioneducativa.matricula.repository;

import ec.edu.ups.gestioneducativa.common.contract.ReservaCuposContract;
import ec.edu.ups.gestioneducativa.common.contract.RubroRef;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.matricula.dto.SeleccionRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Repository
@Transactional(propagation = Propagation.MANDATORY)
public class ConfirmacionRepository implements ReservaCuposContract {
    private final JdbcTemplate jdbc;

    public ConfirmacionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void bloquearEstudiante(String estudiante) {
        // Serializa confirmaciones del mismo estudiante sin bloquear referencias FK.
        var filas = jdbc.queryForList("""
                SELECT id_estudiante FROM estudiante WHERE id_estudiante = ? FOR NO KEY UPDATE
                """, String.class, estudiante);
        if (filas.isEmpty()) {
            throw new ResourceNotFoundException("Estudiante no encontrado");
        }
    }

    @Override
    public boolean reservarCupo(Integer idGrupo) {
        return jdbc.update("""
                UPDATE grupo SET cupos_disponibles = cupos_disponibles - 1
                WHERE id_grupo = ? AND cupos_disponibles > 0
                """, idGrupo) == 1;
    }

    public int registrar(SeleccionRequest solicitud, int usuario, LocalDate fecha, List<RubroRef> rubros) {
        var estudiante = solicitud.idEstudiante();
        var periodo = solicitud.idPeriodo();
        int id = jdbc.queryForObject("""
                WITH nuevo AS (SELECT nextval(pg_get_serial_sequence('matricula','id_matricula')) AS id)
                INSERT INTO matricula(id_matricula, numero, id_estudiante, id_periodo, id_usuario, fecha)
                SELECT id, 'MAT-' || id, ?, ?, ?, ? FROM nuevo RETURNING id_matricula
                """, Integer.class, estudiante, periodo, usuario, fecha);
        for (var grupo : solicitud.grupos()) {
            jdbc.update("""
                    INSERT INTO detalle_matricula(id_matricula, id_estudiante, id_periodo, id_grupo)
                    VALUES (?, ?, ?, ?)
                    """, id, estudiante, periodo, grupo);
        }
        for (var rubro : rubros) {
            jdbc.update("""
                    INSERT INTO matricula_rubro(id_matricula, id_periodo, id_rubro, importe_aplicado)
                    VALUES (?, ?, ?, ?)
                    """, id, periodo, rubro.idRubro(), rubro.importe());
        }
        return id;
    }
}
