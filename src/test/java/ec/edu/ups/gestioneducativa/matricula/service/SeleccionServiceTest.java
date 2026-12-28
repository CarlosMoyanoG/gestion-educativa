package ec.edu.ups.gestioneducativa.matricula.service;

import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.common.exception.*;
import ec.edu.ups.gestioneducativa.matricula.dto.SeleccionRequest;
import ec.edu.ups.gestioneducativa.matricula.model.DetalleMatricula;
import ec.edu.ups.gestioneducativa.matricula.repository.DetalleMatriculaRepository;
import org.junit.jupiter.api.*;
import java.time.*;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

class SeleccionServiceTest {
    final OfertaAcademicaConsultaContract oferta = mock(OfertaAcademicaConsultaContract.class);
    final DetalleMatriculaRepository detalles = mock(DetalleMatriculaRepository.class);
    final LocalDate lunes = LocalDate.of(2026, 12, 14);
    SeleccionService servicio;
    final PeriodosConsultaContract periodos = mock(PeriodosConsultaContract.class);

    @BeforeEach
    void preparar() {
        var personas = mock(PersonasConsultaContract.class);
        when(personas.buscarEstudiante("E")).thenReturn(Optional.of(new EstudianteRef("E","1","A","B")));
        when(periodos.buscarPeriodo(1)).thenReturn(Optional.of(new PeriodoRef(1,"P",lunes,lunes.plusDays(30),true)));
        servicio = new SeleccionService(Optional.of(personas), Optional.of(periodos), Optional.of(oferta), detalles);
        grupo(1, 8, 0, 1, 1);
    }

    void grupo(int id, int hora, int inicio, int cupos, int periodo) {
        var sesion = new SesionRef(id * 10, id, 1, DayOfWeek.MONDAY, lunes.plusDays(inicio),
                lunes.plusDays(inicio + 6), LocalTime.of(hora,0), LocalTime.of(hora+2,0), true);
        when(oferta.buscarGrupo(id)).thenReturn(Optional.of(
                new GrupoRef(1,"A","A",id,"G",periodo,"P",cupos,List.of(sesion))));
    }

    void validar(Integer... ids) {
        servicio.validar(new SeleccionRequest("E",1,List.of(ids)));
    }

    @Test void estudianteInexistenteDetieneLaSeleccion() {
        var solicitud = new SeleccionRequest("OTRO", 1, List.of(1));
        assertThatThrownBy(() -> servicio.validar(solicitud))
                .isInstanceOf(ResourceNotFoundException.class).hasMessageContaining("Estudiante");
        verifyNoInteractions(periodos, detalles, oferta);
    }

    @Test void periodoInactivoImpideConsultarGrupos() {
        when(periodos.buscarPeriodo(1)).thenReturn(Optional.of(
                new PeriodoRef(1, "P", lunes, lunes.plusDays(30), false)));
        assertThatThrownBy(() -> validar(1))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("inactivo");
        verifyNoInteractions(detalles, oferta);
    }

    @Test void distingueCatalogoAusenteDeEstudianteInexistente() {
        var sinPersonas = new SeleccionService(Optional.empty(), Optional.of(periodos), Optional.of(oferta), detalles);
        assertThatThrownBy(() -> sinPersonas.validar(new SeleccionRequest("E", 1, List.of(1))))
                .isInstanceOf(SeleccionService.CatalogoNoDisponible.class);
        verifyNoInteractions(periodos, detalles, oferta);
    }

    @Test void aceptaConsecutivasYMismaAsignaturaSinFechaComunReal() {
        grupo(2,10,0,1,1);
        grupo(3,8,1,1,1);
        validar(1,2,3);
    }

    @Test void rechazaDuplicadosYCuposAgotados() {
        grupo(2,10,0,0,1);
        assertThatThrownBy(() -> validar(1,1)).isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> validar(2)).hasMessageContaining("Sin cupos");
    }

    @Test void identificaAmbasSesionesEnSeleccionYMatriculaExistente() {
        grupo(2,9,0,1,1);
        assertThatThrownBy(() -> validar(1,2)).hasMessageContaining("sesión 10").hasMessageContaining("sesión 20");
        var detalle = new DetalleMatricula();
        detalle.setIdGrupo(1);
        when(detalles.findByIdEstudianteAndIdPeriodo("E",1)).thenReturn(List.of(detalle));
        assertThatThrownBy(() -> validar(2)).hasMessageContaining("sesión 10");
        assertThatThrownBy(() -> validar(1)).hasMessageContaining("ya matriculado");
    }

    @Test void impideConsultarSeleccionAjenaAntesDeLeerCatalogos() {
        var seguridad = mock(SeguridadContract.class);
        when(seguridad.usuarioActual()).thenReturn(Optional.of(
                new UsuarioContexto(1, "usuario", "E", null, "Estudiante", Set.of("matricula:crear"))));
        var controlador = new ec.edu.ups.gestioneducativa.matricula.controller.SeleccionController(seguridad, servicio);
        assertThat(controlador.validar(new SeleccionRequest("OTRO", 1, List.of(1)))
                .getStatusCode().value()).isEqualTo(403);
        verifyNoInteractions(detalles);
    }

    @Test void rechazaOtroPeriodoYGrupoDesconocido() {
        grupo(2,10,0,1,2);
        assertThatThrownBy(() -> validar(2)).isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> validar(3)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test void periodoInexistenteNoConsultaGruposNiMatriculas() {
        var solicitud = new SeleccionRequest("E", 2, List.of(1));
        assertThatThrownBy(() -> servicio.validar(solicitud))
                .isInstanceOf(ResourceNotFoundException.class).hasMessageContaining("no encontrado");
        verifyNoInteractions(detalles, oferta);
    }
}
