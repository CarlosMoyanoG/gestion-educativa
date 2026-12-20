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
}