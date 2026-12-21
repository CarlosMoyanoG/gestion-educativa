package ec.edu.ups.gestioneducativa.personas.service;

import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.configuracion.repository.PeriodoLectivoRepository;
import ec.edu.ups.gestioneducativa.personas.dto.CrearDocenteRequest;
import ec.edu.ups.gestioneducativa.personas.model.Docente;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.AsignacionDocenteRepository;
import ec.edu.ups.gestioneducativa.personas.repository.DocenteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocenteServiceTest {

    @Mock
    private DocenteRepository repository;

    @Mock
    private AsignacionDocenteRepository asignacionRepository;

    @Mock
    private PeriodoLectivoRepository periodoRepository;

    @InjectMocks
    private DocenteService service;

    private CrearDocenteRequest crearRequest() {
        return new CrearDocenteRequest(
                "DOC-001",
                "Carlos",
                "Moyano",
                "carlos@email.com",
                "ACTIVO",
                "Ingeniería",
                "0101234567"
        );
    }

    // RF-09: búsqueda por identificador

    @Test
    void buscaDocentePorIdentificador() {
        Docente docente = new Docente();
        docente.setIdDocente("DOC-001");
        docente.setNombres("Carlos");
        docente.setApellidos("Moyano");
        docente.setCorreo("carlos@email.com");
        docente.setEstado("ACTIVO");
        docente.setAreaAcademica("Ingeniería");
        docente.setCedula("0101234567");

        when(repository.findById("DOC-001"))
                .thenReturn(java.util.Optional.of(docente));

        var resultado = service.buscarPorIdentificador("DOC-001");

        assertThat(resultado.idDocente()).isEqualTo("DOC-001");
        assertThat(resultado.nombres()).isEqualTo("Carlos");
        assertThat(resultado.apellidos()).isEqualTo("Moyano");

        verify(repository).findById("DOC-001");
    }

    @Test
    void rechazaBusquedaPorIdentificadorVacio() {
        assertThatThrownBy(() -> service.buscarPorIdentificador(" "))
                .isInstanceOf(BusinessRuleException.class);

        verify(repository, never()).findById(anyString());
    }

    // RF-09: búsqueda por apellidos

    @Test
    void buscaDocentesPorApellidos() {
        Docente docente = new Docente();
        docente.setIdDocente("DOC-001");
        docente.setNombres("Carlos");
        docente.setApellidos("Moyano");
        docente.setCorreo("carlos@email.com");
        docente.setEstado("ACTIVO");
        docente.setAreaAcademica("Ingeniería");
        docente.setCedula("0101234567");

        when(repository.findByApellidosContainingIgnoreCase("Moyano"))
                .thenReturn(java.util.List.of(docente));

        var resultado = service.buscarPorApellidos("Moyano");

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).idDocente()).isEqualTo("DOC-001");
        assertThat(resultado.get(0).apellidos()).isEqualTo("Moyano");

        verify(repository).findByApellidosContainingIgnoreCase("Moyano");
    }

    @Test
    void rechazaBusquedaPorApellidosVacios() {
        assertThatThrownBy(() -> service.buscarPorApellidos(" "))
                .isInstanceOf(BusinessRuleException.class);

        verify(repository, never())
                .findByApellidosContainingIgnoreCase(anyString());
    }

    // RF-09: consulta de grupos por período

    @Test
    void consultaGruposDeDocentePorPeriodo() {
        when(repository.existsById("DOC-001")).thenReturn(true);
        when(periodoRepository.existsById(1)).thenReturn(true);

        when(asignacionRepository.consultarGruposPorDocenteYPeriodo(
                "DOC-001", 1))
                .thenReturn(java.util.List.of());

        var resultado = service.consultarGruposPorPeriodo("DOC-001", 1);

        assertThat(resultado).isEmpty();

        verify(repository).existsById("DOC-001");
        verify(periodoRepository).existsById(1);
        verify(asignacionRepository)
                .consultarGruposPorDocenteYPeriodo("DOC-001", 1);
    }

    @Test
    void rechazaConsultaDeGruposConIdentificadorVacio() {
        assertThatThrownBy(() ->
                service.consultarGruposPorPeriodo(" ", 1))
                .isInstanceOf(BusinessRuleException.class);

        verifyNoInteractions(asignacionRepository, periodoRepository);
    }

    @Test
    void rechazaConsultaDeGruposConPeriodoNulo() {
        assertThatThrownBy(() ->
                service.consultarGruposPorPeriodo("DOC-001", null))
                .isInstanceOf(BusinessRuleException.class);

        verifyNoInteractions(asignacionRepository, periodoRepository);
    }

    @Test
    void rechazaConsultaCuandoDocenteNoExiste() {
        when(repository.existsById("DOC-999")).thenReturn(false);

        assertThatThrownBy(() ->
                service.consultarGruposPorPeriodo("DOC-999", 1))
                .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(asignacionRepository);
        verifyNoInteractions(periodoRepository);
    }

    @Test
    void rechazaConsultaCuandoPeriodoNoExiste() {
        when(repository.existsById("DOC-001")).thenReturn(true);
        when(periodoRepository.existsById(99)).thenReturn(false);

        assertThatThrownBy(() ->
                service.consultarGruposPorPeriodo("DOC-001", 99))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository).existsById("DOC-001");
        verify(periodoRepository).existsById(99);
        verifyNoInteractions(asignacionRepository);
    }

    // RF-08: registro de docentes

    @Test
    void registraDocenteCorrectamente() {
        when(repository.existsById("DOC-001")).thenReturn(false);
        when(repository.existsByCedula("0101234567")).thenReturn(false);
        when(repository.save(any(Docente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Docente resultado = service.registrarDocente(crearRequest());

        assertThat(resultado.getIdDocente()).isEqualTo("DOC-001");
        assertThat(resultado.getNombres()).isEqualTo("Carlos");
        assertThat(resultado.getEstado()).isEqualTo("ACTIVO");

        verify(repository).save(any(Docente.class));
    }

    @Test
    void rechazaSolicitudNula() {
        assertThatThrownBy(() -> service.registrarDocente(null))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaIdentificadorVacio() {
        CrearDocenteRequest request = new CrearDocenteRequest(
                " ", "Carlos", "Moyano", "carlos@email.com",
                "ACTIVO", "Ingeniería", "0101234567"
        );

        assertThatThrownBy(() -> service.registrarDocente(request))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaCorreoVacio() {
        CrearDocenteRequest request = new CrearDocenteRequest(
                "DOC-001", "Carlos", "Moyano", " ",
                "ACTIVO", "Ingeniería", "0101234567"
        );

        assertThatThrownBy(() -> service.registrarDocente(request))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaEstadoNoPermitido() {
        CrearDocenteRequest request = new CrearDocenteRequest(
                "DOC-001", "Carlos", "Moyano", "carlos@email.com",
                "PENDIENTE", "Ingeniería", "0101234567"
        );

        assertThatThrownBy(() -> service.registrarDocente(request))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaAreaAcademicaVacia() {
        CrearDocenteRequest request = new CrearDocenteRequest(
                "DOC-001", "Carlos", "Moyano", "carlos@email.com",
                "ACTIVO", " ", "0101234567"
        );

        assertThatThrownBy(() -> service.registrarDocente(request))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void permiteRegistrarDocenteSinCedula() {
        CrearDocenteRequest request = new CrearDocenteRequest(
                "DOC-002", "Carlos", "Moyano", "carlos@email.com",
                "ACTIVO", "Ingeniería", null
        );

        when(repository.existsById("DOC-002")).thenReturn(false);
        when(repository.save(any(Docente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Docente resultado = service.registrarDocente(request);

        assertThat(resultado.getCedula()).isNull();
    }

    @Test
    void rechazaIdentificadorDuplicado() {
        when(repository.existsById("DOC-001")).thenReturn(true);

        assertThatThrownBy(() -> service.registrarDocente(crearRequest()))
                .isInstanceOf(ConflictException.class);

        verify(repository, never()).save(any(Docente.class));
    }

    @Test
    void rechazaCedulaDuplicada() {
        when(repository.existsById("DOC-001")).thenReturn(false);
        when(repository.existsByCedula("0101234567")).thenReturn(true);

        assertThatThrownBy(() -> service.registrarDocente(crearRequest()))
                .isInstanceOf(ConflictException.class);

        verify(repository, never()).save(any(Docente.class));
    }

    @Test
    void eliminaEspaciosExterioresAntesDeGuardarYComprobarDuplicados() {
        CrearDocenteRequest request = new CrearDocenteRequest(
                " DOC-003 ", " Carlos ", " Moyano ",
                " carlos@email.com ", "ACTIVO",
                " Ingeniería ", " 0101234568 "
        );

        when(repository.existsById("DOC-003")).thenReturn(false);
        when(repository.existsByCedula("0101234568")).thenReturn(false);
        when(repository.save(any(Docente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Docente resultado = service.registrarDocente(request);

        assertThat(resultado.getIdDocente()).isEqualTo("DOC-003");
        assertThat(resultado.getCedula()).isEqualTo("0101234568");
        assertThat(resultado.getNombres()).isEqualTo("Carlos");

        verify(repository).existsById("DOC-003");
        verify(repository).existsByCedula("0101234568");
    }
}
