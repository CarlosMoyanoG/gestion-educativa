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
                "Matemáticas",
                120
        );

        when(nivelRepository.existsById(1)).thenReturn(true);
        when(asignaturaRepository.existsByCodigo("MAT-101")).thenReturn(false);
        when(asignaturaRepository.save(any(Asignatura.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Asignatura resultado = service.registrarAsignatura(request);

        assertEquals(1, resultado.getIdNivel());
        assertEquals("MAT-101", resultado.getCodigo());
        assertEquals("Matemáticas", resultado.getNombre());
        assertEquals(120, resultado.getCargaHoraria());
        verify(asignaturaRepository).save(any(Asignatura.class));
    }

    @Test
    void registrarAsignatura_deberiaRechazarNivelInexistente() {
        CrearAsignaturaRequest request = new CrearAsignaturaRequest(
                99,
                "MAT-101",
                "Matemáticas",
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
                "Matemáticas",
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
        asignatura.setNombre("Matemáticas");
        asignatura.setCargaHoraria(120);

        when(planRepository.findById(1)).thenReturn(Optional.of(plan));
        when(nivelRepository.findById(2)).thenReturn(Optional.of(nivel));
        when(asignaturaRepository.buscarPorPlanYNivel(1, 2))
                .thenReturn(List.of(asignatura));

        List<AsignaturaConsultaResponse> resultado =
                service.consultarAsignaturas(1, 2);

        assertEquals(1, resultado.size());
        assertEquals("MAT-101", resultado.get(0).codigo());
        assertEquals("Matemáticas", resultado.get(0).nombre());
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

}