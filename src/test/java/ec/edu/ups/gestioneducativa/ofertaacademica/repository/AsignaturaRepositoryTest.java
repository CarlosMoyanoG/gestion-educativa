package ec.edu.ups.gestioneducativa.ofertaacademica.repository;

import ec.edu.ups.gestioneducativa.ofertaacademica.model.Asignatura;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Nivel;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.PlanEstudio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AsignaturaRepositoryTest {

    @Autowired
    private AsignaturaRepository repository;

    @Autowired
    private NivelRepository nivelRepository;

    @Autowired
    private PlanEstudioRepository planRepository;

    @Test
    void guardaYRecuperaAsignatura() {
        Nivel nivel = crearNivel("TEST-ASIG-01");

        Asignatura asignatura = new Asignatura();
        asignatura.setIdNivel(nivel.getIdNivel());
        asignatura.setCodigo("TEST-MAT-01");
        asignatura.setNombre("Matemáticas");
        asignatura.setCargaHoraria(120);

        Asignatura guardada = repository.saveAndFlush(asignatura);

        assertThat(guardada.getIdAsignatura()).isNotNull();

        Asignatura recuperada = repository.findById(guardada.getIdAsignatura())
                .orElseThrow();

        assertThat(recuperada.getIdNivel()).isEqualTo(nivel.getIdNivel());
        assertThat(recuperada.getCodigo()).isEqualTo("TEST-MAT-01");
        assertThat(recuperada.getNombre()).isEqualTo("Matemáticas");
        assertThat(recuperada.getCargaHoraria()).isEqualTo(120);
    }

    @Test
    void rechazaCodigosDuplicadosEnBaseDeDatos() {
        Nivel nivel = crearNivel("TEST-ASIG-02");

        Asignatura primera = crearAsignatura(
                nivel.getIdNivel(), "TEST-MAT-02", 100);

        repository.saveAndFlush(primera);

        Asignatura segunda = crearAsignatura(
                nivel.getIdNivel(), "TEST-MAT-02", 120);

        assertThatThrownBy(() -> repository.saveAndFlush(segunda))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rechazaCargasHorariasNoPositivasEnBaseDeDatos() {
        Nivel nivel = crearNivel("TEST-ASIG-03");

        Asignatura asignatura = crearAsignatura(
                nivel.getIdNivel(), "TEST-MAT-03", 0);

        assertThatThrownBy(() -> repository.saveAndFlush(asignatura))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rechazaAsignaturasConNivelInexistente() {
        Asignatura asignatura = crearAsignatura(
                999999, "TEST-MAT-04", 100);

        assertThatThrownBy(() -> repository.saveAndFlush(asignatura))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void consultaSiExisteCodigoDeAsignatura() {
        Nivel nivel = crearNivel("TEST-ASIG-05");

        repository.saveAndFlush(
                crearAsignatura(nivel.getIdNivel(), "TEST-MAT-05", 100));

        assertThat(repository.existsByCodigo("TEST-MAT-05")).isTrue();
        assertThat(repository.existsByCodigo("TEST-MAT-06")).isFalse();
    }

    @Test
    void buscaAsignaturasPorPlanYNivel() {
        Nivel nivel = crearNivel("TEST-ASIG-06");

        Asignatura primera = crearAsignatura(
                nivel.getIdNivel(), "TEST-MAT-06B", 120);

        Asignatura segunda = crearAsignatura(
                nivel.getIdNivel(), "TEST-MAT-06A", 100);

        repository.saveAndFlush(primera);
        repository.saveAndFlush(segunda);

        List<Asignatura> resultado = repository.buscarPorPlanYNivel(
                nivel.getIdPlan(),
                nivel.getIdNivel()
        );

        assertThat(resultado)
                .hasSize(2)
                .extracting(Asignatura::getCodigo)
                .containsExactly("TEST-MAT-06A", "TEST-MAT-06B");
    }

    private Nivel crearNivel(String codigoPlan) {
        PlanEstudio plan = new PlanEstudio();
        plan.setCodigo(codigoPlan);
        plan.setVigenciaInicio(LocalDate.of(2026, 1, 1));
        plan.setVigenciaFin(LocalDate.of(2030, 12, 31));

        PlanEstudio guardado = planRepository.saveAndFlush(plan);

        Nivel nivel = new Nivel();
        nivel.setIdPlan(guardado.getIdPlan());
        nivel.setNumero((short) 1);
        nivel.setNombre("Primero");

        return nivelRepository.saveAndFlush(nivel);
    }

    private Asignatura crearAsignatura(
            Integer idNivel, String codigo, Integer cargaHoraria) {
        Asignatura asignatura = new Asignatura();
        asignatura.setIdNivel(idNivel);
        asignatura.setCodigo(codigo);
        asignatura.setNombre("Asignatura de prueba");
        asignatura.setCargaHoraria(cargaHoraria);
        return asignatura;
    }
}