package ec.edu.ups.gestioneducativa.calificaciones.service;

import ec.edu.ups.gestioneducativa.calificaciones.model.Acta;
import ec.edu.ups.gestioneducativa.calificaciones.model.ConfiguracionEvaluacion;
import ec.edu.ups.gestioneducativa.calificaciones.repository.ActaEvaluacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.ConfiguracionEvaluacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.DetalleCalificacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.GrupoEvaluacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.RectificacionEvaluacionRepository;
import ec.edu.ups.gestioneducativa.common.contract.UsuarioContexto;
import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.common.service.AccesoModuloService;
import ec.edu.ups.gestioneducativa.matricula.model.DetalleMatricula;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ActaServiceTest {
    private ActaEvaluacionRepository actas;
    private ConfiguracionEvaluacionRepository configuraciones;
    private GrupoEvaluacionRepository grupos;
    private DetalleCalificacionRepository detalles;
    private RectificacionEvaluacionRepository rectificaciones;
    private CalificacionService calificaciones;
    private AccesoModuloService acceso;
    private ActaService servicio;

    @BeforeEach
    void setUp() {
        actas = mock(ActaEvaluacionRepository.class);
        configuraciones = mock(ConfiguracionEvaluacionRepository.class);
        grupos = mock(GrupoEvaluacionRepository.class);
        detalles = mock(DetalleCalificacionRepository.class);
        rectificaciones = mock(RectificacionEvaluacionRepository.class);
        calificaciones = mock(CalificacionService.class);
        acceso = mock(AccesoModuloService.class);
        servicio = new ActaService(actas, configuraciones, grupos, detalles, rectificaciones, calificaciones, acceso);
        when(acceso.exigir("calificaciones", "cerrar_acta"))
                .thenReturn(new UsuarioContexto(7, "docente", null, "DOC-9", "DOCENTE", Set.of()));
        Grupo grupo = new Grupo();
        grupo.setIdGrupo(10);
        when(grupos.bloquearPorId(10)).thenReturn(Optional.of(grupo));
        when(actas.bloquearPorGrupo(10)).thenReturn(Optional.empty());
        when(detalles.findAllByIdGrupoOrderByIdDetalle(10)).thenReturn(List.of(detalle(20)));
        ConfiguracionEvaluacion configuracion = new ConfiguracionEvaluacion();
        configuracion.setIdConfiguracion(50);
        configuracion.setIdGrupo(10);
        configuracion.setActiva(true);
        when(configuraciones.findByIdGrupoAndActivaTrue(10)).thenReturn(Optional.of(configuracion));
        when(actas.saveAndFlush(any())).thenAnswer(inv -> {
            Acta acta = inv.getArgument(0);
            acta.setIdActa(88);
            return acta;
        });
    }

    @Test
    void cierraActaCuandoHayEstudiantesConfiguracionYNotasCompletas() {
        when(calificaciones.contarNotasFinalesPendientes(10)).thenReturn(0);

        var resultado = servicio.cerrar(10);

        assertThat(resultado.idActa()).isEqualTo(88);
        assertThat(resultado.idConfiguracion()).isEqualTo(50);
        assertThat(resultado.estado()).isEqualTo("CERRADA");
        assertThat(resultado.notasPendientes()).isZero();
        verify(actas).saveAndFlush(any(Acta.class));
        verify(acceso).auditar("CERRAR_ACTA", "acta", "88");
    }

    @Test
    void noCierraActaSiFaltanNotasFinales() {
        when(calificaciones.contarNotasFinalesPendientes(10)).thenReturn(2);

        assertThatThrownBy(() -> servicio.cerrar(10)).isInstanceOf(ConflictException.class);

        verify(actas, never()).saveAndFlush(any());
        verify(acceso, never()).auditar(any(), any(), any());
    }

    @Test
    void noCierraActaSinEstudiantesMatriculados() {
        when(detalles.findAllByIdGrupoOrderByIdDetalle(10)).thenReturn(List.of());

        assertThatThrownBy(() -> servicio.cerrar(10)).isInstanceOf(BusinessRuleException.class);

        verify(configuraciones, never()).findByIdGrupoAndActivaTrue(any());
        verify(actas, never()).saveAndFlush(any());
    }

    @Test
    void consultarDevuelveEstadoYConteoDeNotasPendientes() {
        when(acceso.exigir("calificaciones", "consultar_acta"))
                .thenReturn(new UsuarioContexto(7, "docente", null, "DOC-9", "DOCENTE", Set.of()));
        when(grupos.existsById(10)).thenReturn(true);
        when(calificaciones.contarNotasFinalesPendientes(10)).thenReturn(1);
        Acta existente = new Acta();
        existente.setIdActa(88);
        existente.setIdGrupo(10);
        existente.setIdConfiguracion(50);
        existente.setEstado("ABIERTA");
        when(actas.findByIdGrupo(10)).thenReturn(Optional.of(existente));

        var resultado = servicio.consultar(10);

        assertThat(resultado.idActa()).isEqualTo(88);
        assertThat(resultado.estado()).isEqualTo("ABIERTA");
        assertThat(resultado.notasPendientes()).isEqualTo(1);
    }

    private DetalleMatricula detalle(Integer id) {
        DetalleMatricula detalle = new DetalleMatricula();
        detalle.setIdDetalle(id);
        detalle.setIdGrupo(10);
        return detalle;
    }
}
