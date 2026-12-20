
package ec.edu.ups.gestioneducativa.personas.repository;

import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.dao.DataIntegrityViolationException;
import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import ec.edu.ups.gestioneducativa.matricula.model.Matricula;
import ec.edu.ups.gestioneducativa.seguridad.model.Perfil;
import ec.edu.ups.gestioneducativa.seguridad.model.Usuario;

import jakarta.persistence.EntityManager;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EstudianteRepositoryTest {

    @Autowired
    private EstudianteRepository repository;

    @Autowired
    private EntityManager entityManager;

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

    private void crearMatriculaActiva(String idEstudiante) {

        Perfil perfil = new Perfil("PERFIL-TEST");

        entityManager.persist(perfil);
        entityManager.flush();

        Usuario usuario = new Usuario();
        usuario.setIdPerfil(perfil.getIdPerfil());
        usuario.setIdentificador("usuario-test");
        usuario.setNombre("Usuario de prueba");
        usuario.setCorreo("usuario-test@email.com");
        usuario.setHashContrasena("hash-test");
        usuario.setActivo(true);

        entityManager.persist(usuario);
        entityManager.flush();

        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setCodigo("PERIODO-TEST");
        periodo.setFechaInicio(LocalDate.of(2026, 1, 1));
        periodo.setFechaFin(LocalDate.of(2026, 12, 31));
        periodo.setEstado("ACTIVO");

        entityManager.persist(periodo);
        entityManager.flush();

        Matricula matricula = new Matricula();
        matricula.setNumero("MATRICULA-TEST");
        matricula.setIdEstudiante(idEstudiante);
        matricula.setIdPeriodo(periodo.getIdPeriodo());
        matricula.setIdUsuario(usuario.getIdUsuario());
        matricula.setFecha(LocalDate.of(2026, 1, 15));

        entityManager.persist(matricula);
        entityManager.flush();
    }

    private void crearMatriculaInactiva(String idEstudiante) {

        Perfil perfil = new Perfil("PERFIL-TEST-INACTIVO");

        entityManager.persist(perfil);
        entityManager.flush();

        Usuario usuario = new Usuario();
        usuario.setIdPerfil(perfil.getIdPerfil());
        usuario.setIdentificador("usuario-test-inactivo");
        usuario.setNombre("Usuario de prueba");
        usuario.setCorreo("usuario-test-inactivo@email.com");
        usuario.setHashContrasena("hash-test");
        usuario.setActivo(true);

        entityManager.persist(usuario);
        entityManager.flush();

        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setCodigo("PERIODO-TEST-INACTIVO");
        periodo.setFechaInicio(LocalDate.of(2025, 1, 1));
        periodo.setFechaFin(LocalDate.of(2025, 12, 31));
        periodo.setEstado("INACTIVO");

        entityManager.persist(periodo);
        entityManager.flush();

        Matricula matricula = new Matricula();
        matricula.setNumero("MATRICULA-TEST-INACTIVA");
        matricula.setIdEstudiante(idEstudiante);
        matricula.setIdPeriodo(periodo.getIdPeriodo());
        matricula.setIdUsuario(usuario.getIdUsuario());
        matricula.setFecha(LocalDate.of(2025, 1, 15));

        entityManager.persist(matricula);
        entityManager.flush();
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

    @Test
    void cuentaMatriculasDePeriodoActivo() {

        Estudiante estudiante = crearEstudiante(
                "TEST-EST-08", "0101234571", null, null);

        repository.saveAndFlush(estudiante);

        crearMatriculaActiva(estudiante.getIdEstudiante());

        long cantidad = repository.contarMatriculasEnPeriodoActivo(
                estudiante.getIdEstudiante());

        assertThat(cantidad).isEqualTo(1);
    }

    @Test
    void noCuentaMatriculasDePeriodoInactivo() {

        Estudiante estudiante = crearEstudiante(
                "TEST-EST-09", "0101234572", null, null);

        repository.saveAndFlush(estudiante);

        crearMatriculaInactiva(estudiante.getIdEstudiante());

        long cantidad = repository.contarMatriculasEnPeriodoActivo(
                estudiante.getIdEstudiante());

        assertThat(cantidad).isZero();
    }
}
