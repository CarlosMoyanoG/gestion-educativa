package ec.edu.ups.gestioneducativa.ofertaacademica.service;

import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearAsignaturaRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearNivelRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearPlanEstudioRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Asignatura;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Nivel;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.PlanEstudio;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.AsignaturaRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.NivelRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.PlanEstudioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.AsignaturaConsultaResponse;
import java.util.List;
import java.util.Optional;
import ec.edu.ups.gestioneducativa.configuracion.repository.PeriodoLectivoRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearGrupoRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.ModalidadGrupo;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.GrupoRepository;
import ec.edu.ups.gestioneducativa.personas.repository.DocenteRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.AsignacionDocenteRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.SesionRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearAsignacionDocenteRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.AsignacionDocente;
import ec.edu.ups.gestioneducativa.personas.model.Docente;
import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Sesion;
import java.time.LocalTime;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.EspacioRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearSesionRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Espacio;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.DocenteOfertaResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.GrupoOfertaResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.HorarioOfertaResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.OfertaPeriodoResponse;


import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OfertaAcademicaServiceTest {

    @Mock
    private PlanEstudioRepository planRepository;

    @Mock
    private NivelRepository nivelRepository;

    @Mock
    private AsignaturaRepository asignaturaRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private PeriodoLectivoRepository periodoRepository;

    @Mock
    private DocenteRepository docenteRepository;

    @Mock
    private AsignacionDocenteRepository asignacionDocenteRepository;

    @Mock
    private SesionRepository sesionRepository;

    @Mock
    private EspacioRepository espacioRepository;
    
    @InjectMocks
    private OfertaAcademicaService service;

    @Test
    void registrarPlan_deberiaGuardarPlanValido() {
        CrearPlanEstudioRequest request = new CrearPlanEstudioRequest(
                "PLAN-2026",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2030, 12, 31)
        );

        when(planRepository.existsByCodigo("PLAN-2026")).thenReturn(false);
        when(planRepository.save(any(PlanEstudio.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PlanEstudio resultado = service.registrarPlan(request);

        assertEquals("PLAN-2026", resultado.getCodigo());
        assertEquals(request.vigenciaInicio(), resultado.getVigenciaInicio());
        assertEquals(request.vigenciaFin(), resultado.getVigenciaFin());
        verify(planRepository).save(any(PlanEstudio.class));
    }

    @Test
    void registrarPlan_deberiaRechazarVigenciaInvalida() {
        CrearPlanEstudioRequest request = new CrearPlanEstudioRequest(
                "PLAN-2026",
                LocalDate.of(2030, 1, 1),
                LocalDate.of(2029, 1, 1)
        );

        assertThrows(BusinessRuleException.class,
                () -> service.registrarPlan(request));

        verify(planRepository, never()).save(any(PlanEstudio.class));
    }

    @Test
    void registrarPlan_deberiaRechazarCodigoDuplicado() {
        CrearPlanEstudioRequest request = new CrearPlanEstudioRequest(
                "PLAN-2026",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2030, 12, 31)
        );

        when(planRepository.existsByCodigo("PLAN-2026")).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> service.registrarPlan(request));

        verify(planRepository, never()).save(any(PlanEstudio.class));
    }

    @Test
    void registrarNivel_deberiaGuardarNivelValido() {
        CrearNivelRequest request = new CrearNivelRequest(
                1,
                (short) 1,
                "Primero"
        );

        when(planRepository.existsById(1)).thenReturn(true);
        when(nivelRepository.existsByIdPlanAndNumero(1, (short) 1))
                .thenReturn(false);
        when(nivelRepository.save(any(Nivel.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Nivel resultado = service.registrarNivel(request);

        assertEquals(1, resultado.getIdPlan());
        assertEquals((short) 1, resultado.getNumero());
        assertEquals("Primero", resultado.getNombre());
        verify(nivelRepository).save(any(Nivel.class));
    }

    @Test
    void registrarNivel_deberiaRechazarPlanInexistente() {
        CrearNivelRequest request = new CrearNivelRequest(
                99,
                (short) 1,
                "Primero"
        );

        when(planRepository.existsById(99)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> service.registrarNivel(request));

        verify(nivelRepository, never()).save(any(Nivel.class));
    }

    @Test
    void registrarNivel_deberiaRechazarNumeroDuplicadoEnPlan() {
        CrearNivelRequest request = new CrearNivelRequest(
                1,
                (short) 1,
                "Primero"
        );

        when(planRepository.existsById(1)).thenReturn(true);
        when(nivelRepository.existsByIdPlanAndNumero(1, (short) 1))
                .thenReturn(true);

        assertThrows(ConflictException.class,
                () -> service.registrarNivel(request));

        verify(nivelRepository, never()).save(any(Nivel.class));
    }

    @Test
    void registrarAsignatura_deberiaGuardarAsignaturaValida() {
        CrearAsignaturaRequest request = new CrearAsignaturaRequest(
                1,
                "MAT-101",
                "MatemÃ¡ticas",
                120
        );

        when(nivelRepository.existsById(1)).thenReturn(true);
        when(asignaturaRepository.existsByCodigo("MAT-101")).thenReturn(false);
        when(asignaturaRepository.save(any(Asignatura.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Asignatura resultado = service.registrarAsignatura(request);

        assertEquals(1, resultado.getIdNivel());
        assertEquals("MAT-101", resultado.getCodigo());
        assertEquals("MatemÃ¡ticas", resultado.getNombre());
        assertEquals(120, resultado.getCargaHoraria());
        verify(asignaturaRepository).save(any(Asignatura.class));
    }

    @Test
    void registrarAsignatura_deberiaRechazarNivelInexistente() {
        CrearAsignaturaRequest request = new CrearAsignaturaRequest(
                99,
                "MAT-101",
                "MatemÃ¡ticas",
                120
        );

        when(nivelRepository.existsById(99)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> service.registrarAsignatura(request));

        verify(asignaturaRepository, never()).save(any(Asignatura.class));
    }

    @Test
    void registrarAsignatura_deberiaRechazarCodigoDuplicado() {
        CrearAsignaturaRequest request = new CrearAsignaturaRequest(
                1,
                "MAT-101",
                "MatemÃ¡ticas",
                120
        );

        when(nivelRepository.existsById(1)).thenReturn(true);
        when(asignaturaRepository.existsByCodigo("MAT-101")).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> service.registrarAsignatura(request));

        verify(asignaturaRepository, never()).save(any(Asignatura.class));
    }


    @Test
    void consultarAsignaturas_deberiaDevolverAsignaturasConVigenciaDelPlan() {
        PlanEstudio plan = new PlanEstudio();
        plan.setIdPlan(1);
        plan.setVigenciaInicio(LocalDate.of(2026, 1, 1));
        plan.setVigenciaFin(LocalDate.of(2030, 12, 31));

        Nivel nivel = new Nivel();
        nivel.setIdNivel(2);
        nivel.setIdPlan(1);

        Asignatura asignatura = new Asignatura();
        asignatura.setCodigo("MAT-101");
        asignatura.setNombre("MatemÃ¡ticas");
        asignatura.setCargaHoraria(120);

        when(planRepository.findById(1)).thenReturn(Optional.of(plan));
        when(nivelRepository.findById(2)).thenReturn(Optional.of(nivel));
        when(asignaturaRepository.buscarPorPlanYNivel(1, 2))
                .thenReturn(List.of(asignatura));

        List<AsignaturaConsultaResponse> resultado =
                service.consultarAsignaturas(1, 2);

        assertEquals(1, resultado.size());
        assertEquals("MAT-101", resultado.get(0).codigo());
        assertEquals("MatemÃ¡ticas", resultado.get(0).nombre());
        assertEquals(120, resultado.get(0).cargaHoraria());
        assertEquals(LocalDate.of(2026, 1, 1),
                resultado.get(0).vigenciaInicio());
        assertEquals(LocalDate.of(2030, 12, 31),
                resultado.get(0).vigenciaFin());

        verify(asignaturaRepository).buscarPorPlanYNivel(1, 2);
    }

    @Test
    void consultarAsignaturas_deberiaRechazarPlanInexistente() {
        when(planRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.consultarAsignaturas(99, 2));

        verify(nivelRepository, never()).findById(any());
        verify(asignaturaRepository, never()).buscarPorPlanYNivel(any(), any());
    }

    @Test
    void consultarAsignaturas_deberiaRechazarNivelInexistente() {
        PlanEstudio plan = new PlanEstudio();
        plan.setIdPlan(1);

        when(planRepository.findById(1)).thenReturn(Optional.of(plan));
        when(nivelRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.consultarAsignaturas(1, 99));

        verify(asignaturaRepository, never()).buscarPorPlanYNivel(any(), any());
    }

    @Test
    void consultarAsignaturas_deberiaRechazarNivelDeOtroPlan() {
        PlanEstudio plan = new PlanEstudio();
        plan.setIdPlan(1);

        Nivel nivel = new Nivel();
        nivel.setIdNivel(2);
        nivel.setIdPlan(3);

        when(planRepository.findById(1)).thenReturn(Optional.of(plan));
        when(nivelRepository.findById(2)).thenReturn(Optional.of(nivel));

        assertThrows(ResourceNotFoundException.class,
                () -> service.consultarAsignaturas(1, 2));

        verify(asignaturaRepository, never()).buscarPorPlanYNivel(any(), any());
    }

    @Test
    void consultarAsignaturas_deberiaDevolverListaVaciaCuandoNoHayAsignaturas() {
        PlanEstudio plan = new PlanEstudio();
        plan.setIdPlan(1);
        plan.setVigenciaInicio(LocalDate.of(2026, 1, 1));
        plan.setVigenciaFin(LocalDate.of(2030, 12, 31));

        Nivel nivel = new Nivel();
        nivel.setIdNivel(2);
        nivel.setIdPlan(1);

        when(planRepository.findById(1)).thenReturn(Optional.of(plan));
        when(nivelRepository.findById(2)).thenReturn(Optional.of(nivel));
        when(asignaturaRepository.buscarPorPlanYNivel(1, 2))
                .thenReturn(List.of());

        List<AsignaturaConsultaResponse> resultado =
                service.consultarAsignaturas(1, 2);

        assertTrue(resultado.isEmpty());
    }


    @Test
    void registrarGrupo_deberiaGuardarGrupoValido() {
        CrearGrupoRequest request = new CrearGrupoRequest(
                1,
                2,
                " A ",
                ModalidadGrupo.PRESENCIAL,
                30
        );

        when(asignaturaRepository.existsById(1)).thenReturn(true);
        when(periodoRepository.existsById(2)).thenReturn(true);
        when(grupoRepository.existsByIdAsignaturaAndIdPeriodoAndCodigo(1, 2, "A"))
                .thenReturn(false);
        when(grupoRepository.save(any(Grupo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Grupo resultado = service.registrarGrupo(request);

        assertEquals(1, resultado.getIdAsignatura());
        assertEquals(2, resultado.getIdPeriodo());
        assertEquals("A", resultado.getCodigo());
        assertEquals("PRESENCIAL", resultado.getModalidad());
        assertEquals(30, resultado.getCupo());
        assertEquals(30, resultado.getCuposDisponibles());

        verify(grupoRepository).save(any(Grupo.class));
    }

    @Test
    void registrarGrupo_deberiaRechazarAsignaturaInexistente() {
        CrearGrupoRequest request = new CrearGrupoRequest(
                99,
                2,
                "A",
                ModalidadGrupo.PRESENCIAL,
                30
        );

        when(asignaturaRepository.existsById(99)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> service.registrarGrupo(request));

        verify(periodoRepository, never()).existsById(any());
        verify(grupoRepository, never()).save(any(Grupo.class));
    }

    @Test
    void registrarGrupo_deberiaRechazarPeriodoInexistente() {
        CrearGrupoRequest request = new CrearGrupoRequest(
                1,
                99,
                "A",
                ModalidadGrupo.VIRTUAL,
                25
        );

        when(asignaturaRepository.existsById(1)).thenReturn(true);
        when(periodoRepository.existsById(99)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> service.registrarGrupo(request));

        verify(grupoRepository, never()).save(any(Grupo.class));
    }

    @Test
    void registrarGrupo_deberiaRechazarCombinacionDuplicada() {
        CrearGrupoRequest request = new CrearGrupoRequest(
                1,
                2,
                "A",
                ModalidadGrupo.HIBRIDA,
                30
        );

        when(asignaturaRepository.existsById(1)).thenReturn(true);
        when(periodoRepository.existsById(2)).thenReturn(true);
        when(grupoRepository.existsByIdAsignaturaAndIdPeriodoAndCodigo(1, 2, "A"))
                .thenReturn(true);

        assertThrows(ConflictException.class,
                () -> service.registrarGrupo(request));

        verify(grupoRepository, never()).save(any(Grupo.class));
    }

    @Test
    void registrarAsignacionDocente_deberiaRegistrarCuandoLosDatosSonValidos() {
        CrearAsignacionDocenteRequest request =
                new CrearAsignacionDocenteRequest(
                        1,
                        "DOC-1",
                        "TITULAR",
                        LocalDate.of(2026, 3, 1),
                        LocalDate.of(2026, 7, 31)
                );

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setIdPeriodo(2);

        Docente docente = new Docente();
        docente.setIdDocente("DOC-1");
        docente.setEstado("ACTIVO");

        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setIdPeriodo(2);
        periodo.setFechaInicio(LocalDate.of(2026, 1, 1));
        periodo.setFechaFin(LocalDate.of(2026, 12, 31));

        when(grupoRepository.findById(1)).thenReturn(Optional.of(grupo));
        when(docenteRepository.findById("DOC-1")).thenReturn(Optional.of(docente));
        when(periodoRepository.findById(2)).thenReturn(Optional.of(periodo));
        when(asignacionDocenteRepository
                .existsByIdGrupoAndIdDocenteAndVigenciaInicio(
                        1, "DOC-1", LocalDate.of(2026, 3, 1)))
                .thenReturn(false);
        when(sesionRepository.findByIdGrupo(1)).thenReturn(List.of());
        when(asignacionDocenteRepository.findByIdDocente("DOC-1"))
                .thenReturn(List.of());
        when(asignacionDocenteRepository.save(any(AsignacionDocente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AsignacionDocente resultado =
                service.registrarAsignacionDocente(request);

        assertNotNull(resultado);
        assertEquals(1, resultado.getIdGrupo());
        assertEquals("DOC-1", resultado.getIdDocente());
        assertEquals("TITULAR", resultado.getRol());
        assertEquals(LocalDate.of(2026, 3, 1), resultado.getVigenciaInicio());
        assertEquals(LocalDate.of(2026, 7, 31), resultado.getVigenciaFin());

        verify(asignacionDocenteRepository).save(any(AsignacionDocente.class));
    }

    @Test
    void registrarAsignacionDocente_deberiaRechazarDocenteInactivo() {
        CrearAsignacionDocenteRequest request =
                new CrearAsignacionDocenteRequest(
                        1,
                        "DOC-1",
                        "TITULAR",
                        LocalDate.of(2026, 3, 1),
                        LocalDate.of(2026, 7, 31)
                );

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setIdPeriodo(2);

        Docente docente = new Docente();
        docente.setIdDocente("DOC-1");
        docente.setEstado("INACTIVO");

        when(grupoRepository.findById(1)).thenReturn(Optional.of(grupo));
        when(docenteRepository.findById("DOC-1")).thenReturn(Optional.of(docente));

        assertThrows(
                BusinessRuleException.class,
                () -> service.registrarAsignacionDocente(request)
        );

        verify(asignacionDocenteRepository, never())
                .save(any(AsignacionDocente.class));
    }

    @Test
    void registrarAsignacionDocente_deberiaRechazarVigenciaFueraDelPeriodo() {
        CrearAsignacionDocenteRequest request =
                new CrearAsignacionDocenteRequest(
                        1,
                        "DOC-1",
                        "TITULAR",
                        LocalDate.of(2025, 12, 1),
                        LocalDate.of(2026, 7, 31)
                );

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setIdPeriodo(2);

        Docente docente = new Docente();
        docente.setIdDocente("DOC-1");
        docente.setEstado("ACTIVO");

        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setIdPeriodo(2);
        periodo.setFechaInicio(LocalDate.of(2026, 1, 1));
        periodo.setFechaFin(LocalDate.of(2026, 12, 31));

        when(grupoRepository.findById(1)).thenReturn(Optional.of(grupo));
        when(docenteRepository.findById("DOC-1")).thenReturn(Optional.of(docente));
        when(periodoRepository.findById(2)).thenReturn(Optional.of(periodo));

        assertThrows(
                BusinessRuleException.class,
                () -> service.registrarAsignacionDocente(request)
        );

        verify(asignacionDocenteRepository, never())
                .save(any(AsignacionDocente.class));
    }

    @Test
    void registrarAsignacionDocente_deberiaRechazarAsignacionDuplicada() {
        CrearAsignacionDocenteRequest request =
                new CrearAsignacionDocenteRequest(
                        1,
                        "DOC-1",
                        "TITULAR",
                        LocalDate.of(2026, 3, 1),
                        LocalDate.of(2026, 7, 31)
                );

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setIdPeriodo(2);

        Docente docente = new Docente();
        docente.setIdDocente("DOC-1");
        docente.setEstado("ACTIVO");

        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setIdPeriodo(2);
        periodo.setFechaInicio(LocalDate.of(2026, 1, 1));
        periodo.setFechaFin(LocalDate.of(2026, 12, 31));

        when(grupoRepository.findById(1)).thenReturn(Optional.of(grupo));
        when(docenteRepository.findById("DOC-1")).thenReturn(Optional.of(docente));
        when(periodoRepository.findById(2)).thenReturn(Optional.of(periodo));
        when(asignacionDocenteRepository
                .existsByIdGrupoAndIdDocenteAndVigenciaInicio(
                        1, "DOC-1", LocalDate.of(2026, 3, 1)))
                .thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> service.registrarAsignacionDocente(request)
        );

        verify(asignacionDocenteRepository, never())
                .save(any(AsignacionDocente.class));
    }

    @Test
    void registrarAsignacionDocente_deberiaRechazarConflictoDeHorario() {
        CrearAsignacionDocenteRequest request =
                new CrearAsignacionDocenteRequest(
                        1,
                        "DOC-1",
                        "TITULAR",
                        LocalDate.of(2026, 3, 1),
                        LocalDate.of(2026, 7, 31)
                );

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setIdPeriodo(2);

        Docente docente = new Docente();
        docente.setIdDocente("DOC-1");
        docente.setEstado("ACTIVO");

        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setIdPeriodo(2);
        periodo.setFechaInicio(LocalDate.of(2026, 1, 1));
        periodo.setFechaFin(LocalDate.of(2026, 12, 31));

        AsignacionDocente asignacionExistente = new AsignacionDocente();
        asignacionExistente.setIdGrupo(2);
        asignacionExistente.setIdDocente("DOC-1");
        asignacionExistente.setVigenciaInicio(LocalDate.of(2026, 3, 1));
        asignacionExistente.setVigenciaFin(LocalDate.of(2026, 7, 31));

        Sesion sesionNueva = new Sesion();
        sesionNueva.setDiaSemana((short) 1);
        sesionNueva.setFechaInicio(LocalDate.of(2026, 3, 1));
        sesionNueva.setFechaFin(LocalDate.of(2026, 7, 31));
        sesionNueva.setHoraInicio(LocalTime.of(8, 0));
        sesionNueva.setHoraFin(LocalTime.of(10, 0));

        Sesion sesionExistente = new Sesion();
        sesionExistente.setDiaSemana((short) 1);
        sesionExistente.setFechaInicio(LocalDate.of(2026, 3, 1));
        sesionExistente.setFechaFin(LocalDate.of(2026, 7, 31));
        sesionExistente.setHoraInicio(LocalTime.of(9, 0));
        sesionExistente.setHoraFin(LocalTime.of(11, 0));

        when(grupoRepository.findById(1)).thenReturn(Optional.of(grupo));
        when(docenteRepository.findById("DOC-1")).thenReturn(Optional.of(docente));
        when(periodoRepository.findById(2)).thenReturn(Optional.of(periodo));
        when(asignacionDocenteRepository
                .existsByIdGrupoAndIdDocenteAndVigenciaInicio(
                        1, "DOC-1", LocalDate.of(2026, 3, 1)))
                .thenReturn(false);
        when(sesionRepository.findByIdGrupo(1))
                .thenReturn(List.of(sesionNueva));
        when(asignacionDocenteRepository.findByIdDocente("DOC-1"))
                .thenReturn(List.of(asignacionExistente));
        when(sesionRepository.findByIdGrupo(2))
                .thenReturn(List.of(sesionExistente));

        assertThrows(
                BusinessRuleException.class,
                () -> service.registrarAsignacionDocente(request)
        );

        verify(asignacionDocenteRepository, never())
                .save(any(AsignacionDocente.class));
    }

    @Test
    void registrarSesion_deberiaGuardarSesionPresencialConEspacioValido() {
        CrearSesionRequest request = new CrearSesionRequest(
                1,
                10,
                (short) 1,
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 7, 31),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0),
                true
        );

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setCupo(30);

        Espacio espacio = new Espacio();
        espacio.setIdEspacio(10);
        espacio.setCapacidad(40);
        espacio.setActivo(true);

        when(grupoRepository.findById(1))
                .thenReturn(Optional.of(grupo));
        when(espacioRepository.findById(10))
                .thenReturn(Optional.of(espacio));
        when(sesionRepository.save(any(Sesion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Sesion resultado = service.registrarSesion(request);

        assertEquals(1, resultado.getIdGrupo());
        assertEquals(10, resultado.getIdEspacio());
        assertTrue(resultado.getPresencial());

        verify(sesionRepository).save(any(Sesion.class));
    }

    @Test
    void registrarSesion_deberiaGuardarSesionNoPresencialSinEspacio() {
        CrearSesionRequest request = new CrearSesionRequest(
                1,
                null,
                (short) 2,
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 7, 31),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0),
                false
        );

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setCupo(30);

        when(grupoRepository.findById(1))
                .thenReturn(Optional.of(grupo));
        when(sesionRepository.save(any(Sesion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Sesion resultado = service.registrarSesion(request);

        assertEquals(1, resultado.getIdGrupo());
        assertNull(resultado.getIdEspacio());
        assertFalse(resultado.getPresencial());

        verify(espacioRepository, never()).findById(any());
        verify(sesionRepository).save(any(Sesion.class));
    }

    @Test
    void registrarSesion_deberiaRechazarEspacioInactivo() {
        CrearSesionRequest request = new CrearSesionRequest(
                1,
                10,
                (short) 1,
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 7, 31),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0),
                true
        );

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setCupo(30);

        Espacio espacio = new Espacio();
        espacio.setIdEspacio(10);
        espacio.setCapacidad(40);
        espacio.setActivo(false);

        when(grupoRepository.findById(1))
                .thenReturn(Optional.of(grupo));
        when(espacioRepository.findById(10))
                .thenReturn(Optional.of(espacio));

        assertThrows(
                BusinessRuleException.class,
                () -> service.registrarSesion(request)
        );

        verify(sesionRepository, never()).save(any(Sesion.class));
    }

    @Test
    void registrarSesion_deberiaRechazarCapacidadInsuficiente() {
        CrearSesionRequest request = new CrearSesionRequest(
                1,
                10,
                (short) 1,
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 7, 31),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0),
                true
        );

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setCupo(40);

        Espacio espacio = new Espacio();
        espacio.setIdEspacio(10);
        espacio.setCapacidad(30);
        espacio.setActivo(true);

        when(grupoRepository.findById(1))
                .thenReturn(Optional.of(grupo));
        when(espacioRepository.findById(10))
                .thenReturn(Optional.of(espacio));

        assertThrows(
                BusinessRuleException.class,
                () -> service.registrarSesion(request)
        );

        verify(sesionRepository, never()).save(any(Sesion.class));
    }

    @Test
    void registrarSesion_deberiaRechazarSesionPresencialSinEspacio() {
        CrearSesionRequest request = new CrearSesionRequest(
                1,
                null,
                (short) 1,
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 7, 31),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0),
                true
        );

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setCupo(30);

        when(grupoRepository.findById(1))
                .thenReturn(Optional.of(grupo));

        assertThrows(
                BusinessRuleException.class,
                () -> service.registrarSesion(request)
        );

        verify(sesionRepository, never()).save(any(Sesion.class));
    }

    @Test
    void registrarSesion_deberiaRechazarGrupoInexistente() {
        CrearSesionRequest request = new CrearSesionRequest(
                1,
                null,
                (short) 1,
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 7, 31),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0),
                false
        );

        when(grupoRepository.findById(1))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.registrarSesion(request)
        );

        verify(sesionRepository, never()).save(any(Sesion.class));
    }


    @Test
    void registrarSesion_deberiaRechazarConflictoDeDocente() {
        CrearSesionRequest request = new CrearSesionRequest(
                1,
                null,
                (short) 1,
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 7, 31),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0),
                false
        );

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setCupo(30);

        AsignacionDocente asignacionNueva = new AsignacionDocente();
        asignacionNueva.setIdGrupo(1);
        asignacionNueva.setIdDocente("DOC-1");
        asignacionNueva.setVigenciaInicio(LocalDate.of(2026, 3, 1));
        asignacionNueva.setVigenciaFin(LocalDate.of(2026, 7, 31));

        AsignacionDocente asignacionExistente = new AsignacionDocente();
        asignacionExistente.setIdGrupo(2);
        asignacionExistente.setIdDocente("DOC-1");
        asignacionExistente.setVigenciaInicio(LocalDate.of(2026, 3, 1));
        asignacionExistente.setVigenciaFin(LocalDate.of(2026, 7, 31));

        Sesion sesionExistente = new Sesion();
        sesionExistente.setDiaSemana((short) 1);
        sesionExistente.setFechaInicio(LocalDate.of(2026, 3, 1));
        sesionExistente.setFechaFin(LocalDate.of(2026, 7, 31));
        sesionExistente.setHoraInicio(LocalTime.of(9, 0));
        sesionExistente.setHoraFin(LocalTime.of(11, 0));

        when(grupoRepository.findById(1))
                .thenReturn(Optional.of(grupo));
        when(asignacionDocenteRepository.findByIdGrupo(1))
                .thenReturn(List.of(asignacionNueva));
        when(asignacionDocenteRepository.findByIdDocente("DOC-1"))
                .thenReturn(List.of(asignacionNueva, asignacionExistente));
        when(sesionRepository.findByIdGrupo(1))
                .thenReturn(List.of());
        when(sesionRepository.findByIdGrupo(2))
                .thenReturn(List.of(sesionExistente));

        assertThrows(
                BusinessRuleException.class,
                () -> service.registrarSesion(request)
        );

        verify(sesionRepository, never()).save(any(Sesion.class));
    }

    @Test
    void registrarSesion_deberiaRechazarConflictoDeEspacio() {
        CrearSesionRequest request = new CrearSesionRequest(
                1,
                10,
                (short) 1,
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 7, 31),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0),
                true
        );

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setCupo(30);

        Espacio espacio = new Espacio();
        espacio.setIdEspacio(10);
        espacio.setCapacidad(40);
        espacio.setActivo(true);

        Sesion sesionExistente = new Sesion();
        sesionExistente.setIdEspacio(10);
        sesionExistente.setDiaSemana((short) 1);
        sesionExistente.setFechaInicio(LocalDate.of(2026, 3, 1));
        sesionExistente.setFechaFin(LocalDate.of(2026, 7, 31));
        sesionExistente.setHoraInicio(LocalTime.of(9, 0));
        sesionExistente.setHoraFin(LocalTime.of(11, 0));

        when(grupoRepository.findById(1))
                .thenReturn(Optional.of(grupo));
        when(espacioRepository.findById(10))
                .thenReturn(Optional.of(espacio));
        when(asignacionDocenteRepository.findByIdGrupo(1))
                .thenReturn(List.of());
        when(sesionRepository.findByIdEspacio(10))
                .thenReturn(List.of(sesionExistente));

        assertThrows(
                BusinessRuleException.class,
                () -> service.registrarSesion(request)
        );

        verify(sesionRepository, never()).save(any(Sesion.class));
    }

    @Test
    void consultarOfertaPeriodo_deberiaRetornarOfertaCompleta() {
        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setIdPeriodo(3);
        periodo.setCodigo("2026-A");
        periodo.setFechaInicio(LocalDate.of(2026, 1, 1));
        periodo.setFechaFin(LocalDate.of(2026, 7, 31));

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setIdAsignatura(2);
        grupo.setIdPeriodo(3);
        grupo.setCodigo("A");
        grupo.setModalidad("PRESENCIAL");
        grupo.setCupo(30);
        grupo.setCuposDisponibles(25);

        Asignatura asignatura = new Asignatura();
        asignatura.setIdAsignatura(2);
        asignatura.setCodigo("MAT-101");
        asignatura.setNombre("Matemáticas");

        AsignacionDocente asignacion = new AsignacionDocente();
        asignacion.setIdGrupo(1);
        asignacion.setIdDocente("DOC-1");
        asignacion.setRol("TITULAR");
        asignacion.setVigenciaInicio(LocalDate.of(2026, 2, 1));
        asignacion.setVigenciaFin(LocalDate.of(2026, 6, 30));

        Docente docente = new Docente();
        docente.setIdDocente("DOC-1");
        docente.setNombres("Ana");
        docente.setApellidos("Pérez");

        Sesion sesion = new Sesion();
        sesion.setIdSesion(10);
        sesion.setIdGrupo(1);
        sesion.setIdEspacio(5);
        sesion.setDiaSemana((short) 1);
        sesion.setFechaInicio(LocalDate.of(2026, 2, 1));
        sesion.setFechaFin(LocalDate.of(2026, 6, 30));
        sesion.setHoraInicio(LocalTime.of(8, 0));
        sesion.setHoraFin(LocalTime.of(10, 0));
        sesion.setPresencial(true);

        Espacio espacio = new Espacio();
        espacio.setIdEspacio(5);
        espacio.setCodigo("AULA-5");

        when(periodoRepository.findById(3)).thenReturn(Optional.of(periodo));
        when(grupoRepository.findByIdPeriodo(3)).thenReturn(List.of(grupo));
        when(asignaturaRepository.findById(2)).thenReturn(Optional.of(asignatura));
        when(asignacionDocenteRepository.findByIdGrupo(1)).thenReturn(List.of(asignacion));
        when(docenteRepository.findById("DOC-1")).thenReturn(Optional.of(docente));
        when(sesionRepository.findByIdGrupo(1)).thenReturn(List.of(sesion));
        when(espacioRepository.findById(5)).thenReturn(Optional.of(espacio));

        OfertaPeriodoResponse resultado = service.consultarOfertaPeriodo(3);

        assertEquals(3, resultado.idPeriodo());
        assertEquals("2026-A", resultado.codigoPeriodo());
        assertEquals(1, resultado.grupos().size());

        GrupoOfertaResponse grupoResultado = resultado.grupos().get(0);
        assertEquals("MAT-101", grupoResultado.codigoAsignatura());
        assertEquals("PRESENCIAL", grupoResultado.modalidad());
        assertEquals(30, grupoResultado.cupo());
        assertEquals(25, grupoResultado.cuposDisponibles());

        assertEquals(1, grupoResultado.docentes().size());
        DocenteOfertaResponse docenteResultado = grupoResultado.docentes().get(0);
        assertEquals("DOC-1", docenteResultado.idDocente());
        assertEquals("Ana", docenteResultado.nombres());
        assertEquals("TITULAR", docenteResultado.rol());

        assertEquals(1, grupoResultado.horarios().size());
        HorarioOfertaResponse horarioResultado = grupoResultado.horarios().get(0);
        assertEquals((short) 1, horarioResultado.diaSemana());
        assertEquals("AULA-5", horarioResultado.codigoEspacio());
    }

    @Test
    void consultarOfertaPeriodo_deberiaRechazarPeriodoInexistente() {
        when(periodoRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.consultarOfertaPeriodo(99)
        );

        verify(grupoRepository, never()).findByIdPeriodo(99);
    }

    @Test
    void buscarGrupoYBuscarGrupos_deberianDevolverInformacionDelContrato() {
        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setIdAsignatura(2);
        grupo.setIdPeriodo(3);
        grupo.setCodigo("A");

        Asignatura asignatura = new Asignatura();
        asignatura.setIdAsignatura(2);
        asignatura.setCodigo("MAT-101");
        asignatura.setNombre("Matemáticas");

        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setIdPeriodo(3);
        periodo.setCodigo("2026-A");

        Sesion sesion = new Sesion();
        sesion.setIdSesion(10);
        sesion.setIdGrupo(1);
        sesion.setDiaSemana((short) 1);
        sesion.setFechaInicio(LocalDate.of(2026, 2, 1));
        sesion.setFechaFin(LocalDate.of(2026, 6, 30));
        sesion.setHoraInicio(LocalTime.of(8, 0));
        sesion.setHoraFin(LocalTime.of(10, 0));
        sesion.setPresencial(true);

        when(grupoRepository.findById(1)).thenReturn(Optional.of(grupo));
        when(grupoRepository.findByIdPeriodo(3)).thenReturn(List.of(grupo));
        when(asignaturaRepository.findById(2)).thenReturn(Optional.of(asignatura));
        when(periodoRepository.findById(3)).thenReturn(Optional.of(periodo));
        when(sesionRepository.findByIdGrupo(1)).thenReturn(List.of(sesion));

        var grupoEncontrado = service.buscarGrupo(1);
        var gruposPeriodo = service.buscarGrupos(3);

        assertTrue(grupoEncontrado.isPresent());
        assertEquals("MAT-101", grupoEncontrado.get().codigoAsignatura());
        assertEquals("2026-A", grupoEncontrado.get().codigoPeriodo());
        assertEquals(1, grupoEncontrado.get().sesiones().size());
        assertEquals(
                java.time.DayOfWeek.MONDAY,
                grupoEncontrado.get().sesiones().get(0).dia()
        );

        assertEquals(1, gruposPeriodo.size());
        assertEquals(1, gruposPeriodo.get(0).idGrupo());
    }

    @Test
    void registrarSesion_deberiaRechazarFechasInvertidas() {
        CrearSesionRequest request = new CrearSesionRequest(
                1,
                null,
                (short) 1,
                LocalDate.of(2026, 7, 31),
                LocalDate.of(2026, 3, 1),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0),
                false
        );

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setCupo(30);

        when(grupoRepository.findById(1))
                .thenReturn(Optional.of(grupo));

        assertThrows(
                BusinessRuleException.class,
                () -> service.registrarSesion(request)
        );

        verify(sesionRepository, never()).save(any(Sesion.class));
    }

    @Test
    void registrarSesion_deberiaRechazarHorasInvalidas() {
        CrearSesionRequest request = new CrearSesionRequest(
                1,
                null,
                (short) 1,
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 7, 31),
                LocalTime.of(10, 0),
                LocalTime.of(8, 0),
                false
        );

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setCupo(30);

        when(grupoRepository.findById(1))
                .thenReturn(Optional.of(grupo));

        assertThrows(
                BusinessRuleException.class,
                () -> service.registrarSesion(request)
        );

        verify(sesionRepository, never()).save(any(Sesion.class));
    }

    @Test
    void buscarGrupo_deberiaDevolverVacioCuandoNoExiste() {
        when(grupoRepository.findById(99))
                .thenReturn(Optional.empty());

        var resultado = service.buscarGrupo(99);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void buscarGrupos_deberiaDevolverListaVaciaCuandoNoHayGrupos() {
        when(grupoRepository.findByIdPeriodo(99))
                .thenReturn(List.of());

        var resultado = service.buscarGrupos(99);

        assertTrue(resultado.isEmpty());
    }
}
