
package ec.edu.ups.gestioneducativa.personas.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class CrearEstudianteRequestTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory()
                .getValidator();
    }

    @Test
    void aceptaDatosCorrectos() {
        CrearEstudianteRequest request = new CrearEstudianteRequest(
                "EST-001",
                "Juan",
                "Perez",
                LocalDate.of(2005, 5, 10),
                "juan@email.com",
                null,
                "0101234567",
                null,
                null
        );

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void rechazaIdentificadorVacio() {
        CrearEstudianteRequest request = new CrearEstudianteRequest(
                " ",
                "Juan",
                "Perez",
                LocalDate.of(2005, 5, 10),
                "juan@email.com",
                null,
                "0101234567",
                null,
                null
        );

        assertThat(validator.validate(request)).isNotEmpty();
    }

    @Test
    void rechazaNombresVacios() {
        CrearEstudianteRequest request = new CrearEstudianteRequest(
                "EST-001",
                " ",
                "Perez",
                LocalDate.of(2005, 5, 10),
                "juan@email.com",
                null,
                "0101234567",
                null,
                null
        );

        assertThat(validator.validate(request)).isNotEmpty();
    }

    @Test
    void rechazaApellidosVacios() {
        CrearEstudianteRequest request = new CrearEstudianteRequest(
                "EST-001",
                "Juan",
                " ",
                LocalDate.of(2005, 5, 10),
                "juan@email.com",
                null,
                "0101234567",
                null,
                null
        );

        assertThat(validator.validate(request)).isNotEmpty();
    }

    @Test
    void rechazaFechaNacimientoNula() {
        CrearEstudianteRequest request = new CrearEstudianteRequest(
                "EST-001",
                "Juan",
                "Perez",
                null,
                "juan@email.com",
                null,
                "0101234567",
                null,
                null
        );

        assertThat(validator.validate(request)).isNotEmpty();
    }

    @Test
    void rechazaIdentificadorDemasiadoLargo() {
        CrearEstudianteRequest request = new CrearEstudianteRequest(
                "IDENTIFICADOR-ESTUDIANTE-001",
                "Juan",
                "Perez",
                LocalDate.of(2005, 5, 10),
                "juan@email.com",
                null,
                "0101234567",
                null,
                null
        );

        assertThat(validator.validate(request)).isNotEmpty();
    }

    @Test
    void rechazaCorreoDemasiadoLargo() {
        CrearEstudianteRequest request = new CrearEstudianteRequest(
                "EST-001",
                "Juan",
                "Perez",
                LocalDate.of(2005, 5, 10),
                "a".repeat(121),
                null,
                "0101234567",
                null,
                null
        );

        assertThat(validator.validate(request)).isNotEmpty();
    }
}
