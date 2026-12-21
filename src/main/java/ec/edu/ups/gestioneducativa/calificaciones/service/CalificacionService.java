package ec.edu.ups.gestioneducativa.calificaciones.service;

import ec.edu.ups.gestioneducativa.calificaciones.dto.CalificacionComponenteRespuesta;
import ec.edu.ups.gestioneducativa.calificaciones.dto.CalificacionSolicitud;
import ec.edu.ups.gestioneducativa.calificaciones.dto.CalificacionesRespuesta;
import ec.edu.ups.gestioneducativa.calificaciones.dto.NotaFinalRespuesta;
import ec.edu.ups.gestioneducativa.calificaciones.dto.RectificacionSolicitud;
import ec.edu.ups.gestioneducativa.calificaciones.dto.RectificacionRespuesta;
import ec.edu.ups.gestioneducativa.calificaciones.model.Acta;
import ec.edu.ups.gestioneducativa.calificaciones.model.Calificacion;
import ec.edu.ups.gestioneducativa.calificaciones.model.ComponenteEvaluacion;
import ec.edu.ups.gestioneducativa.calificaciones.model.ConfiguracionEvaluacion;
import ec.edu.ups.gestioneducativa.calificaciones.model.EstadoCalificacion;
import ec.edu.ups.gestioneducativa.calificaciones.model.NotaFinal;
import ec.edu.ups.gestioneducativa.calificaciones.model.Rectificacion;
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
import ec.edu.ups.gestioneducativa.common.exception.AuthenticationRequiredException;
import ec.edu.ups.gestioneducativa.common.exception.AuthorizationDeniedException;
import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.common.service.AccesoModuloService;
import ec.edu.ups.gestioneducativa.matricula.model.DetalleMatricula;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CalificacionService {
    private static final BigDecimal CIEN = new BigDecimal("100.00");
    private static final String NO_REGISTRADA = EstadoCalificacion.NO_REGISTRADA.getValor();
    private static final String REGISTRADA = EstadoCalificacion.REGISTRADA_NO_PUBLICADA.getValor();
    private static final String PUBLICADA = EstadoCalificacion.PUBLICADA.getValor();

    private final CalificacionEvaluacionRepository calificaciones;
    private final ConfiguracionEvaluacionRepository configuraciones;
    private final ComponenteEvaluacionRepository componentes;
    private final DetalleCalificacionRepository detalles;
    private final GrupoEvaluacionRepository grupos;
    private final AsignacionDocenteCalificacionRepository asignaciones;
    private final ActaEvaluacionRepository actas;
    private final NotaFinalEvaluacionRepository notasFinales;
    private final RectificacionEvaluacionRepository rectificaciones;
    private final AccesoModuloService acceso;

    public CalificacionService(CalificacionEvaluacionRepository calificaciones,
            ConfiguracionEvaluacionRepository configuraciones, ComponenteEvaluacionRepository componentes,
            DetalleCalificacionRepository detalles, GrupoEvaluacionRepository grupos,
            AsignacionDocenteCalificacionRepository asignaciones, ActaEvaluacionRepository actas,
            NotaFinalEvaluacionRepository notasFinales, RectificacionEvaluacionRepository rectificaciones,
            AccesoModuloService acceso) {
        this.calificaciones = calificaciones;
        this.configuraciones = configuraciones;
        this.componentes = componentes;
        this.detalles = detalles;
        this.grupos = grupos;
        this.asignaciones = asignaciones;
        this.actas = actas;
        this.notasFinales = notasFinales;
        this.rectificaciones = rectificaciones;
        this.acceso = acceso;
    }

    @Transactional
    public CalificacionComponenteRespuesta registrar(Integer idDetalle, Integer idComponente, CalificacionSolicitud solicitud) {
        UsuarioContexto actor = acceso.exigir("calificaciones", "registrar");
        Contexto contexto = cargarContextoBloqueado(idDetalle);
        exigirActaAbierta(contexto.grupo().getIdGrupo());
        exigirDocenteAsignado(actor, contexto.grupo().getIdGrupo());
        ConfiguracionEvaluacion configuracion = activa(contexto.grupo().getIdGrupo());
        ComponenteEvaluacion componente = componente(idComponente, configuracion, contexto.grupo().getIdGrupo());
        BigDecimal valor = validarValor(solicitud.valor(), configuracion);

        NotaFinal finalActual = bloquearNotaFinal(idDetalle).orElse(null);
        if (finalActual != null && PUBLICADA.equals(finalActual.getEstado())) {
            throw new ConflictException("No se puede modificar una calificación que integra una nota final publicada; requiere RF-24");
        }
        Calificacion calificacion = calificaciones.findByIdDetalleAndIdComponente(idDetalle, idComponente).orElse(null);
        if (calificacion != null) {
            exigirMismaConfiguracion(calificacion, configuracion);
            if (PUBLICADA.equals(calificacion.getEstado())) {
                throw new ConflictException("La calificación ya está publicada; su modificación requiere RF-24");
            }
            calificacion.setValor(valor);
            calificacion.setEstado(REGISTRADA);
        } else {
            calificacion = new Calificacion();
            calificacion.setIdDetalle(idDetalle);
            calificacion.setIdGrupo(contexto.grupo().getIdGrupo());
            calificacion.setIdComponente(idComponente);
            calificacion.setIdConfiguracion(configuracion.getIdConfiguracion());
            calificacion.setValor(valor);
            calificacion.setEstado(REGISTRADA);
        }
        calificacion = calificaciones.saveAndFlush(calificacion);
        if (finalActual != null) invalidarFinal(finalActual);
        acceso.auditar("REGISTRAR_CALIFICACION", "calificacion", calificacion.getIdCalificacion().toString());
        return respuesta(calificacion, componente);
    }

    @Transactional
    public CalificacionComponenteRespuesta publicar(Integer idDetalle, Integer idComponente) {
        acceso.exigir("calificaciones", "publicar");
        Contexto contexto = cargarContextoBloqueado(idDetalle);
        ConfiguracionEvaluacion configuracion = activa(contexto.grupo().getIdGrupo());
        ComponenteEvaluacion componente = componente(idComponente, configuracion, contexto.grupo().getIdGrupo());
        Calificacion calificacion = calificaciones.findByIdDetalleAndIdComponente(idDetalle, idComponente)
                .orElseThrow(() -> new ResourceNotFoundException("No existe una calificación registrada para el componente"));
        exigirActaAbiertaOSecuenciaRectificada(idDetalle, contexto.grupo().getIdGrupo(), calificacion.getIdCalificacion());
        exigirMismaConfiguracion(calificacion, configuracion);
        if (!REGISTRADA.equals(calificacion.getEstado()) || calificacion.getValor() == null) {
            throw new ConflictException("Solo se pueden publicar calificaciones registradas y no publicadas");
        }
        validarValor(calificacion.getValor(), configuracion);
        NotaFinal finalActual = bloquearNotaFinal(idDetalle).orElse(null);
        if (finalActual != null && PUBLICADA.equals(finalActual.getEstado())) {
            throw new ConflictException("La nota final ya fue publicada; no se puede cambiar el estado de sus componentes");
        }
        calificacion.setEstado(PUBLICADA);
        calificacion = calificaciones.saveAndFlush(calificacion);
        acceso.auditar("PUBLICAR_CALIFICACION", "calificacion", calificacion.getIdCalificacion().toString());
        return respuesta(calificacion, componente);
    }

    @Transactional(readOnly = true)
    public CalificacionesRespuesta consultar(Integer idDetalle) {
        UsuarioContexto actor = acceso.exigir("calificaciones", "consultar");
        DetalleMatricula detalle = detalles.findById(idDetalle)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el detalle de matrícula"));
        exigirPropietarioSiEstudiante(actor, detalle);
        ConfiguracionEvaluacion configuracion = activa(detalle.getIdGrupo());
        List<Calificacion> registradas = calificaciones.findByIdDetalleOrderByIdComponente(idDetalle);
        Map<Integer, Calificacion> porComponente = new HashMap<>();
        for (Calificacion nota : registradas) {
            if (Objects.equals(nota.getIdConfiguracion(), configuracion.getIdConfiguracion())) {
                porComponente.put(nota.getIdComponente(), nota);
            }
        }
        boolean estudiante = actor.idEstudiante() != null;
        List<CalificacionComponenteRespuesta> respuesta = componentes
                .findByIdConfiguracionOrderByIdComponente(configuracion.getIdConfiguracion()).stream()
                .map(componente -> {
                    Calificacion nota = porComponente.get(componente.getIdComponente());
                    if (nota == null) return new CalificacionComponenteRespuesta(componente.getIdComponente(),
                            componente.getNombre(), componente.getPeso(), null, null, NO_REGISTRADA);
                    boolean visible = !estudiante || PUBLICADA.equals(nota.getEstado());
                    return new CalificacionComponenteRespuesta(componente.getIdComponente(), componente.getNombre(),
                            componente.getPeso(), nota.getIdCalificacion(), visible ? nota.getValor() : null, nota.getEstado());
                }).toList();
        return new CalificacionesRespuesta(idDetalle, detalle.getIdGrupo(), configuracion.getIdConfiguracion(),
                configuracion.getVersion(), respuesta);
    }

    @Transactional
    public NotaFinalRespuesta calcularNotaFinal(Integer idDetalle) {
        acceso.exigir("calificaciones", "calcular");
        Contexto contexto = cargarContextoBloqueado(idDetalle);
        exigirActaAbiertaOSecuenciaRectificada(idDetalle, contexto.grupo().getIdGrupo());
        ConfiguracionEvaluacion configuracion = activa(contexto.grupo().getIdGrupo());
        List<ComponenteEvaluacion> componentesConfigurados = validarConfiguracion(configuracion, contexto.grupo().getIdGrupo());
        NotaFinal notaFinal = bloquearNotaFinal(idDetalle).orElseGet(() -> nuevaNotaFinal(contexto, configuracion));
        if (PUBLICADA.equals(notaFinal.getEstado())) {
            throw new ConflictException("La nota final publicada no puede recalcularse; requiere RF-24");
        }
        exigirConfiguracionFinalCompatible(notaFinal, configuracion);
        Optional<BigDecimal> calculada = calcularValor(idDetalle, contexto.grupo().getIdGrupo(), configuracion, componentesConfigurados);
        notaFinal.setIdGrupo(contexto.grupo().getIdGrupo());
        notaFinal.setIdConfiguracion(configuracion.getIdConfiguracion());
        if (calculada.isPresent()) {
            notaFinal.setValor(calculada.get());
            notaFinal.setEstado(REGISTRADA);
            notaFinal.setFechaCalculo(OffsetDateTime.now(ZoneOffset.UTC));
        } else {
            notaFinal.setValor(null);
            notaFinal.setEstado(NO_REGISTRADA);
            notaFinal.setFechaCalculo(null);
        }
        notaFinal = notasFinales.saveAndFlush(notaFinal);
        acceso.auditar("CALCULAR_NOTA_FINAL", "nota_final", idDetalle.toString());
        return respuesta(notaFinal);
    }

    @Transactional
    public NotaFinalRespuesta publicarNotaFinal(Integer idDetalle) {
        acceso.exigir("calificaciones", "publicar");
        Contexto contexto = cargarContextoBloqueado(idDetalle);
        exigirActaAbiertaOSecuenciaRectificada(idDetalle, contexto.grupo().getIdGrupo());
        ConfiguracionEvaluacion configuracion = activa(contexto.grupo().getIdGrupo());
        List<ComponenteEvaluacion> componentesConfigurados = validarConfiguracion(configuracion, contexto.grupo().getIdGrupo());
        NotaFinal notaFinal = bloquearNotaFinal(idDetalle)
                .orElseThrow(() -> new ConflictException("Primero debe calcularse la nota final"));
        if (!REGISTRADA.equals(notaFinal.getEstado()) || notaFinal.getValor() == null) {
            throw new ConflictException("Solo se puede publicar una nota final calculada y no publicada");
        }
        exigirConfiguracionFinalCompatible(notaFinal, configuracion);
        BigDecimal valorVigente = calcularValor(idDetalle, contexto.grupo().getIdGrupo(), configuracion, componentesConfigurados)
                .orElseThrow(() -> new ConflictException("Faltan calificaciones para publicar la nota final"));
        if (valorVigente.compareTo(notaFinal.getValor()) != 0) {
            throw new ConflictException("La nota final está desactualizada; vuelva a calcularla antes de publicar");
        }
        notaFinal.setEstado(PUBLICADA);
        notaFinal = notasFinales.saveAndFlush(notaFinal);
        acceso.auditar("PUBLICAR_NOTA_FINAL", "nota_final", idDetalle.toString());
        return respuesta(notaFinal);
    }

    @Transactional(readOnly = true)
    public NotaFinalRespuesta consultarNotaFinal(Integer idDetalle) {
        UsuarioContexto actor = acceso.exigir("calificaciones", "consultar");
        DetalleMatricula detalle = detalles.findById(idDetalle)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el detalle de matrícula"));
        exigirPropietarioSiEstudiante(actor, detalle);
        return notasFinales.findById(idDetalle).map(nota -> {
            if (actor.idEstudiante() != null && !PUBLICADA.equals(nota.getEstado())) {
                return new NotaFinalRespuesta(idDetalle, detalle.getIdGrupo(), nota.getIdConfiguracion(), null,
                        nota.getEstado(), nota.getFechaCalculo());
            }
            return respuesta(nota);
        }).orElseGet(() -> new NotaFinalRespuesta(idDetalle, detalle.getIdGrupo(), null, null, NO_REGISTRADA, null));
    }

    @Transactional
    public RectificacionRespuesta rectificarCalificacion(Integer idDetalle, Integer idCalificacion, RectificacionSolicitud solicitud) {
        UsuarioContexto actor = acceso.exigir("calificaciones", "rectificar");
        Calificacion calificacion = calificaciones.findById(idCalificacion)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la calificación solicitada"));
        if (!Objects.equals(calificacion.getIdDetalle(), idDetalle)) {
            throw new ResourceNotFoundException("La calificación no corresponde al detalle indicado");
        }
        Grupo grupo = grupos.bloquearPorId(calificacion.getIdGrupo())
                .orElseThrow(() -> new ResourceNotFoundException("No existe el grupo de la calificación"));
        Contexto contexto = cargarContextoBloqueado(calificacion.getIdDetalle());
        if (!Objects.equals(contexto.grupo().getIdGrupo(), grupo.getIdGrupo())) {
            throw new ConflictException("La calificación no corresponde al grupo del detalle de matrícula");
        }
        if (calificacion.getValor() == null || NO_REGISTRADA.equals(calificacion.getEstado())) {
            throw new ConflictException("Solo se pueden rectificar calificaciones con un valor registrado");
        }
        ConfiguracionEvaluacion configuracion = configuraciones.findById(calificacion.getIdConfiguracion())
                .filter(c -> Objects.equals(c.getIdGrupo(), grupo.getIdGrupo()))
                .orElseThrow(() -> new ConflictException("La calificación referencia una configuración incompatible"));
        ComponenteEvaluacion componente = componente(calificacion.getIdComponente(), configuracion, grupo.getIdGrupo());
        BigDecimal nuevoValor = validarValor(solicitud.nuevoValor(), configuracion);
        BigDecimal anterior = calificacion.getValor();

        NotaFinal notaFinal = bloquearNotaFinal(calificacion.getIdDetalle()).orElse(null);
        calificacion.setValor(nuevoValor);
        calificacion.setEstado(REGISTRADA);
        calificaciones.saveAndFlush(calificacion);
        Rectificacion rectificacion = nuevaRectificacion(calificacion.getIdCalificacion(), null, anterior,
                nuevoValor, actor, solicitud.motivo());
        rectificacion.setCalificacion(calificacion);
        rectificacion = rectificaciones.saveAndFlush(rectificacion);
        if (notaFinal != null && Objects.equals(notaFinal.getIdConfiguracion(), configuracion.getIdConfiguracion())) {
            invalidarFinal(notaFinal);
        }
        acceso.auditar("RECTIFICAR_CALIFICACION", "rectificacion", rectificacion.getIdRectificacion().toString());
        return respuesta(rectificacion, "CALIFICACION", REGISTRADA);
    }

    @Transactional
    public RectificacionRespuesta rectificarNotaFinal(Integer idDetalle, RectificacionSolicitud solicitud) {
        UsuarioContexto actor = acceso.exigir("calificaciones", "rectificar");
        Contexto contexto = cargarContextoBloqueado(idDetalle);
        ConfiguracionEvaluacion configuracion = activa(contexto.grupo().getIdGrupo());
        List<ComponenteEvaluacion> componentesConfigurados = validarConfiguracion(configuracion, contexto.grupo().getIdGrupo());
        NotaFinal notaFinal = bloquearNotaFinal(idDetalle)
                .orElseThrow(() -> new ResourceNotFoundException("No existe una nota final para rectificar"));
        exigirConfiguracionFinalCompatible(notaFinal, configuracion);
        if (notaFinal.getValor() == null || NO_REGISTRADA.equals(notaFinal.getEstado())) {
            throw new ConflictException("Solo se puede rectificar una nota final con valor calculado");
        }
        BigDecimal nuevoValor = validarValor(solicitud.nuevoValor(), configuracion);
        BigDecimal valorCalculado = calcularValor(idDetalle, contexto.grupo().getIdGrupo(), configuracion, componentesConfigurados)
                .orElseThrow(() -> new ConflictException("No se puede rectificar la nota final mientras falten componentes"));
        if (nuevoValor.compareTo(valorCalculado) != 0) {
            throw new ConflictException("La nota final rectificada debe coincidir con el cálculo ponderado vigente");
        }
        BigDecimal anterior = notaFinal.getValor();
        notaFinal.setValor(nuevoValor);
        notaFinal.setIdConfiguracion(configuracion.getIdConfiguracion());
        notaFinal.setEstado(REGISTRADA);
        notaFinal.setFechaCalculo(OffsetDateTime.now(ZoneOffset.UTC));
        notasFinales.saveAndFlush(notaFinal);
        Rectificacion rectificacion = nuevaRectificacion(null, idDetalle, anterior, nuevoValor, actor, solicitud.motivo());
        rectificacion = rectificaciones.saveAndFlush(rectificacion);
        acceso.auditar("RECTIFICAR_NOTA_FINAL", "rectificacion", rectificacion.getIdRectificacion().toString());
        return respuesta(rectificacion, "NOTA_FINAL", REGISTRADA);
    }

    @Transactional(readOnly = true)
    public boolean notaFinalPublicadaVigente(Integer idDetalle, Integer idGrupo) {
        DetalleMatricula detalle = detalles.findById(idDetalle).orElse(null);
        if (detalle == null || !Objects.equals(detalle.getIdGrupo(), idGrupo)) return false;
        ConfiguracionEvaluacion configuracion = configuraciones.findByIdGrupoAndActivaTrue(idGrupo).orElse(null);
        NotaFinal nota = notasFinales.findById(idDetalle).orElse(null);
        if (configuracion == null || nota == null || !PUBLICADA.equals(nota.getEstado()) || nota.getValor() == null
                || !Objects.equals(nota.getIdGrupo(), idGrupo)
                || !Objects.equals(nota.getIdConfiguracion(), configuracion.getIdConfiguracion())) return false;
        try {
            List<ComponenteEvaluacion> lista = validarConfiguracion(configuracion, idGrupo);
            Optional<BigDecimal> valor = calcularValor(idDetalle, idGrupo, configuracion, lista);
            return valor.isPresent() && valor.get().compareTo(nota.getValor()) == 0;
        } catch (ConflictException | BusinessRuleException ex) {
            return false;
        }
    }

    @Transactional(readOnly = true)
    public int contarNotasFinalesPendientes(Integer idGrupo) {
        return (int) detalles.findAllByIdGrupoOrderByIdDetalle(idGrupo).stream()
                .filter(d -> !notaFinalPublicadaVigente(d.getIdDetalle(), idGrupo)).count();
    }

    @Transactional(readOnly = true)
    public List<Rectificacion> historialRectificaciones(Integer idGrupo) {
        return rectificaciones.historialPorGrupo(idGrupo);
    }

    private Rectificacion nuevaRectificacion(Integer idCalificacion, Integer idDetalle,
            BigDecimal anterior, BigDecimal nuevo, UsuarioContexto actor, String motivo) {
        Rectificacion rectificacion = new Rectificacion();
        rectificacion.setIdCalificacion(idCalificacion);
        rectificacion.setIdDetalle(idDetalle);
        rectificacion.setValorAnterior(anterior);
        rectificacion.setValorNuevo(nuevo);
        rectificacion.setIdAutor(actor.idUsuario());
        // La SRS define una autorización por permiso; no establece aprobación en dos pasos.
        rectificacion.setIdAutorizador(actor.idUsuario());
        rectificacion.setFecha(OffsetDateTime.now(ZoneOffset.UTC));
        rectificacion.setMotivo(motivo.trim());
        return rectificacion;
    }

    private RectificacionRespuesta respuesta(Rectificacion rectificacion, String tipo, String estado) {
        Integer idDetalle = rectificacion.getIdDetalle();
        if (idDetalle == null && rectificacion.getCalificacion() != null) {
            idDetalle = rectificacion.getCalificacion().getIdDetalle();
        }
        return new RectificacionRespuesta(rectificacion.getIdRectificacion(), tipo, rectificacion.getIdCalificacion(),
                idDetalle, rectificacion.getValorAnterior(), rectificacion.getValorNuevo(),
                rectificacion.getIdAutor(), rectificacion.getIdAutorizador(), rectificacion.getFecha(),
                rectificacion.getMotivo(), estado);
    }

    private Contexto cargarContextoBloqueado(Integer idDetalle) {
        DetalleMatricula referencia = detalles.findById(idDetalle)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el detalle de matrícula"));
        Grupo grupo = grupos.bloquearPorId(referencia.getIdGrupo())
                .orElseThrow(() -> new ResourceNotFoundException("No existe el grupo del detalle de matrícula"));
        DetalleMatricula detalle = detalles.bloquearPorId(idDetalle)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el detalle de matrícula"));
        if (!Objects.equals(detalle.getIdGrupo(), grupo.getIdGrupo())) {
            throw new ConflictException("El detalle de matrícula cambió de grupo durante la operación");
        }
        return new Contexto(grupo, detalle);
    }

    private void exigirDocenteAsignado(UsuarioContexto actor, Integer idGrupo) {
        if (actor.idDocente() == null) throw new AuthorizationDeniedException("La operación requiere identidad de docente");
        if (!asignaciones.existeAsignacionVigente(idGrupo, actor.idDocente(), LocalDate.now())) {
            throw new AuthorizationDeniedException("El docente no tiene una asignación vigente para el grupo");
        }
    }

    private ConfiguracionEvaluacion activa(Integer idGrupo) {
        return configuraciones.findByIdGrupoAndActivaTrue(idGrupo)
                .orElseThrow(() -> new ResourceNotFoundException("El grupo no tiene una configuración de evaluación activa"));
    }

    private ComponenteEvaluacion componente(Integer idComponente, ConfiguracionEvaluacion configuracion, Integer idGrupo) {
        return componentes.findByIdComponenteAndIdConfiguracionAndIdGrupo(idComponente,
                        configuracion.getIdConfiguracion(), idGrupo)
                .orElseThrow(() -> new ResourceNotFoundException("El componente no pertenece a la configuración activa del grupo"));
    }

    private BigDecimal validarValor(BigDecimal valor, ConfiguracionEvaluacion configuracion) {
        BigDecimal normalizado = decimal(valor);
        if (normalizado.compareTo(configuracion.getEscalaMin()) < 0 || normalizado.compareTo(configuracion.getEscalaMax()) > 0) {
            throw new BusinessRuleException("La calificación está fuera de la escala de evaluación vigente");
        }
        return normalizado;
    }

    private BigDecimal decimal(BigDecimal valor) {
        if (valor == null) throw new BusinessRuleException("El valor de calificación es obligatorio");
        try {
            BigDecimal normalizado = valor.setScale(2, RoundingMode.UNNECESSARY);
            if (normalizado.precision() - normalizado.scale() > 3) throw new ArithmeticException();
            return normalizado;
        } catch (ArithmeticException ex) {
            throw new BusinessRuleException("La calificación excede la precisión numeric(5,2)");
        }
    }

    private void exigirActaAbierta(Integer idGrupo) {
        actas.findByIdGrupo(idGrupo).filter(a -> "CERRADA".equalsIgnoreCase(a.getEstado()))
                .ifPresent(a -> { throw new ConflictException("El acta está cerrada; los cambios ordinarios requieren rectificación RF-24"); });
    }

    private void exigirActaAbiertaOSecuenciaRectificada(Integer idDetalle, Integer idGrupo) {
        actas.findByIdGrupo(idGrupo).filter(a -> "CERRADA".equalsIgnoreCase(a.getEstado())).ifPresent(acta -> {
            if (acta.getFechaCierre() == null
                    || !rectificaciones.existePosteriorAlCierre(idDetalle, acta.getFechaCierre())) {
                throw new ConflictException("El acta está cerrada; se requiere una rectificación autorizada posterior al cierre");
            }
        });
    }

    private void exigirActaAbiertaOSecuenciaRectificada(Integer idDetalle, Integer idGrupo, Integer idCalificacion) {
        actas.findByIdGrupo(idGrupo).filter(a -> "CERRADA".equalsIgnoreCase(a.getEstado())).ifPresent(acta -> {
            if (acta.getFechaCierre() == null
                    || !rectificaciones.existeParaCalificacionPosteriorAlCierre(idCalificacion, acta.getFechaCierre())) {
                throw new ConflictException("El acta está cerrada; se requiere rectificar esta calificación después del cierre");
            }
        });
    }

    private Optional<NotaFinal> bloquearNotaFinal(Integer idDetalle) {
        return notasFinales.bloquearPorDetalle(idDetalle);
    }

    private void invalidarFinal(NotaFinal notaFinal) {
        notaFinal.setValor(null);
        notaFinal.setIdConfiguracion(null);
        notaFinal.setEstado(NO_REGISTRADA);
        notaFinal.setFechaCalculo(null);
        notasFinales.saveAndFlush(notaFinal);
        acceso.auditar("INVALIDAR_NOTA_FINAL", "nota_final", notaFinal.getIdDetalle().toString());
    }

    private List<ComponenteEvaluacion> validarConfiguracion(ConfiguracionEvaluacion configuracion, Integer idGrupo) {
        List<ComponenteEvaluacion> lista = componentes.findByIdConfiguracionOrderByIdComponente(configuracion.getIdConfiguracion());
        if (lista.isEmpty()) throw new BusinessRuleException("La configuración activa no tiene componentes");
        BigDecimal suma = BigDecimal.ZERO;
        for (ComponenteEvaluacion componente : lista) {
            if (!Objects.equals(componente.getIdGrupo(), idGrupo)
                    || !Objects.equals(componente.getIdConfiguracion(), configuracion.getIdConfiguracion())) {
                throw new ConflictException("La configuración contiene componentes ligados a otro grupo o versión");
            }
            BigDecimal peso = componente.getPeso();
            if (peso == null || peso.signum() < 0 || peso.compareTo(CIEN) > 0) {
                throw new BusinessRuleException("La configuración contiene pesos inválidos");
            }
            suma = suma.add(peso);
        }
        if (suma.compareTo(CIEN) != 0) throw new BusinessRuleException("Los pesos de evaluación deben sumar exactamente 100");
        return lista;
    }

    private Optional<BigDecimal> calcularValor(Integer idDetalle, Integer idGrupo,
            ConfiguracionEvaluacion configuracion, List<ComponenteEvaluacion> esperados) {
        List<Calificacion> notas = calificaciones.findByIdDetalleOrderByIdComponente(idDetalle);
        Map<Integer, Calificacion> porComponente = new HashMap<>();
        for (Calificacion nota : notas) {
            if (!Objects.equals(nota.getIdConfiguracion(), configuracion.getIdConfiguracion())
                    || !Objects.equals(nota.getIdGrupo(), idGrupo)) {
                throw new ConflictException("Existen calificaciones de otra versión o grupo; no se mezclan componentes históricos");
            }
            porComponente.put(nota.getIdComponente(), nota);
        }
        BigDecimal ponderado = BigDecimal.ZERO;
        for (ComponenteEvaluacion componente : esperados) {
            Calificacion nota = porComponente.get(componente.getIdComponente());
            if (nota == null || nota.getValor() == null || NO_REGISTRADA.equals(nota.getEstado())) return Optional.empty();
            validarValor(nota.getValor(), configuracion);
            ponderado = ponderado.add(nota.getValor().multiply(componente.getPeso()));
        }
        if (porComponente.size() != esperados.size()) {
            throw new ConflictException("Hay calificaciones registradas para componentes que no pertenecen a la versión activa");
        }
        return Optional.of(ponderado.divide(CIEN, 2, RoundingMode.HALF_UP));
    }

    private void exigirMismaConfiguracion(Calificacion calificacion, ConfiguracionEvaluacion configuracion) {
        if (!Objects.equals(calificacion.getIdConfiguracion(), configuracion.getIdConfiguracion())) {
            throw new ConflictException("La calificación pertenece a una versión histórica distinta de la configuración activa");
        }
    }

    private NotaFinal nuevaNotaFinal(Contexto contexto, ConfiguracionEvaluacion configuracion) {
        NotaFinal nota = new NotaFinal();
        nota.setIdDetalle(contexto.detalle().getIdDetalle());
        nota.setIdGrupo(contexto.grupo().getIdGrupo());
        nota.setIdConfiguracion(configuracion.getIdConfiguracion());
        nota.setEstado(NO_REGISTRADA);
        return nota;
    }

    private void exigirConfiguracionFinalCompatible(NotaFinal notaFinal, ConfiguracionEvaluacion configuracion) {
        if (notaFinal.getIdConfiguracion() != null
                && !Objects.equals(notaFinal.getIdConfiguracion(), configuracion.getIdConfiguracion())) {
            throw new ConflictException("La nota final fue calculada con otra versión de evaluación");
        }
    }

    private void exigirPropietarioSiEstudiante(UsuarioContexto actor, DetalleMatricula detalle) {
        if (actor.idEstudiante() != null && !actor.idEstudiante().equals(detalle.getIdEstudiante())) {
            throw new AuthorizationDeniedException("El estudiante solo puede consultar sus propias calificaciones");
        }
    }

    private CalificacionComponenteRespuesta respuesta(Calificacion calificacion, ComponenteEvaluacion componente) {
        return new CalificacionComponenteRespuesta(componente.getIdComponente(), componente.getNombre(), componente.getPeso(),
                calificacion.getIdCalificacion(), calificacion.getValor(), calificacion.getEstado());
    }

    private NotaFinalRespuesta respuesta(NotaFinal nota) {
        return new NotaFinalRespuesta(nota.getIdDetalle(), nota.getIdGrupo(), nota.getIdConfiguracion(),
                nota.getValor(), nota.getEstado(), nota.getFechaCalculo());
    }

    private record Contexto(Grupo grupo, DetalleMatricula detalle) { }
}
