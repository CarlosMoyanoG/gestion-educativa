package ec.edu.ups.gestioneducativa.ofertaacademica.repository;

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
class PlanEstudioRepositoryTest {

    @Autowired
    private PlanEstudioRepository repository;

    @Test
    void guardaYRecuperaPlanEstudio() {
        PlanEstudio plan = new PlanEstudio();
        plan.setCodigo("TEST-PLAN-01");
        plan.setVigenciaInicio(LocalDate.of(2026, 1, 1));
        plan.setVigenciaFin(LocalDate.of(2030, 12, 31));

        PlanEstudio guardado = repository.saveAndFlush(plan);

        assertThat(guardado.getIdPlan()).isNotNull();

        PlanEstudio recuperado = repository.findById(guardado.getIdPlan())
                .orElseThrow();

        assertThat(recuperado.getCodigo()).isEqualTo("TEST-PLAN-01");
        assertThat(recuperado.getVigenciaInicio())
                .isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(recuperado.getVigenciaFin())
                .isEqualTo(LocalDate.of(2030, 12, 31));
    }

    @Test
    void rechazaCodigosDuplicadosEnBaseDeDatos() {
        PlanEstudio primero = new PlanEstudio();
        primero.setCodigo("TEST-PLAN-02");
        primero.setVigenciaInicio(LocalDate.of(2026, 1, 1));
        primero.setVigenciaFin(LocalDate.of(2030, 12, 31));

        repository.saveAndFlush(primero);

        PlanEstudio segundo = new PlanEstudio();
        segundo.setCodigo("TEST-PLAN-02");
        segundo.setVigenciaInicio(LocalDate.of(2027, 1, 1));
        segundo.setVigenciaFin(LocalDate.of(2031, 12, 31));

        assertThatThrownBy(() -> repository.saveAndFlush(segundo))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rechazaVigenciasInvertidasEnBaseDeDatos() {
        PlanEstudio plan = new PlanEstudio();
        plan.setCodigo("TEST-PLAN-03");
        plan.setVigenciaInicio(LocalDate.of(2030, 1, 1));
        plan.setVigenciaFin(LocalDate.of(2029, 1, 1));

        assertThatThrownBy(() -> repository.saveAndFlush(plan))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}