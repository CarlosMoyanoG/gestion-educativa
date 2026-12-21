
package ec.edu.ups.gestioneducativa.configuracion.controller;

import ec.edu.ups.gestioneducativa.common.contract.PeriodoRef;
import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.configuracion.dto.CrearPeriodoRequest;
import ec.edu.ups.gestioneducativa.configuracion.service.PeriodoLectivoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class PeriodoLectivoControllerTest {

    private PeriodoLectivoService service;
    private SeguridadContract seguridad;
    private PeriodoLectivoController controller;

    @BeforeEach
    void setUp() {
        service = mock(PeriodoLectivoService.class);
        seguridad = mock(SeguridadContract.class);
        controller = new PeriodoLectivoController(service, seguridad);
    }

    @Test
    void registraPeriodoCuandoUsuarioEstaAutorizado() {
        LocalDate inicio = LocalDate.of(2026, 1, 1);
        LocalDate fin = LocalDate.of(2026, 6, 30);

        CrearPeriodoRequest request = new CrearPeriodoRequest(
                "2026-1", inicio, fin, "ACTIVO");

        PeriodoRef periodo = new PeriodoRef(
                1, "2026-1", inicio, fin, true);

        when(seguridad.autorizado("configuracion", "crear"))
                .thenReturn(true);

        when(service.registrarPeriodo("2026-1", inicio, fin, "ACTIVO"))
                .thenReturn(periodo);

        ResponseEntity<PeriodoRef> respuesta =
                controller.registrarPeriodo(request);

        assertThat(respuesta.getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        assertThat(respuesta.getBody())
                .isEqualTo(periodo);

        verify(service).registrarPeriodo(
                "2026-1", inicio, fin, "ACTIVO");
    }

    @Test
    void rechazaRegistroCuandoUsuarioNoEstaAutorizado() {
        CrearPeriodoRequest request = new CrearPeriodoRequest(
                "2026-1",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                "ACTIVO");

        when(seguridad.autorizado("configuracion", "crear"))
                .thenReturn(false);

        ResponseEntity<PeriodoRef> respuesta =
                controller.registrarPeriodo(request);

        assertThat(respuesta.getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);

        assertThat(respuesta.getBody()).isNull();

        verify(service, never()).registrarPeriodo(
                anyString(), any(), any(), anyString());
    }
}
