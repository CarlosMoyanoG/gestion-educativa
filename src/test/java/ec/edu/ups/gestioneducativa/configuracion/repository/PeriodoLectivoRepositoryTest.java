
package ec.edu.ups.gestioneducativa.configuracion.repository;

import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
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
class PeriodoLectivoRepositoryTest {

    @Autowired
    private PeriodoLectivoRepository repository;

    @Test
    void guardaYRecuperaPeriodoLectivo() {
        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setCodigo("TEST-PER-01");
        periodo.setFechaInicio(LocalDate.of(2026, 1, 1));
        periodo.setFechaFin(LocalDate.of(2026, 6, 30));
        periodo.setEstado("ACTIVO");

        PeriodoLectivo guardado = repository.saveAndFlush(periodo);

        assertThat(guardado.getIdPeriodo()).isNotNull();

        PeriodoLectivo recuperado = repository.findByCodigo("TEST-PER-01")
                .orElseThrow();

        assertThat(recuperado.getCodigo()).isEqualTo("TEST-PER-01");
        assertThat(recuperado.getFechaInicio())
                .isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(recuperado.getFechaFin())
                .isEqualTo(LocalDate.of(2026, 6, 30));
        assertThat(recuperado.getEstado()).isEqualTo("ACTIVO");
    }

    @Test
    void rechazaCodigosDuplicadosEnBaseDeDatos() {
        PeriodoLectivo primero = new PeriodoLectivo();
        primero.setCodigo("TEST-PER-02");
        primero.setFechaInicio(LocalDate.of(2026, 1, 1));
        primero.setFechaFin(LocalDate.of(2026, 6, 30));
        primero.setEstado("ACTIVO");

        repository.saveAndFlush(primero);

        PeriodoLectivo segundo = new PeriodoLectivo();
        segundo.setCodigo("TEST-PER-02");
        segundo.setFechaInicio(LocalDate.of(2026, 7, 1));
        segundo.setFechaFin(LocalDate.of(2026, 12, 31));
        segundo.setEstado("INACTIVO");

        assertThatThrownBy(() -> repository.saveAndFlush(segundo))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void consultaPeriodosPorEstado() {
        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setCodigo("TEST-PER-03");
        periodo.setFechaInicio(LocalDate.of(2026, 1, 1));
        periodo.setFechaFin(LocalDate.of(2026, 6, 30));
        periodo.setEstado("ACTIVO");

        repository.saveAndFlush(periodo);

        assertThat(repository.findByEstado("ACTIVO"))
                .extracting(PeriodoLectivo::getCodigo)
                .contains("TEST-PER-03");
    }

        @Test
    void rechazaPeriodosConFechasInvertidasEnBaseDeDatos() {
        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setCodigo("TEST-PER-04");
        periodo.setFechaInicio(LocalDate.of(2026, 12, 31));
        periodo.setFechaFin(LocalDate.of(2026, 1, 1));
        periodo.setEstado("ACTIVO");

        assertThatThrownBy(() -> repository.saveAndFlush(periodo))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
