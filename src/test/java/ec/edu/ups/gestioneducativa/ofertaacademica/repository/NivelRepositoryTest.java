package ec.edu.ups.gestioneducativa.ofertaacademica.repository;

import ec.edu.ups.gestioneducativa.ofertaacademica.model.Nivel;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.PlanEstudio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class NivelRepositoryTest {

    @Autowired
    private NivelRepository repository;

    @Autowired
    private PlanEstudioRepository planRepository;

    @Test
    void guardaYRecuperaNivel() {
        PlanEstudio plan = crearPlan("TEST-NIVEL-01");
        plan = planRepository.saveAndFlush(plan);

        Nivel nivel = new Nivel();
        nivel.setIdPlan(plan.getIdPlan());
        nivel.setNumero((short) 1);
        nivel.setNombre("Primero");

        Nivel guardado = repository.saveAndFlush(nivel);

        assertThat(guardado.getIdNivel()).isNotNull();

        Nivel recuperado = repository.findById(guardado.getIdNivel())
                .orElseThrow();

        assertThat(recuperado.getIdPlan()).isEqualTo(plan.getIdPlan());
        assertThat(recuperado.getNumero()).isEqualTo((short) 1);
        assertThat(recuperado.getNombre()).isEqualTo("Primero");
    }

    @Test
    void rechazaNumerosDuplicadosDentroDelMismoPlan() {
        PlanEstudio plan = planRepository.saveAndFlush(
                crearPlan("TEST-NIVEL-02"));

        Nivel primero = new Nivel();
        primero.setIdPlan(plan.getIdPlan());
        primero.setNumero((short) 1);
        primero.setNombre("Primero");

        repository.saveAndFlush(primero);

        Nivel segundo = new Nivel();
        segundo.setIdPlan(plan.getIdPlan());
        segundo.setNumero((short) 1);
        segundo.setNombre("Nivel repetido");

        assertThatThrownBy(() -> repository.saveAndFlush(segundo))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void consultaSiExisteNumeroDentroDelPlan() {
        PlanEstudio plan = planRepository.saveAndFlush(
                crearPlan("TEST-NIVEL-03"));

        Nivel nivel = new Nivel();
        nivel.setIdPlan(plan.getIdPlan());
        nivel.setNumero((short) 2);
        nivel.setNombre("Segundo");

        repository.saveAndFlush(nivel);

        assertThat(repository.existsByIdPlanAndNumero(
                plan.getIdPlan(), (short) 2)).isTrue();

        assertThat(repository.existsByIdPlanAndNumero(
                plan.getIdPlan(), (short) 3)).isFalse();
    }

    @Test
    void rechazaNivelConPlanInexistente() {
        Nivel nivel = new Nivel();
        nivel.setIdPlan(999999);
        nivel.setNumero((short) 1);
        nivel.setNombre("Primero");

        assertThatThrownBy(() -> repository.saveAndFlush(nivel))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private PlanEstudio crearPlan(String codigo) {
        PlanEstudio plan = new PlanEstudio();
        plan.setCodigo(codigo);
        plan.setVigenciaInicio(LocalDate.of(2026, 1, 1));
        plan.setVigenciaFin(LocalDate.of(2030, 12, 31));
        return plan;
    }
}