package ec.edu.ups.gestioneducativa.calificaciones.service;

import ec.edu.ups.gestioneducativa.calificaciones.dto.*;
import ec.edu.ups.gestioneducativa.calificaciones.model.ConfiguracionEvaluacion;
import ec.edu.ups.gestioneducativa.calificaciones.repository.*;
import ec.edu.ups.gestioneducativa.common.contract.UsuarioContexto;
import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.common.service.AccesoModuloService;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ConfiguracionEvaluacionServiceTest {
    private ConfiguracionEvaluacionRepository configuraciones;
    private ComponenteEvaluacionRepository componentes;
    private GrupoEvaluacionRepository grupos;
    private ActaEvaluacionRepository actas;
    private CalificacionEvaluacionRepository calificaciones;
    private NotaFinalEvaluacionRepository notas;
    private AccesoModuloService acceso;
    private ConfiguracionEvaluacionService servicio;

    @BeforeEach void setUp() {
        configuraciones = mock(ConfiguracionEvaluacionRepository.class);
        componentes = mock(ComponenteEvaluacionRepository.class);
        grupos = mock(GrupoEvaluacionRepository.class);
        actas = mock(ActaEvaluacionRepository.class);
        calificaciones = mock(CalificacionEvaluacionRepository.class);
        notas = mock(NotaFinalEvaluacionRepository.class);
        acceso = mock(AccesoModuloService.class);
        when(acceso.exigir("calificaciones", "configurar")).thenReturn(new UsuarioContexto(7, "carlos", null, null, "DOCENTE", java.util.Set.of()));
        when(grupos.bloquearPorId(10)).thenReturn(Optional.of(new Grupo()));
        when(actas.findByIdGrupo(10)).thenReturn(Optional.empty());
        when(configuraciones.findByIdGrupoAndActivaTrue(10)).thenReturn(Optional.empty());
        when(configuraciones.findTopByIdGrupoOrderByVersionDesc(10)).thenReturn(Optional.empty());
        when(configuraciones.saveAndFlush(any())).thenAnswer(inv -> {
            ConfiguracionEvaluacion c = inv.getArgument(0); c.setIdConfiguracion(55); return c;
        });
        servicio = new ConfiguracionEvaluacionService(configuraciones, componentes, grupos, actas,
                calificaciones, notas, acceso);
    }

    @Test void creaConfiguracionValidaYPersisteAuditoria() {
        var resultado = servicio.crearVersion(10, solicitud("0", "20", "40", "60"));
        assertThat(resultado.version()).isEqualTo(1);
        assertThat(resultado.idConfiguracion()).isEqualTo(55);
        assertThat(resultado.idUsuario()).isEqualTo(7);
        verify(componentes, times(2)).save(any());
        verify(acceso).auditar("CREAR_VERSION", "configuracion_evaluacion", "55");
    }

    @Test void rechazaEscalaInvertida() {
        assertThatThrownBy(() -> servicio.crearVersion(10, solicitud("5", "5", "100")))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test void rechazaPesosQueNoSumanCien() {
        assertThatThrownBy(() -> servicio.crearVersion(10, solicitud("0", "10", "99.99")))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test void rechazaPesoNegativo() {
        assertThatThrownBy(() -> servicio.crearVersion(10, solicitud("0", "10", "-1", "101")))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test void rechazaGrupoInexistente() {
        when(grupos.bloquearPorId(99)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.crearVersion(99, solicitud("0", "10", "100")))
                .isInstanceOf(ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException.class);
    }

    @Test void conservaVersionAnteriorAlCrearLaSiguiente() {
        ConfiguracionEvaluacion anterior = new ConfiguracionEvaluacion();
        anterior.setIdConfiguracion(20); anterior.setIdGrupo(10); anterior.setVersion(3); anterior.setActiva(true);
        when(configuraciones.findByIdGrupoAndActivaTrue(10)).thenReturn(Optional.of(anterior));
        when(configuraciones.findTopByIdGrupoOrderByVersionDesc(10)).thenReturn(Optional.of(anterior));
        var creada = servicio.crearVersion(10, solicitud("-5", "15", "100"));
        assertThat(creada.version()).isEqualTo(4);
        assertThat(anterior.getActiva()).isFalse();
        verify(configuraciones).saveAndFlush(anterior);
    }

    @Test void rechazaCambioConCalificacionesLigadasALaVersionActiva() {
        ConfiguracionEvaluacion anterior = new ConfiguracionEvaluacion();
        anterior.setIdConfiguracion(20); anterior.setIdGrupo(10); anterior.setVersion(3); anterior.setActiva(true);
        when(configuraciones.findByIdGrupoAndActivaTrue(10)).thenReturn(Optional.of(anterior));
        when(calificaciones.existsByIdConfiguracion(20)).thenReturn(true);
        assertThatThrownBy(() -> servicio.crearVersion(10, solicitud("0", "10", "100")))
                .isInstanceOf(ConflictException.class);
        verify(configuraciones, never()).saveAndFlush(any());
    }

    @Test void rechazaCambioConNotasFinalesLigadasALaVersionActiva() {
        ConfiguracionEvaluacion anterior = new ConfiguracionEvaluacion();
        anterior.setIdConfiguracion(20); anterior.setIdGrupo(10); anterior.setVersion(3); anterior.setActiva(true);
        when(configuraciones.findByIdGrupoAndActivaTrue(10)).thenReturn(Optional.of(anterior));
        when(notas.existsByIdConfiguracion(20)).thenReturn(true);
        assertThatThrownBy(() -> servicio.crearVersion(10, solicitud("0", "10", "100")))
                .isInstanceOf(ConflictException.class);
        verify(configuraciones, never()).saveAndFlush(any());
    }

    @Test void rechazaComponentesDuplicadosIgnorandoMayusculas() {
        var entrada = new ConfiguracionEvaluacionSolicitud(new BigDecimal("0"), new BigDecimal("10"), List.of(
                new ComponenteEvaluacionSolicitud("Parcial", new BigDecimal("50")),
                new ComponenteEvaluacionSolicitud(" parcial ", new BigDecimal("50"))));
        assertThatThrownBy(() -> servicio.crearVersion(10, entrada)).isInstanceOf(BusinessRuleException.class);
    }

    @Test void rechazaPrecisionQueImplicariaRedondeo() {
        assertThatThrownBy(() -> servicio.crearVersion(10, solicitud("0", "10", "33.333", "66.667")))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test void rechazaCambioCuandoHayActaCerrada() {
        var acta = new ec.edu.ups.gestioneducativa.calificaciones.model.Acta(); acta.setEstado("CERRADA");
        when(actas.findByIdGrupo(10)).thenReturn(Optional.of(acta));
        assertThatThrownBy(() -> servicio.crearVersion(10, solicitud("0", "10", "100")))
                .isInstanceOf(ConflictException.class);
        verify(configuraciones, never()).saveAndFlush(any());
    }

    @Test void consultaConfiguracionActivaConSusComponentes() {
        ConfiguracionEvaluacion activa = configuracion(10, 2, true);
        var componente = new ec.edu.ups.gestioneducativa.calificaciones.model.ComponenteEvaluacion();
        componente.setIdComponente(71);
        componente.setIdConfiguracion(55);
        componente.setIdGrupo(10);
        componente.setNombre("Parcial");
        componente.setPeso(new BigDecimal("100.00"));
        when(grupos.existsById(10)).thenReturn(true);
        when(configuraciones.findByIdGrupoAndActivaTrue(10)).thenReturn(Optional.of(activa));
        when(componentes.findByIdConfiguracionOrderByIdComponente(55)).thenReturn(List.of(componente));

        var resultado = servicio.activa(10);

        assertThat(resultado.version()).isEqualTo(2);
        assertThat(resultado.activa()).isTrue();
        assertThat(resultado.componentes()).singleElement().satisfies(item -> {
            assertThat(item.idComponente()).isEqualTo(71);
            assertThat(item.peso()).isEqualByComparingTo("100.00");
        });
        verify(acceso).exigir("calificaciones", "consultar");
    }

    @Test void devuelveHistorialEnElOrdenDelRepositorio() {
        ConfiguracionEvaluacion reciente = configuracion(10, 2, true);
        ConfiguracionEvaluacion antigua = configuracion(10, 1, false);
        when(grupos.existsById(10)).thenReturn(true);
        when(configuraciones.findByIdGrupoOrderByVersionDesc(10)).thenReturn(List.of(reciente, antigua));
        when(componentes.findByIdConfiguracionOrderByIdComponente(any())).thenReturn(List.of());

        var resultado = servicio.historial(10);

        assertThat(resultado).extracting(item -> item.version()).containsExactly(2, 1);
        assertThat(resultado).extracting(item -> item.activa()).containsExactly(true, false);
    }

    @Test void activaRechazaGrupoInexistenteAntesDeConsultarConfiguracion() {
        when(grupos.existsById(99)).thenReturn(false);

        assertThatThrownBy(() -> servicio.activa(99))
                .isInstanceOf(ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException.class);

        verify(configuraciones, never()).findByIdGrupoAndActivaTrue(99);
    }

    private ConfiguracionEvaluacion configuracion(Integer idGrupo, Integer version, boolean activa) {
        ConfiguracionEvaluacion configuracion = new ConfiguracionEvaluacion();
        configuracion.setIdConfiguracion(55);
        configuracion.setIdGrupo(idGrupo);
        configuracion.setVersion(version);
        configuracion.setEscalaMin(BigDecimal.ZERO.setScale(2));
        configuracion.setEscalaMax(new BigDecimal("100.00"));
        configuracion.setActiva(activa);
        configuracion.setIdUsuario(7);
        return configuracion;
    }

    private ConfiguracionEvaluacionSolicitud solicitud(String min, String max, String... pesos) {
        var items = new java.util.ArrayList<ComponenteEvaluacionSolicitud>();
        for (int i = 0; i < pesos.length; i++) items.add(new ComponenteEvaluacionSolicitud("Componente " + i, new BigDecimal(pesos[i])));
        return new ConfiguracionEvaluacionSolicitud(new BigDecimal(min), new BigDecimal(max), items);
    }
}
