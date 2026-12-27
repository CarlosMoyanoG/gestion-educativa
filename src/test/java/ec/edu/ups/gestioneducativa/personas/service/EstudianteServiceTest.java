
package ec.edu.ups.gestioneducativa.personas.service;

import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import ec.edu.ups.gestioneducativa.personas.repository.EstudianteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.personas.dto.FichaEstudianteResponse;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EstudianteServiceTest {

    private EstudianteRepository repository;
    private EstudianteService service;

    @BeforeEach
    void setUp() {
        repository = mock(EstudianteRepository.class);
        service = new EstudianteService(repository);
    }

    private Estudiante crearEstudiante() {
        Estudiante estudiante = new Estudiante();
        estudiante.setIdEstudiante("EST-001");
        estudiante.setNombres("Juan");
        estudiante.setApellidos("Perez");
        estudiante.setFechaNacimiento(LocalDate.of(2005, 5, 10));
        estudiante.setCorreo("juan@email.com");
        estudiante.setCedula("0101234567");
        return estudiante;
    }

    @Test
    void registraEstudianteCorrectamente() {
        Estudiante estudiante = crearEstudiante();

        when(repository.save(any(Estudiante.class)))
                .thenReturn(estudiante);

        Estudiante resultado = service.registrarEstudiante(estudiante);

        assertThat(resultado.getIdEstudiante()).isEqualTo("EST-001");
        assertThat(resultado.getNombres()).isEqualTo("Juan");

        verify(repository).save(estudiante);
    }

    @Test
    void rechazaIdentificadorVacio() {
        Estudiante estudiante = crearEstudiante();
        estudiante.setIdEstudiante(" ");

        assertThatThrownBy(() -> service.registrarEstudiante(estudiante))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaEstudianteSinContacto() {
        Estudiante estudiante = crearEstudiante();
        estudiante.setCorreo(" ");
        estudiante.setTelefono(null);

        assertThatThrownBy(() -> service.registrarEstudiante(estudiante))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaEstudianteSinDocumento() {
        Estudiante estudiante = crearEstudiante();
        estudiante.setCedula(null);

        assertThatThrownBy(() -> service.registrarEstudiante(estudiante))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaIdentificadorDuplicado() {
        Estudiante estudiante = crearEstudiante();

        when(repository.existsById("EST-001")).thenReturn(true);

        assertThatThrownBy(() -> service.registrarEstudiante(estudiante))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void rechazaCedulaDuplicada() {
        Estudiante estudiante = crearEstudiante();

        when(repository.existsByCedula("0101234567")).thenReturn(true);

        assertThatThrownBy(() -> service.registrarEstudiante(estudiante))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void rechazaDocumentoAlternativoDuplicado() {
        Estudiante estudiante = crearEstudiante();
        estudiante.setCedula(null);
        estudiante.setTipoDocumento("PASAPORTE");
        estudiante.setNumeroDocumento("AB123456");

        when(repository.existsByTipoDocumentoAndNumeroDocumento(
                "PASAPORTE", "AB123456")).thenReturn(true);

        assertThatThrownBy(() -> service.registrarEstudiante(estudiante))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void buscaEstudiantesPorApellidos() {
        Estudiante estudiante = crearEstudiante();

        when(repository.findByApellidosContainingIgnoreCase("Perez"))
                .thenReturn(List.of(estudiante));

        when(repository.contarMatriculasEnPeriodoActivo("EST-001"))
                .thenReturn(1L);

        List<FichaEstudianteResponse> resultado =
                service.buscarPorApellidos("Perez");

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).idEstudiante()).isEqualTo("EST-001");
        assertThat(resultado.get(0).apellidos()).isEqualTo("Perez");
        assertThat(resultado.get(0).estadoInscripcion())
                .isEqualTo("INSCRITO");

        verify(repository)
                .findByApellidosContainingIgnoreCase("Perez");
    }

    @Test
    void rechazaBusquedaSinApellidos() {
        assertThatThrownBy(() -> service.buscarPorApellidos(" "))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void consultaFichaConMatriculaActiva() {
        Estudiante estudiante = crearEstudiante();

        when(repository.findById("EST-001"))
                .thenReturn(Optional.of(estudiante));

        when(repository.contarMatriculasEnPeriodoActivo("EST-001"))
                .thenReturn(1L);

        FichaEstudianteResponse resultado =
                service.consultarFicha("EST-001");

        assertThat(resultado.idEstudiante()).isEqualTo("EST-001");
        assertThat(resultado.nombres()).isEqualTo("Juan");
        assertThat(resultado.estadoInscripcion()).isEqualTo("INSCRITO");
    }

    @Test
    void consultaFichaSinMatriculaActiva() {
        Estudiante estudiante = crearEstudiante();

        when(repository.findById("EST-001"))
                .thenReturn(Optional.of(estudiante));

        when(repository.contarMatriculasEnPeriodoActivo("EST-001"))
                .thenReturn(0L);

        FichaEstudianteResponse resultado =
                service.consultarFicha("EST-001");

        assertThat(resultado.estadoInscripcion())
                .isEqualTo("SIN MATRÍCULA");
    }

    @Test
    void rechazaConsultaDeEstudianteInexistente() {
        when(repository.findById("EST-999"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.consultarFicha("EST-999"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void rechazaRegistroConEstudianteNulo() {
        assertThatThrownBy(() -> service.registrarEstudiante(null))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaNombresVacios() {
        Estudiante estudiante = crearEstudiante();
        estudiante.setNombres(" ");

        assertThatThrownBy(() -> service.registrarEstudiante(estudiante))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaApellidosVacios() {
        Estudiante estudiante = crearEstudiante();
        estudiante.setApellidos(" ");

        assertThatThrownBy(() -> service.registrarEstudiante(estudiante))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaFechaNacimientoNula() {
        Estudiante estudiante = crearEstudiante();
        estudiante.setFechaNacimiento(null);

        assertThatThrownBy(() -> service.registrarEstudiante(estudiante))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaEstudianteSinDocumentoDeIdentificacion() {
        Estudiante estudiante = crearEstudiante();
        estudiante.setCedula(null);
        estudiante.setTipoDocumento(null);
        estudiante.setNumeroDocumento(null);

        assertThatThrownBy(() -> service.registrarEstudiante(estudiante))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaDocumentoAlternativoIncompleto() {
        Estudiante estudiante = crearEstudiante();
        estudiante.setCedula(null);
        estudiante.setTipoDocumento("PASAPORTE");
        estudiante.setNumeroDocumento(null);

        assertThatThrownBy(() -> service.registrarEstudiante(estudiante))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void buscaApellidosSinResultados() {
        when(repository.findByApellidosContainingIgnoreCase("Inexistente"))
                .thenReturn(List.of());

        List<FichaEstudianteResponse> resultado =
                service.buscarPorApellidos("Inexistente");

        assertThat(resultado).isEmpty();
    }

    @Test
    void rechazaConsultaFichaConIdentificadorVacio() {
        assertThatThrownBy(() -> service.consultarFicha(" "))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void convierteDatosOpcionalesVaciosEnNulosAlRegistrar() {
        Estudiante estudiante = crearEstudiante();
        estudiante.setTelefono(" ");
        estudiante.setCorreo("juan@email.com");

        when(repository.save(any(Estudiante.class)))
                .thenReturn(estudiante);

        service.registrarEstudiante(estudiante);

        assertThat(estudiante.getTelefono()).isNull();
        assertThat(estudiante.getCorreo()).isEqualTo("juan@email.com");
        verify(repository).save(estudiante);
    }
}
