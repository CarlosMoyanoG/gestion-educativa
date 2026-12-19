
package ec.edu.ups.gestioneducativa.personas.repository;

import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EstudianteRepositoryTest {

    @Autowired
    private EstudianteRepository repository;

    private Estudiante crearEstudiante(
            String id, String cedula, String tipo, String numero) {

        Estudiante estudiante = new Estudiante();
        estudiante.setIdEstudiante(id);
        estudiante.setNombres("Juan");
        estudiante.setApellidos("Perez");
        estudiante.setFechaNacimiento(LocalDate.of(2005, 5, 10));
        estudiante.setCorreo("juan" + id + "@email.com");
        estudiante.setCedula(cedula);
        estudiante.setTipoDocumento(tipo);
        estudiante.setNumeroDocumento(numero);

        return estudiante;
    }

    @Test
    void guardaYRecuperaEstudiante() {
        Estudiante estudiante = crearEstudiante(
                "TEST-EST-01", "0101234567", null, null);

        repository.saveAndFlush(estudiante);

        Estudiante recuperado = repository.findById("TEST-EST-01")
                .orElseThrow();

        assertThat(recuperado.getNombres()).isEqualTo("Juan");
        assertThat(recuperado.getCedula()).isEqualTo("0101234567");
    }

    @Test
    void rechazaCedulasDuplicadasEnBaseDeDatos() {
        repository.saveAndFlush(crearEstudiante(
                "TEST-EST-02", "0101234568", null, null));

        assertThatThrownBy(() -> repository.saveAndFlush(
                crearEstudiante("TEST-EST-03", "0101234568", null, null)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rechazaDocumentosAlternativosDuplicadosEnBaseDeDatos() {
        repository.saveAndFlush(crearEstudiante(
                "TEST-EST-04", null, "PASAPORTE", "AB123456"));

        assertThatThrownBy(() -> repository.saveAndFlush(
                crearEstudiante("TEST-EST-05", null, "PASAPORTE", "AB123456")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rechazaEstudiantesSinMedioDeContacto() {
        Estudiante estudiante = crearEstudiante(
                "TEST-EST-06", "0101234569", null, null);

        estudiante.setCorreo(null);
        estudiante.setTelefono(null);

        assertThatThrownBy(() -> repository.saveAndFlush(estudiante))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void permiteEstudianteConSoloTelefono() {
        Estudiante estudiante = crearEstudiante(
                "TEST-EST-07", "0101234570", null, null);

        estudiante.setCorreo(null);
        estudiante.setTelefono("0991234567");

        Estudiante guardado = repository.saveAndFlush(estudiante);

        assertThat(guardado.getIdEstudiante()).isEqualTo("TEST-EST-07");
    }
}
