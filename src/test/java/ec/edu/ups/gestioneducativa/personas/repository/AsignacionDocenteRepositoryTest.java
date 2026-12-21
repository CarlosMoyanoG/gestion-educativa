
package ec.edu.ups.gestioneducativa.personas.repository;

import ec.edu.ups.gestioneducativa.ofertaacademica.repository.AsignacionDocenteRepository;

import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import ec.edu.ups.gestioneducativa.personas.dto.GrupoDocenteResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.AsignacionDocente;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Asignatura;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Nivel;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.PlanEstudio;
import ec.edu.ups.gestioneducativa.personas.model.Docente;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE)
class AsignacionDocenteRepositoryTest {

    @Autowired
    private AsignacionDocenteRepository repository;

    @Autowired
    private EntityManager entityManager;

    private Integer crearAsignacion(
            LocalDate vigenciaInicio,
            LocalDate vigenciaFin) {

        Docente docente = new Docente();
        docente.setIdDocente("TEST-DOC-09");
        docente.setNombres("Carlos");
        docente.setApellidos("Moyano");
        docente.setCorreo("docente-test@email.com");
        docente.setEstado("ACTIVO");
        docente.setAreaAcademica("Ingeniería");

        entityManager.persist(docente);
        entityManager.flush();

        PlanEstudio plan = new PlanEstudio();
        plan.setCodigo("PLAN-TEST");
        plan.setVigenciaInicio(LocalDate.of(2025, 1, 1));
        plan.setVigenciaFin(LocalDate.of(2027, 12, 31));

        entityManager.persist(plan);
        entityManager.flush();

        Nivel nivel = new Nivel();
        nivel.setIdPlan(plan.getIdPlan());
        nivel.setNumero((short) 1);
        nivel.setNombre("Primer nivel");

        entityManager.persist(nivel);
        entityManager.flush();

        Asignatura asignatura = new Asignatura();
        asignatura.setIdNivel(nivel.getIdNivel());
        asignatura.setCodigo("ASIG-TEST");
        asignatura.setNombre("Programación");
        asignatura.setCargaHoraria(4);

        entityManager.persist(asignatura);
        entityManager.flush();

        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setCodigo("PER-TEST");
        periodo.setFechaInicio(LocalDate.of(2026, 1, 1));
        periodo.setFechaFin(LocalDate.of(2026, 12, 31));
        periodo.setEstado("ACTIVO");

        entityManager.persist(periodo);
        entityManager.flush();

        Grupo grupo = new Grupo();
        grupo.setIdAsignatura(asignatura.getIdAsignatura());
        grupo.setIdPeriodo(periodo.getIdPeriodo());
        grupo.setCodigo("A");
        grupo.setModalidad("PRESENCIAL");
        grupo.setCupo(30);
        grupo.setCuposDisponibles(25);
        grupo.setVersionEvaluacion(0);

        entityManager.persist(grupo);
        entityManager.flush();

        AsignacionDocente asignacion = new AsignacionDocente();
        asignacion.setIdGrupo(grupo.getIdGrupo());
        asignacion.setIdDocente(docente.getIdDocente());
        asignacion.setRol("TITULAR");
        asignacion.setVigenciaInicio(vigenciaInicio);
        asignacion.setVigenciaFin(vigenciaFin);

        entityManager.persist(asignacion);
        entityManager.flush();

        return periodo.getIdPeriodo();
    }

    @Test
    void consultaGruposCuandoLaAsignacionCoincideConElPeriodo() {

        Integer idPeriodo = crearAsignacion(
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 11, 30));

        List<GrupoDocenteResponse> grupos =
                repository.consultarGruposPorDocenteYPeriodo(
                        "TEST-DOC-09", idPeriodo);

        assertThat(grupos).hasSize(1);

        assertThat(grupos.get(0).codigoGrupo()).isEqualTo("A");
        assertThat(grupos.get(0).nombreAsignatura())
                .isEqualTo("Programación");
        assertThat(grupos.get(0).codigoPeriodo())
                .isEqualTo("PER-TEST");
        assertThat(grupos.get(0).rol()).isEqualTo("TITULAR");
    }

    @Test
    void noConsultaGruposCuandoLaAsignacionNoCoincideConElPeriodo() {

        Integer idPeriodo = crearAsignacion(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 12, 31));

        List<GrupoDocenteResponse> grupos =
                repository.consultarGruposPorDocenteYPeriodo(
                        "TEST-DOC-09", idPeriodo);

        assertThat(grupos).isEmpty();
    }
}
