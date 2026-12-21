package ec.edu.ups.gestioneducativa.calificaciones.service;

import ec.edu.ups.gestioneducativa.calificaciones.dto.*;
import ec.edu.ups.gestioneducativa.calificaciones.model.*;
import ec.edu.ups.gestioneducativa.calificaciones.repository.*;
import ec.edu.ups.gestioneducativa.common.contract.UsuarioContexto;
import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.common.service.AccesoModuloService;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConfiguracionEvaluacionService {
    private static final BigDecimal CIEN = new BigDecimal("100.00");
    private final ConfiguracionEvaluacionRepository configuraciones;
    private final ComponenteEvaluacionRepository componentes;
    private final GrupoEvaluacionRepository grupos;
    private final ActaEvaluacionRepository actas;
    private final CalificacionEvaluacionRepository calificaciones;
    private final NotaFinalEvaluacionRepository notasFinales;
    private final AccesoModuloService acceso;

    public ConfiguracionEvaluacionService(ConfiguracionEvaluacionRepository configuraciones,
            ComponenteEvaluacionRepository componentes, GrupoEvaluacionRepository grupos,
            ActaEvaluacionRepository actas, CalificacionEvaluacionRepository calificaciones,
            NotaFinalEvaluacionRepository notasFinales, AccesoModuloService acceso) {
        this.configuraciones = configuraciones; this.componentes = componentes; this.grupos = grupos;
        this.actas = actas; this.calificaciones = calificaciones; this.notasFinales = notasFinales; this.acceso = acceso;
    }

    @Transactional
    public ConfiguracionEvaluacionRespuesta crearVersion(Integer idGrupo, ConfiguracionEvaluacionSolicitud solicitud) {
        UsuarioContexto actor = acceso.exigir("calificaciones", "configurar");
        Grupo grupo = grupos.bloquearPorId(idGrupo).orElseThrow(() -> new ResourceNotFoundException("No existe el grupo solicitado"));
        validar(solicitud);
        actas.findByIdGrupo(idGrupo).filter(a -> "CERRADA".equalsIgnoreCase(a.getEstado()))
                .ifPresent(a -> { throw new ConflictException("No se puede cambiar la evaluación de un grupo con acta cerrada; requiere rectificación RF-24"); });
        Optional<ConfiguracionEvaluacion> vigente = configuraciones.findByIdGrupoAndActivaTrue(idGrupo);
        if (vigente.isPresent()) {
            Integer idActual = vigente.get().getIdConfiguracion();
            if (calificaciones.existsByIdConfiguracion(idActual) || notasFinales.existsByIdConfiguracion(idActual)) {
                throw new ConflictException("La configuración vigente ya tiene notas asociadas; el cambio requiere el flujo de RF-24");
            }
            vigente.get().setActiva(false);
            configuraciones.saveAndFlush(vigente.get());
        }
        int version = configuraciones.findTopByIdGrupoOrderByVersionDesc(idGrupo).map(c -> c.getVersion() + 1).orElse(1);
        ConfiguracionEvaluacion configuracion = new ConfiguracionEvaluacion();
        configuracion.setIdGrupo(idGrupo); configuracion.setVersion(version);
        configuracion.setEscalaMin(decimal(solicitud.escalaMin())); configuracion.setEscalaMax(decimal(solicitud.escalaMax()));
        configuracion.setIdUsuario(actor.idUsuario()); configuracion.setActiva(true);
        configuracion = configuraciones.saveAndFlush(configuracion);
        for (ComponenteEvaluacionSolicitud entrada : solicitud.componentes()) {
            ComponenteEvaluacion componente = new ComponenteEvaluacion();
            componente.setIdConfiguracion(configuracion.getIdConfiguracion()); componente.setIdGrupo(idGrupo);
            componente.setNombre(entrada.nombre().strip()); componente.setPeso(decimal(entrada.peso()));
            componentes.save(componente);
        }
        grupo.setEscalaMin(configuracion.getEscalaMin()); grupo.setEscalaMax(configuracion.getEscalaMax());
        grupo.setVersionEvaluacion(version); grupos.save(grupo);
        acceso.auditar("CREAR_VERSION", "configuracion_evaluacion", configuracion.getIdConfiguracion().toString());
        return respuesta(configuracion);
    }

    @Transactional(readOnly = true)
    public ConfiguracionEvaluacionRespuesta activa(Integer idGrupo) {
        acceso.exigir("calificaciones", "consultar");
        if (!grupos.existsById(idGrupo)) throw new ResourceNotFoundException("No existe el grupo solicitado");
        return configuraciones.findByIdGrupoAndActivaTrue(idGrupo).map(this::respuesta)
                .orElseThrow(() -> new ResourceNotFoundException("El grupo no tiene configuración activa"));
    }

    @Transactional(readOnly = true)
    public List<ConfiguracionEvaluacionRespuesta> historial(Integer idGrupo) {
        acceso.exigir("calificaciones", "consultar");
        if (!grupos.existsById(idGrupo)) throw new ResourceNotFoundException("No existe el grupo solicitado");
        return configuraciones.findByIdGrupoOrderByVersionDesc(idGrupo).stream().map(this::respuesta).toList();
    }

    @Transactional(readOnly = true)
    public ConfiguracionEvaluacionRespuesta version(Integer idGrupo, Integer version) {
        acceso.exigir("calificaciones", "consultar");
        return configuraciones.findByIdGrupoAndVersion(idGrupo, version).map(this::respuesta)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la versión solicitada para el grupo"));
    }

    private void validar(ConfiguracionEvaluacionSolicitud solicitud) {
        BigDecimal min = decimal(solicitud.escalaMin()), max = decimal(solicitud.escalaMax());
        if (min.compareTo(max) >= 0) throw new BusinessRuleException("La escala mínima debe ser menor que la máxima");
        if (solicitud.componentes() == null || solicitud.componentes().isEmpty()) throw new BusinessRuleException("Debe existir al menos un componente");
        Set<String> nombres = new HashSet<>(); BigDecimal total = BigDecimal.ZERO;
        for (ComponenteEvaluacionSolicitud item : solicitud.componentes()) {
            if (item.nombre() == null || item.nombre().isBlank() || item.nombre().strip().length() > 60) throw new BusinessRuleException("El nombre del componente es obligatorio y admite hasta 60 caracteres");
            if (!nombres.add(item.nombre().strip().toLowerCase(Locale.ROOT))) throw new BusinessRuleException("Los nombres de componentes no pueden repetirse");
            BigDecimal peso = decimal(item.peso());
            if (peso.signum() < 0 || peso.compareTo(CIEN) > 0) throw new BusinessRuleException("Cada peso debe estar entre 0 y 100");
            total = total.add(peso);
        }
        if (total.compareTo(CIEN) != 0) throw new BusinessRuleException("La suma de los pesos debe ser exactamente 100");
    }

    private BigDecimal decimal(BigDecimal value) {
        if (value == null) throw new BusinessRuleException("Los valores decimales son obligatorios");
        try {
            BigDecimal normalized = value.setScale(2, RoundingMode.UNNECESSARY);
            if (normalized.precision() - normalized.scale() > 3) throw new ArithmeticException();
            return normalized;
        } catch (ArithmeticException ex) {
            throw new BusinessRuleException("El valor excede la precisión numeric(5,2) sin redondeo");
        }
    }

    private ConfiguracionEvaluacionRespuesta respuesta(ConfiguracionEvaluacion c) {
        List<ComponenteEvaluacionRespuesta> lista = componentes.findByIdConfiguracionOrderByIdComponente(c.getIdConfiguracion())
                .stream().map(x -> new ComponenteEvaluacionRespuesta(x.getIdComponente(), x.getNombre(), x.getPeso())).toList();
        return new ConfiguracionEvaluacionRespuesta(c.getIdConfiguracion(), c.getIdGrupo(), c.getVersion(), c.getEscalaMin(),
                c.getEscalaMax(), Boolean.TRUE.equals(c.getActiva()), c.getCreadaEn(), c.getIdUsuario(), lista);
    }
}
