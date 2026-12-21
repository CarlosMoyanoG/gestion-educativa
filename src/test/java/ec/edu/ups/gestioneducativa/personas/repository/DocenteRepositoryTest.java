package ec.edu.ups.gestioneducativa.personas.repository;

import ec.edu.ups.gestioneducativa.personas.model.Docente;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE)
class DocenteRepositoryTest {

    @Autowired
    private DocenteRepository repository;

    private Docente crearDocente(
            String id, String cedula, String estado) {

        Docente docente = new Docente();
        docente.setIdDocente(id);
        docente.setNombres("Carlos");
        docente.setApellidos("Moyano");
        docente.setCorreo("carlos" + id + "@email.com");
        docente.setEstado(estado);
        docente.setAreaAcademica("Ingeniería");
        docente.setCedula(cedula);

        return docente;
    }

    @Test
    void guardaYRecuperaDocente() {
        repository.saveAndFlush(crearDocente(
                "TEST-DOC-01", "0101234567", "ACTIVO"));

        Docente recuperado = repository.findById("TEST-DOC-01")
                .orElseThrow();

        assertThat(recuperado.getNombres()).isEqualTo("Carlos");
        assertThat(recuperado.getEstado()).isEqualTo("ACTIVO");
        assertThat(recuperado.getCedula()).isEqualTo("0101234567");
    }

    @Test
    void rechazaCedulasDuplicadasEnBaseDeDatos() {
        repository.saveAndFlush(crearDocente(
                "TEST-DOC-02", "0101234568", "ACTIVO"));

        assertThatThrownBy(() -> repository.saveAndFlush(
                crearDocente("TEST-DOC-03", "0101234568", "ACTIVO")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void permiteRegistrarDocentesSinCedula() {
        repository.saveAndFlush(crearDocente(
                "TEST-DOC-04", null, "ACTIVO"));

        repository.saveAndFlush(crearDocente(
                "TEST-DOC-05", null, "INACTIVO"));

        assertThat(repository.findById("TEST-DOC-04")).isPresent();
        assertThat(repository.findById("TEST-DOC-05")).isPresent();
    }

    @Test
    void rechazaEstadosNoPermitidosEnBaseDeDatos() {
        assertThatThrownBy(() -> repository.saveAndFlush(
                crearDocente("TEST-DOC-06", null, "PENDIENTE")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void buscaDocentePorCedula() {
        repository.saveAndFlush(crearDocente(
                "TEST-DOC-07", "0101234569", "ACTIVO"));

        assertThat(repository.findByCedula("0101234569"))
                .isPresent()
                .get()
                .extracting(Docente::getIdDocente)
                .isEqualTo("TEST-DOC-07");
    }

    @Test
    void buscaDocentesPorApellidosIgnorandoMayusculas() {
    repository.saveAndFlush(crearDocente(
            "TEST-DOC-08", null, "ACTIVO"));

    assertThat(repository.findByApellidosContainingIgnoreCase("moya"))
            .hasSize(1)
            .extracting(Docente::getIdDocente)
            .containsExactly("TEST-DOC-08");
    }
}