package ec.edu.ups.gestioneducativa.calificaciones.service;

import ec.edu.ups.gestioneducativa.calificaciones.model.Calificacion;
import ec.edu.ups.gestioneducativa.calificaciones.model.ComponenteEvaluacion;
import ec.edu.ups.gestioneducativa.calificaciones.model.ConfiguracionEvaluacion;
import ec.edu.ups.gestioneducativa.calificaciones.repository.ActaEvaluacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.AsignacionDocenteCalificacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.CalificacionEvaluacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.ComponenteEvaluacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.ConfiguracionEvaluacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.DetalleCalificacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.GrupoEvaluacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.NotaFinalEvaluacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.RectificacionEvaluacionRepository;
import ec.edu.ups.gestioneducativa.common.contract.UsuarioContexto;
import ec.edu.ups.gestioneducativa.common.exception.AuthorizationDeniedException;
import ec.edu.ups.gestioneducativa.common.service.AccesoModuloService;
import ec.edu.ups.gestioneducativa.matricula.model.DetalleMatricula;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import java.math.BigDecimal;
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

class CalificacionServiceTest {
    private CalificacionEvaluacionRepository calificaciones;
    private ConfiguracionEvaluacionRepository configuraciones;
    private ComponenteEvaluacionRepository componentes;
    private DetalleCalificacionRepository detalles;
    private GrupoEvaluacionRepository grupos;
    private AsignacionDocenteCalificacionRepository asignaciones;
    private ActaEvaluacionRepository actas;
    private NotaFinalEvaluacionRepository notasFinales;
    private RectificacionEvaluacionRepository rectificaciones;
    private AccesoModuloService acceso;
    private CalificacionService servicio;

    @BeforeEach
    void setUp() {
        calificaciones = mock(CalificacionEvaluacionRepository.class);
        configuraciones = mock(ConfiguracionEvaluacionRepository.class);
        componentes = mock(ComponenteEvaluacionRepository.class);
        detalles = mock(DetalleCalificacionRepository.class);
        grupos = mock(GrupoEvaluacionRepository.class);
        asignaciones = mock(AsignacionDocenteCalificacionRepository.class);
        actas = mock(ActaEvaluacionRepository.class);
        notasFinales = mock(NotaFinalEvaluacionRepository.class);
        rectificaciones = mock(RectificacionEvaluacionRepository.class);
        acceso = mock(AccesoModuloService.class);
        servicio = new CalificacionService(calificaciones, configuraciones, componentes, detalles, grupos,
                asignaciones, actas, notasFinales, rectificaciones, acceso);

        when(acceso.exigir("calificaciones", "calcular"))
                .thenReturn(new UsuarioContexto(7, "docente", null, "DOC-9", "DOCENTE", Set.of()));
        Grupo grupo = new Grupo();
        grupo.setIdGrupo(10);
        DetalleMatricula detalle = new DetalleMatricula();
        detalle.setIdDetalle(20);
        detalle.setIdGrupo(10);
        when(detalles.findById(20)).thenReturn(Optional.of(detalle));
        when(detalles.bloquearPorId(20)).thenReturn(Optional.of(detalle));
        when(grupos.bloquearPorId(10)).thenReturn(Optional.of(grupo));
        when(actas.findByIdGrupo(10)).thenReturn(Optional.empty());
        when(configuraciones.findByIdGrupoAndActivaTrue(10)).thenReturn(Optional.of(configuracionActiva()));
        when(notasFinales.bloquearPorDetalle(20)).thenReturn(Optional.empty());
        when(notasFinales.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void calculaNotaPonderadaYLaGuardaComoRegistrada() {
        configurarComponentesYNotas(new BigDecimal("80.00"), new BigDecimal("70.00"));

        var resultado = servicio.calcularNotaFinal(20);

        assertThat(resultado.valor()).isEqualByComparingTo("74.00");
        assertThat(resultado.estado()).isEqualTo("registrada_no_publicada");
        verify(notasFinales).saveAndFlush(any());
        verify(acceso).auditar("CALCULAR_NOTA_FINAL", "nota_final", "20");
    }

    @Test
    void trataLaCalificacionCeroComoValorRegistrado() {
        configurarComponentesYNotas(new BigDecimal("0.00"), new BigDecimal("100.00"));

        var resultado = servicio.calcularNotaFinal(20);

        assertThat(resultado.valor()).isEqualByComparingTo("60.00");
        assertThat(resultado.estado()).isEqualTo("registrada_no_publicada");
    }

    @Test
    void mantieneNotaFinalAusenteSiFaltaUnComponente() {
        configurarComponentesYNotas(new BigDecimal("0.00"), null);

        var resultado = servicio.calcularNotaFinal(20);

        assertThat(resultado.valor()).isNull();
        assertThat(resultado.estado()).isEqualTo("no_registrada");
    }

    @Test
    void impideRegistrarSiElActorNoTieneAsignacionDocenteVigente() {
        when(acceso.exigir("calificaciones", "registrar"))
                .thenReturn(new UsuarioContexto(7, "docente", null, "DOC-9", "DOCENTE", Set.of()));
        when(asignaciones.existeAsignacionVigente(any(), any(), any())).thenReturn(false);

        assertThatThrownBy(() -> servicio.registrar(20, 30,
                new ec.edu.ups.gestioneducativa.calificaciones.dto.CalificacionSolicitud(new BigDecimal("80"))))
                .isInstanceOf(AuthorizationDeniedException.class);
        verify(calificaciones, never()).saveAndFlush(any());
    }

    @Test
    void registraValorDentroDeEscalaConEstadoNoPublicado() {
        prepararRegistroValido();

        var resultado = servicio.registrar(20, 30,
                new ec.edu.ups.gestioneducativa.calificaciones.dto.CalificacionSolicitud(new BigDecimal("80.00")));

        assertThat(resultado.valor()).isEqualByComparingTo("80.00");
        assertThat(resultado.estado()).isEqualTo("registrada_no_publicada");
        verify(acceso).auditar("REGISTRAR_CALIFICACION", "calificacion", "90");
    }

    @Test
    void rechazaValorQueRequiereRedondeoSinPersistirlo() {
        prepararRegistroValido();

        assertThatThrownBy(() -> servicio.registrar(20, 30,
                new ec.edu.ups.gestioneducativa.calificaciones.dto.CalificacionSolicitud(new BigDecimal("80.005"))))
                .isInstanceOf(ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException.class);

        verify(calificaciones, never()).saveAndFlush(any());
    }

    private void configurarComponentesYNotas(BigDecimal valorParcial, BigDecimal valorFinal) {
        ComponenteEvaluacion parcial = componente(30, "Parcial", "40.00");
        ComponenteEvaluacion finalComponente = componente(31, "Final", "60.00");
        when(componentes.findByIdConfiguracionOrderByIdComponente(50)).thenReturn(List.of(parcial, finalComponente));
        when(calificaciones.findByIdDetalleOrderByIdComponente(20)).thenReturn(
                List.of(calificacion(30, valorParcial), calificacion(31, valorFinal)));
    }

    private void prepararRegistroValido() {
        when(acceso.exigir("calificaciones", "registrar"))
                .thenReturn(new UsuarioContexto(7, "docente", null, "DOC-9", "DOCENTE", Set.of()));
        when(asignaciones.existeAsignacionVigente(any(), any(), any())).thenReturn(true);
        when(componentes.findByIdComponenteAndIdConfiguracionAndIdGrupo(30, 50, 10))
                .thenReturn(Optional.of(componente(30, "Parcial", "40.00")));
        when(calificaciones.findByIdDetalleAndIdComponente(20, 30)).thenReturn(Optional.empty());
        when(calificaciones.saveAndFlush(any())).thenAnswer(inv -> {
            Calificacion calificacion = inv.getArgument(0);
            calificacion.setIdCalificacion(90);
            return calificacion;
        });
    }

    private ConfiguracionEvaluacion configuracionActiva() {
        ConfiguracionEvaluacion configuracion = new ConfiguracionEvaluacion();
        configuracion.setIdConfiguracion(50);
        configuracion.setIdGrupo(10);
        configuracion.setVersion(1);
        configuracion.setEscalaMin(new BigDecimal("0.00"));
        configuracion.setEscalaMax(new BigDecimal("100.00"));
        configuracion.setActiva(true);
        return configuracion;
    }

    private ComponenteEvaluacion componente(Integer id, String nombre, String peso) {
        ComponenteEvaluacion componente = new ComponenteEvaluacion();
        componente.setIdComponente(id);
        componente.setIdConfiguracion(50);
        componente.setIdGrupo(10);
        componente.setNombre(nombre);
        componente.setPeso(new BigDecimal(peso));
        return componente;
    }

    private Calificacion calificacion(Integer idComponente, BigDecimal valor) {
        Calificacion calificacion = new Calificacion();
        calificacion.setIdDetalle(20);
        calificacion.setIdGrupo(10);
        calificacion.setIdConfiguracion(50);
        calificacion.setIdComponente(idComponente);
        calificacion.setValor(valor);
        calificacion.setEstado(valor == null ? "no_registrada" : "publicada");
        return calificacion;
    }
}
