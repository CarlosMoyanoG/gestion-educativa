
package ec.edu.ups.gestioneducativa.personas.controller;

import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.personas.dto.CrearEstudianteRequest;
import ec.edu.ups.gestioneducativa.personas.dto.FichaEstudianteResponse;
import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import ec.edu.ups.gestioneducativa.personas.service.EstudianteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EstudianteControllerTest {

    private EstudianteService service;
    private SeguridadContract seguridad;
    private EstudianteController controller;

    @BeforeEach
    void setUp() {
        service = mock(EstudianteService.class);
        seguridad = mock(SeguridadContract.class);
        controller = new EstudianteController(service, seguridad);
    }

    @Test
    void registraEstudianteCuandoUsuarioEstaAutorizado() {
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

        when(seguridad.autorizado("personas", "crear"))
                .thenReturn(true);

        ResponseEntity<Void> respuesta =
                controller.registrarEstudiante(request);

        assertThat(respuesta.getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        verify(service).registrarEstudiante(any(Estudiante.class));
    }

    @Test
    void rechazaRegistroCuandoUsuarioNoEstaAutorizado() {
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

        when(seguridad.autorizado("personas", "crear"))
                .thenReturn(false);

        ResponseEntity<Void> respuesta =
                controller.registrarEstudiante(request);

        assertThat(respuesta.getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);

        verify(service, never()).registrarEstudiante(any(Estudiante.class));
    }

    @Test
    void buscaEstudiantesPorApellidosCuandoUsuarioEstaAutorizado() {
        FichaEstudianteResponse ficha = new FichaEstudianteResponse(
                "EST-001",
                "Juan",
                "Perez",
                LocalDate.of(2005, 5, 10),
                "juan@email.com",
                null,
                "0101234567",
                null,
                null,
                "INSCRITO"
        );

        when(seguridad.autorizado("personas", "leer")).thenReturn(true);
        when(service.buscarPorApellidos("Perez")).thenReturn(List.of(ficha));

        ResponseEntity<List<FichaEstudianteResponse>> respuesta =
                controller.buscarPorApellidos("Perez");

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuesta.getBody()).containsExactly(ficha);

        verify(service).buscarPorApellidos("Perez");
    }

    @Test
    void rechazaBusquedaCuandoUsuarioNoEstaAutorizado() {
        when(seguridad.autorizado("personas", "leer")).thenReturn(false);

        ResponseEntity<List<FichaEstudianteResponse>> respuesta =
            controller.buscarPorApellidos("Perez");

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        verify(service, never()).buscarPorApellidos(anyString());
    }

    @Test
    void consultaFichaCuandoUsuarioEstaAutorizado() {
        FichaEstudianteResponse ficha = new FichaEstudianteResponse(
            "EST-001",
            "Juan",
            "Perez",
            LocalDate.of(2005, 5, 10),
            "juan@email.com",
            null,
            "0101234567",
            null,
            null,
            "INSCRITO"
        );

        when(seguridad.autorizado("personas", "leer")).thenReturn(true);
        when(service.consultarFicha("EST-001")).thenReturn(ficha);

        ResponseEntity<FichaEstudianteResponse> respuesta =
                controller.consultarFicha("EST-001");

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuesta.getBody()).isEqualTo(ficha);

        verify(service).consultarFicha("EST-001");
    }

    @Test
    void rechazaConsultaFichaCuandoUsuarioNoEstaAutorizado() {
        when(seguridad.autorizado("personas", "leer")).thenReturn(false);

        ResponseEntity<FichaEstudianteResponse> respuesta =
                controller.consultarFicha("EST-001");

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        verify(service, never()).consultarFicha(anyString());
    }
}
