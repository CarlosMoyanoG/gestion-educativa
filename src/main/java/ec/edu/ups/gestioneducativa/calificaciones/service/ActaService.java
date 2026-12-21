package ec.edu.ups.gestioneducativa.calificaciones.service;

import ec.edu.ups.gestioneducativa.calificaciones.dto.ActaRespuesta;
import ec.edu.ups.gestioneducativa.calificaciones.dto.RectificacionRespuesta;
import ec.edu.ups.gestioneducativa.calificaciones.model.Acta;
import ec.edu.ups.gestioneducativa.calificaciones.model.EstadoActa;
import ec.edu.ups.gestioneducativa.calificaciones.model.Rectificacion;
import ec.edu.ups.gestioneducativa.calificaciones.repository.ActaEvaluacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.ConfiguracionEvaluacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.DetalleCalificacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.GrupoEvaluacionRepository;
import ec.edu.ups.gestioneducativa.calificaciones.repository.RectificacionEvaluacionRepository;
import ec.edu.ups.gestioneducativa.common.contract.UsuarioContexto;
import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.common.service.AccesoModuloService;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ActaService {
    private final ActaEvaluacionRepository actas;
    private final ConfiguracionEvaluacionRepository configuraciones;
    private final GrupoEvaluacionRepository grupos;
    private final DetalleCalificacionRepository detalles;
    private final RectificacionEvaluacionRepository rectificaciones;
    private final CalificacionService calificaciones;
    private final AccesoModuloService acceso;

    public ActaService(ActaEvaluacionRepository actas, ConfiguracionEvaluacionRepository configuraciones,
            GrupoEvaluacionRepository grupos,
            DetalleCalificacionRepository detalles, RectificacionEvaluacionRepository rectificaciones,
            CalificacionService calificaciones, AccesoModuloService acceso) {
        this.actas = actas;
        this.configuraciones = configuraciones;
        this.grupos = grupos;
        this.detalles = detalles;
        this.rectificaciones = rectificaciones;
        this.calificaciones = calificaciones;
        this.acceso = acceso;
    }

    @Transactional(readOnly = true)
    public ActaRespuesta consultar(Integer idGrupo) {
        acceso.exigir("calificaciones", "consultar_acta");
        if (!grupos.existsById(idGrupo)) throw new ResourceNotFoundException("No existe el grupo solicitado");
        int pendientes = calificaciones.contarNotasFinalesPendientes(idGrupo);
        return actas.findByIdGrupo(idGrupo)
                .map(acta -> respuesta(acta, pendientes))
                .orElseGet(() -> new ActaRespuesta(null, idGrupo, null, EstadoActa.ABIERTA.name(), null, pendientes));
    }

    @Transactional
    public ActaRespuesta cerrar(Integer idGrupo) {
        acceso.exigir("calificaciones", "cerrar_acta");
        grupos.bloquearPorId(idGrupo)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el grupo solicitado"));
        Acta acta = actas.bloquearPorGrupo(idGrupo).orElse(null);
        if (acta != null && EstadoActa.CERRADA.name().equals(acta.getEstado())) {
            throw new ConflictException("El acta ya está cerrada");
        }
        int cantidadDetalles = detalles.findAllByIdGrupoOrderByIdDetalle(idGrupo).size();
        if (cantidadDetalles == 0) throw new BusinessRuleException("No se puede cerrar un acta sin estudiantes matriculados");
        var configuracion = configuraciones.findByIdGrupoAndActivaTrue(idGrupo)
                .orElseThrow(() -> new ConflictException("El grupo no tiene una configuración de evaluación activa"));
        int pendientes = calificaciones.contarNotasFinalesPendientes(idGrupo);
        if (pendientes > 0) {
            throw new ConflictException("No se puede cerrar el acta: hay " + pendientes
                    + " notas finales ausentes, no publicadas o desactualizadas");
        }
        if (acta == null) acta = new Acta();
        acta.setIdGrupo(idGrupo);
        acta.setIdConfiguracion(configuracion.getIdConfiguracion());
        acta.setEstado(EstadoActa.CERRADA.name());
        acta.setFechaCierre(OffsetDateTime.now(ZoneOffset.UTC));
        acta = actas.saveAndFlush(acta);
        acceso.auditar("CERRAR_ACTA", "acta", acta.getIdActa().toString());
        return respuesta(acta, 0);
    }

    @Transactional(readOnly = true)
    public List<RectificacionRespuesta> historial(Integer idGrupo) {
        acceso.exigir("calificaciones", "consultar_rectificaciones");
        if (!grupos.existsById(idGrupo)) throw new ResourceNotFoundException("No existe el grupo solicitado");
        return rectificaciones.historialPorGrupo(idGrupo).stream().map(this::respuesta).toList();
    }

    private ActaRespuesta respuesta(Acta acta, int pendientes) {
        return new ActaRespuesta(acta.getIdActa(), acta.getIdGrupo(), acta.getIdConfiguracion(), acta.getEstado(),
                acta.getFechaCierre(), pendientes);
    }

    private RectificacionRespuesta respuesta(Rectificacion rectificacion) {
        String tipo = rectificacion.getIdCalificacion() == null ? "NOTA_FINAL" : "CALIFICACION";
        String estado = "registrada_no_publicada";
        Integer idDetalle = rectificacion.getIdDetalle();
        if (idDetalle == null && rectificacion.getCalificacion() != null) {
            idDetalle = rectificacion.getCalificacion().getIdDetalle();
        }
        return new RectificacionRespuesta(rectificacion.getIdRectificacion(), tipo, rectificacion.getIdCalificacion(),
                idDetalle, rectificacion.getValorAnterior(), rectificacion.getValorNuevo(),
                rectificacion.getIdAutor(), rectificacion.getIdAutorizador(), rectificacion.getFecha(),
                rectificacion.getMotivo(), estado);
    }
}
