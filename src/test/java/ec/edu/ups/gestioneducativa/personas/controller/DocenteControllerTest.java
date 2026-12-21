package ec.edu.ups.gestioneducativa.personas.controller;

import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.personas.dto.CrearDocenteRequest;
import ec.edu.ups.gestioneducativa.personas.dto.FichaDocenteResponse;
import ec.edu.ups.gestioneducativa.personas.dto.GrupoDocenteResponse;
import ec.edu.ups.gestioneducativa.personas.service.DocenteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class DocenteControllerTest {

    private DocenteService service;
    private SeguridadContract seguridad;
    private DocenteController controller;

    @BeforeEach
    void setUp() {
        service = mock(DocenteService.class);
        seguridad = mock(SeguridadContract.class);
        controller = new DocenteController(service, seguridad);
    }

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

    // RF-08: registro de docentes

    @Test
    void registraDocenteCuandoUsuarioEstaAutorizado() {
        CrearDocenteRequest request = crearRequest();

        when(seguridad.autorizado("personas", "crear"))
                .thenReturn(true);

        ResponseEntity<Void> respuesta =
                controller.registrarDocente(request);

        assertThat(respuesta.getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        verify(service).registrarDocente(request);
    }

    @Test
    void rechazaRegistroCuandoUsuarioNoEstaAutorizado() {
        CrearDocenteRequest request = crearRequest();

        when(seguridad.autorizado("personas", "crear"))
                .thenReturn(false);

        ResponseEntity<Void> respuesta =
                controller.registrarDocente(request);

        assertThat(respuesta.getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);

        verify(service, never()).registrarDocente(any());
    }

    // RF-09: búsqueda por apellidos

    @Test
    void buscaDocentesPorApellidosCuandoUsuarioEstaAutorizado() {
        FichaDocenteResponse ficha = new FichaDocenteResponse(
                "DOC-001",
                "Carlos",
                "Moyano",
                "carlos@email.com",
                "ACTIVO",
                "Ingeniería",
                "0101234567"
        );

        when(seguridad.autorizado("personas", "leer"))
                .thenReturn(true);

        when(service.buscarPorApellidos("Moyano"))
                .thenReturn(List.of(ficha));

        ResponseEntity<List<FichaDocenteResponse>> respuesta =
                controller.buscarPorApellidos("Moyano");

        assertThat(respuesta.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        assertThat(respuesta.getBody()).hasSize(1);
        assertThat(respuesta.getBody().get(0).idDocente())
                .isEqualTo("DOC-001");

        verify(service).buscarPorApellidos("Moyano");
    }

    @Test
    void rechazaBusquedaPorApellidosCuandoUsuarioNoEstaAutorizado() {
        when(seguridad.autorizado("personas", "leer"))
                .thenReturn(false);

        ResponseEntity<List<FichaDocenteResponse>> respuesta =
                controller.buscarPorApellidos("Moyano");

        assertThat(respuesta.getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);

        verify(service, never()).buscarPorApellidos(anyString());
    }

    // RF-09: consulta de ficha por identificador

    @Test
    void consultaFichaPorIdentificadorCuandoUsuarioEstaAutorizado() {
        FichaDocenteResponse ficha = new FichaDocenteResponse(
                "DOC-001",
                "Carlos",
                "Moyano",
                "carlos@email.com",
                "ACTIVO",
                "Ingeniería",
                "0101234567"
        );

        when(seguridad.autorizado("personas", "leer"))
                .thenReturn(true);

        when(service.buscarPorIdentificador("DOC-001"))
                .thenReturn(ficha);

        ResponseEntity<FichaDocenteResponse> respuesta =
                controller.buscarPorIdentificador("DOC-001");

        assertThat(respuesta.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        assertThat(respuesta.getBody().idDocente())
                .isEqualTo("DOC-001");

        verify(service).buscarPorIdentificador("DOC-001");
    }

    @Test
    void rechazaConsultaDeFichaCuandoUsuarioNoEstaAutorizado() {
        when(seguridad.autorizado("personas", "leer"))
                .thenReturn(false);

        ResponseEntity<FichaDocenteResponse> respuesta =
                controller.buscarPorIdentificador("DOC-001");

        assertThat(respuesta.getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);

        verify(service, never()).buscarPorIdentificador(anyString());
    }

    // RF-09: consulta de grupos por período

    @Test
    void consultaGruposPorPeriodoCuandoUsuarioEstaAutorizado() {
        when(seguridad.autorizado("personas", "leer"))
                .thenReturn(true);

        when(service.consultarGruposPorPeriodo("DOC-001", 1))
                .thenReturn(List.of());

        ResponseEntity<List<GrupoDocenteResponse>> respuesta =
                controller.consultarGruposPorPeriodo("DOC-001", 1);

        assertThat(respuesta.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        assertThat(respuesta.getBody()).isEmpty();

        verify(service).consultarGruposPorPeriodo("DOC-001", 1);
    }

    @Test
    void rechazaConsultaDeGruposCuandoUsuarioNoEstaAutorizado() {
        when(seguridad.autorizado("personas", "leer"))
                .thenReturn(false);

        ResponseEntity<List<GrupoDocenteResponse>> respuesta =
                controller.consultarGruposPorPeriodo("DOC-001", 1);

        assertThat(respuesta.getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);

        verify(service, never())
                .consultarGruposPorPeriodo(anyString(), anyInt());
    }
}
