
package ec.edu.ups.gestioneducativa.configuracion.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class CrearPeriodoRequestTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory()
                .getValidator();
    }

    @Test
    void aceptaDatosCorrectos() {
        CrearPeriodoRequest request = new CrearPeriodoRequest(
                "2026-1",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                "ACTIVO"
        );

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void rechazaCodigoVacio() {
        CrearPeriodoRequest request = new CrearPeriodoRequest(
                " ",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                "ACTIVO"
        );

        assertThat(validator.validate(request)).isNotEmpty();
    }

    @Test
    void rechazaCodigoMayorAQuinceCaracteres() {
        CrearPeriodoRequest request = new CrearPeriodoRequest(
                "CODIGO-PERIODO-2026",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                "ACTIVO"
        );

        assertThat(validator.validate(request)).isNotEmpty();
    }

    @Test
    void rechazaFechasNulas() {
        CrearPeriodoRequest request = new CrearPeriodoRequest(
                "2026-1",
                null,
                null,
                "ACTIVO"
        );

        assertThat(validator.validate(request)).hasSize(2);
    }

    @Test
    void rechazaEstadoInvalido() {
        CrearPeriodoRequest request = new CrearPeriodoRequest(
                "2026-1",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                "PENDIENTE"
        );

        assertThat(validator.validate(request)).isNotEmpty();
    }
}
