package ec.edu.ups.gestioneducativa.personas.controller;

import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.personas.dto.CrearDocenteRequest;
import ec.edu.ups.gestioneducativa.personas.model.Docente;
import ec.edu.ups.gestioneducativa.personas.service.DocenteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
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
}