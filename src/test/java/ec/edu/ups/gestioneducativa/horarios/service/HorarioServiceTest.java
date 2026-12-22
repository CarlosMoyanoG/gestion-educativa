
package ec.edu.ups.gestioneducativa.horarios.service;

import ec.edu.ups.gestioneducativa.common.contract.GrupoRef;
import ec.edu.ups.gestioneducativa.common.contract.MatriculasConfirmadasContract;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import ec.edu.ups.gestioneducativa.configuracion.repository.PeriodoLectivoRepository;
import ec.edu.ups.gestioneducativa.horarios.dto.HorarioResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.AsignacionDocente;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Asignatura;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Sesion;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.AsignacionDocenteRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.GrupoRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.SesionRepository;
import ec.edu.ups.gestioneducativa.personas.repository.DocenteRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HorarioServiceTest {

    @Mock
    private MatriculasConfirmadasContract matriculasContract;

    @Mock
    private PeriodoLectivoRepository periodoRepository;

    @Mock
    private DocenteRepository docenteRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private AsignacionDocenteRepository asignacionDocenteRepository;

    @Mock
    private SesionRepository sesionRepository;

    @InjectMocks
    private HorarioService service;

    @Test
    void consultarHorarioEstudiante_deberiaIgnorarGruposDeOtroPeriodo() {
        GrupoRef grupoOtroPeriodo = new GrupoRef(
                10, "MAT01", "Matematicas",
                20, "G1", 2, "2026-B", 25, List.of()
        );

        when(periodoRepository.findById(1))
                .thenReturn(Optional.of(crearPeriodo()));

        when(matriculasContract.consultarGruposConfirmados("EST01", 1))
                .thenReturn(List.of(grupoOtroPeriodo));

        HorarioResponse resultado =
                service.consultarHorarioEstudiante("EST01", 1);

        assertTrue(resultado.sesiones().isEmpty());

        verify(sesionRepository, never()).findByIdGrupo(20);
    }

    @Test
    void consultarHorarioEstudiante_deberiaIgnorarSesionesFueraDelPeriodo() {
        PeriodoLectivo periodo = crearPeriodo();
        Grupo grupo = crearGrupo();

        GrupoRef grupoRef = new GrupoRef(
                10, "MAT01", "Matematicas",
                20, "G1", 1, "2026-A", 25, List.of()
        );

        Sesion sesionFueraPeriodo = crearSesion(
                grupo,
                102,
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 31)
        );

        when(periodoRepository.findById(1))
                .thenReturn(Optional.of(periodo));

        when(matriculasContract.consultarGruposConfirmados("EST01", 1))
                .thenReturn(List.of(grupoRef));

        when(sesionRepository.findByIdGrupo(20))
                .thenReturn(List.of(sesionFueraPeriodo));

        HorarioResponse resultado =
                service.consultarHorarioEstudiante("EST01", 1);

        assertTrue(resultado.sesiones().isEmpty());
    }

    @Test
    void consultarHorarioDocente_deberiaIgnorarAsignacionesFueraDelPeriodo() {
        PeriodoLectivo periodo = crearPeriodo();

        AsignacionDocente asignacion = crearAsignacion(
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 12, 31)
        );

        when(periodoRepository.findById(1))
                .thenReturn(Optional.of(periodo));

        when(docenteRepository.existsById("DOC01"))
                .thenReturn(true);

        when(asignacionDocenteRepository.findByIdDocente("DOC01"))
                .thenReturn(List.of(asignacion));

        HorarioResponse resultado =
                service.consultarHorarioDocente("DOC01", 1);

        assertTrue(resultado.sesiones().isEmpty());

        verify(grupoRepository, never()).findById(20);
    }

    @Test
    void consultarHorarioDocente_deberiaIgnorarGrupoInexistente() {
        PeriodoLectivo periodo = crearPeriodo();

        AsignacionDocente asignacion = crearAsignacion(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30)
        );

        when(periodoRepository.findById(1))
                .thenReturn(Optional.of(periodo));

        when(docenteRepository.existsById("DOC01"))
                .thenReturn(true);

        when(asignacionDocenteRepository.findByIdDocente("DOC01"))
                .thenReturn(List.of(asignacion));

        when(grupoRepository.findById(20))
                .thenReturn(Optional.empty());

        HorarioResponse resultado =
                service.consultarHorarioDocente("DOC01", 1);

        assertTrue(resultado.sesiones().isEmpty());
    }

    @Test
    void consultarHorarioEstudiante_deberiaRechazarPeriodoInexistente() {
        when(periodoRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.consultarHorarioEstudiante("EST01", 99)
        );

        verifyNoInteractions(matriculasContract);
    }

    @Test
    void consultarHorarioGrupo_deberiaDevolverListaVaciaCuandoNoHaySesiones() {
        PeriodoLectivo periodo = crearPeriodo();
        Grupo grupo = crearGrupo();

        when(periodoRepository.findById(1))
                .thenReturn(Optional.of(periodo));

        when(grupoRepository.findById(20))
                .thenReturn(Optional.of(grupo));

        when(sesionRepository.findByIdGrupo(20))
                .thenReturn(List.of());

        HorarioResponse resultado =
                service.consultarHorarioGrupo(20, 1);

        assertTrue(resultado.sesiones().isEmpty());
        assertEquals("2026-A", resultado.codigoPeriodo());
    }

    @Test
    void consultarHorarioEstudiante_deberiaObtenerGruposConfirmados() {
        PeriodoLectivo periodo = crearPeriodo();
        Grupo grupo = crearGrupo();

        GrupoRef grupoRef = new GrupoRef(
                10, "MAT01", "Matematicas",
                20, "G1", 1, "2026-A", 25, List.of()
        );

        when(periodoRepository.findById(1))
                .thenReturn(Optional.of(periodo));

        when(matriculasContract.consultarGruposConfirmados("EST01", 1))
                .thenReturn(List.of(grupoRef));

        when(sesionRepository.findByIdGrupo(20))
                .thenReturn(List.of(crearSesion(grupo, 100)));

        HorarioResponse resultado =
                service.consultarHorarioEstudiante("EST01", 1);

        assertEquals(1, resultado.sesiones().size());
        assertEquals("2026-A", resultado.codigoPeriodo());
        assertEquals(100, resultado.sesiones().get(0).idSesion());
    }

    @Test
    void consultarHorarioDocente_deberiaFiltrarPorVigenciaYEvitarDuplicados() {
        PeriodoLectivo periodo = crearPeriodo();
        Grupo grupo = crearGrupo();

        AsignacionDocente primera = crearAsignacion(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 3, 31)
        );

        AsignacionDocente segunda = crearAsignacion(
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 6, 30)
        );

        when(periodoRepository.findById(1))
                .thenReturn(Optional.of(periodo));

        when(docenteRepository.existsById("DOC01"))
                .thenReturn(true);

        when(asignacionDocenteRepository.findByIdDocente("DOC01"))
                .thenReturn(List.of(primera, segunda));

        when(grupoRepository.findById(20))
                .thenReturn(Optional.of(grupo));

        when(sesionRepository.findByIdGrupo(20))
                .thenReturn(List.of(
                        crearSesion(
                                grupo, 100,
                                LocalDate.of(2026, 1, 5),
                                LocalDate.of(2026, 3, 31)
                        ),
                        crearSesion(
                                grupo, 101,
                                LocalDate.of(2026, 4, 1),
                                LocalDate.of(2026, 6, 29)
                        )
                ));

        HorarioResponse resultado =
                service.consultarHorarioDocente("DOC01", 1);

        assertEquals(2, resultado.sesiones().size());
    }

    @Test
    void consultarHorarioDocente_deberiaRechazarDocenteInexistente() {
        when(periodoRepository.findById(1))
                .thenReturn(Optional.of(crearPeriodo()));

        when(docenteRepository.existsById("DOC99"))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.consultarHorarioDocente("DOC99", 1)
        );
    }

    @Test
    void consultarHorarioGrupo_deberiaRechazarGrupoDeOtroPeriodo() {
        Grupo grupo = crearGrupo();
        grupo.setIdPeriodo(2);

        when(periodoRepository.findById(1))
                .thenReturn(Optional.of(crearPeriodo()));

        when(grupoRepository.findById(20))
                .thenReturn(Optional.of(grupo));

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.consultarHorarioGrupo(20, 1)
        );
    }

    @Test
    void consultarHorarioGrupo_deberiaRechazarGrupoInexistente() {
        when(periodoRepository.findById(1))
                .thenReturn(Optional.of(crearPeriodo()));

        when(grupoRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.consultarHorarioGrupo(99, 1)
        );
    }

    private PeriodoLectivo crearPeriodo() {
        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setIdPeriodo(1);
        periodo.setCodigo("2026-A");
        periodo.setFechaInicio(LocalDate.of(2026, 1, 1));
        periodo.setFechaFin(LocalDate.of(2026, 6, 30));
        periodo.setEstado("ACTIVO");
        return periodo;
    }

    private Grupo crearGrupo() {
        Asignatura asignatura = new Asignatura();
        asignatura.setIdAsignatura(10);
        asignatura.setCodigo("MAT01");
        asignatura.setNombre("Matematicas");

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(20);
        grupo.setIdPeriodo(1);
        grupo.setIdAsignatura(10);
        grupo.setCodigo("G1");
        grupo.setAsignatura(asignatura);

        return grupo;
    }

    private Sesion crearSesion(Grupo grupo, Integer idSesion) {
        Sesion sesion = new Sesion();
        sesion.setIdSesion(idSesion);
        sesion.setIdGrupo(20);
        sesion.setDiaSemana((short) 1);
        sesion.setFechaInicio(LocalDate.of(2026, 1, 5));
        sesion.setFechaFin(LocalDate.of(2026, 6, 29));
        sesion.setHoraInicio(LocalTime.of(8, 0));
        sesion.setHoraFin(LocalTime.of(10, 0));
        sesion.setPresencial(false);
        sesion.setGrupo(grupo);
        return sesion;
    }

    private Sesion crearSesion(
            Grupo grupo,
            Integer idSesion,
            LocalDate inicio,
            LocalDate fin) {

        Sesion sesion = crearSesion(grupo, idSesion);
        sesion.setFechaInicio(inicio);
        sesion.setFechaFin(fin);

        return sesion;
    }

    private AsignacionDocente crearAsignacion(
            LocalDate inicio,
            LocalDate fin) {

        AsignacionDocente asignacion = new AsignacionDocente();
        asignacion.setIdGrupo(20);
        asignacion.setIdDocente("DOC01");
        asignacion.setVigenciaInicio(inicio);
        asignacion.setVigenciaFin(fin);
        asignacion.setRol("PRINCIPAL");

        return asignacion;
    }
}
