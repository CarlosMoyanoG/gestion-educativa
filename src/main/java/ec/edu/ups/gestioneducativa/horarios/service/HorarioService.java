
package ec.edu.ups.gestioneducativa.horarios.service;

import ec.edu.ups.gestioneducativa.common.contract.MatriculasConfirmadasContract;
import ec.edu.ups.gestioneducativa.common.contract.GrupoRef;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import ec.edu.ups.gestioneducativa.configuracion.repository.PeriodoLectivoRepository;
import ec.edu.ups.gestioneducativa.horarios.dto.HorarioResponse;
import ec.edu.ups.gestioneducativa.horarios.dto.HorarioSesionResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.AsignacionDocente;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Sesion;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.AsignacionDocenteRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.GrupoRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.SesionRepository;
import ec.edu.ups.gestioneducativa.personas.repository.DocenteRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class HorarioService {

    private final MatriculasConfirmadasContract matriculasContract;
    private final PeriodoLectivoRepository periodoRepository;
    private final DocenteRepository docenteRepository;
    private final GrupoRepository grupoRepository;
    private final AsignacionDocenteRepository asignacionDocenteRepository;
    private final SesionRepository sesionRepository;

    public HorarioService(
            MatriculasConfirmadasContract matriculasContract,
            PeriodoLectivoRepository periodoRepository,
            DocenteRepository docenteRepository,
            GrupoRepository grupoRepository,
            AsignacionDocenteRepository asignacionDocenteRepository,
            SesionRepository sesionRepository) {

        this.matriculasContract = matriculasContract;
        this.periodoRepository = periodoRepository;
        this.docenteRepository = docenteRepository;
        this.grupoRepository = grupoRepository;
        this.asignacionDocenteRepository = asignacionDocenteRepository;
        this.sesionRepository = sesionRepository;
    }

    public HorarioResponse consultarHorarioEstudiante(
            String idEstudiante,
            Integer idPeriodo) {

        PeriodoLectivo periodo = buscarPeriodo(idPeriodo);

        List<GrupoRef> grupos =
                matriculasContract.consultarGruposConfirmados(
                        idEstudiante, idPeriodo);

        List<HorarioSesionResponse> sesiones = new ArrayList<>();

        for (GrupoRef grupo : grupos) {
            if (grupo.idPeriodo().equals(idPeriodo)) {
                agregarSesiones(grupo.idGrupo(), periodo, sesiones);
            }
        }

        return crearRespuesta(periodo, sesiones);
    }

    
    public HorarioResponse consultarHorarioDocente(
            String idDocente,
            Integer idPeriodo) {

        PeriodoLectivo periodo = buscarPeriodo(idPeriodo);

        if (!docenteRepository.existsById(idDocente)) {
            throw new ResourceNotFoundException(
                    "No existe el docente indicado");
        }

        List<AsignacionDocente> asignaciones =
                asignacionDocenteRepository.findByIdDocente(idDocente);

        List<HorarioSesionResponse> sesiones = new ArrayList<>();
        List<Integer> sesionesProcesadas = new ArrayList<>();

        for (AsignacionDocente asignacion : asignaciones) {
            boolean vigente =
                    !asignacion.getVigenciaInicio().isAfter(periodo.getFechaFin())
                    && !asignacion.getVigenciaFin().isBefore(periodo.getFechaInicio());

            if (vigente) {
                Grupo grupo = grupoRepository.findById(
                        asignacion.getIdGrupo()).orElse(null);

                if (grupo != null
                        && grupo.getIdPeriodo().equals(idPeriodo)) {

                    List<Sesion> sesionesGrupo =
                            sesionRepository.findByIdGrupo(grupo.getIdGrupo());

                    for (Sesion sesion : sesionesGrupo) {
                        boolean coincidePeriodo =
                                !sesion.getFechaInicio().isAfter(periodo.getFechaFin())
                                && !sesion.getFechaFin().isBefore(periodo.getFechaInicio());

                        boolean coincideVigencia =
                                !sesion.getFechaInicio().isAfter(asignacion.getVigenciaFin())
                                && !sesion.getFechaFin().isBefore(asignacion.getVigenciaInicio());

                        if (coincidePeriodo
                                && coincideVigencia
                                && !sesionesProcesadas.contains(sesion.getIdSesion())) {

                            agregarSesion(sesion, sesiones);
                            sesionesProcesadas.add(sesion.getIdSesion());
                        }
                    }
                }
            }
        }

        return crearRespuesta(periodo, sesiones);
    }


    public HorarioResponse consultarHorarioGrupo(
            Integer idGrupo,
            Integer idPeriodo) {

        PeriodoLectivo periodo = buscarPeriodo(idPeriodo);

        Grupo grupo = grupoRepository.findById(idGrupo)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe el grupo indicado"));

        if (!grupo.getIdPeriodo().equals(idPeriodo)) {
            throw new ResourceNotFoundException(
                    "El grupo no pertenece al período indicado");
        }

        List<HorarioSesionResponse> sesiones = new ArrayList<>();

        agregarSesiones(idGrupo, periodo, sesiones);

        return crearRespuesta(periodo, sesiones);
    }

    private PeriodoLectivo buscarPeriodo(Integer idPeriodo) {
        return periodoRepository.findById(idPeriodo)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe el período lectivo indicado"));
    }

    private void agregarSesiones(
            Integer idGrupo,
            PeriodoLectivo periodo,
            List<HorarioSesionResponse> resultado) {

        List<Sesion> sesiones = sesionRepository.findByIdGrupo(idGrupo);

        for (Sesion sesion : sesiones) {
            boolean coincidePeriodo =
                    !sesion.getFechaInicio().isAfter(periodo.getFechaFin())
                    && !sesion.getFechaFin().isBefore(periodo.getFechaInicio());

            if (coincidePeriodo) {
                agregarSesion(sesion, resultado);
            }
        }
    }

    private void agregarSesion(
            Sesion sesion,
            List<HorarioSesionResponse> resultado) {

        Grupo grupo = sesion.getGrupo();

        String codigoEspacio = null;

        if (sesion.getEspacio() != null) {
            codigoEspacio = sesion.getEspacio().getCodigo();
        }

        HorarioSesionResponse response = new HorarioSesionResponse(
                sesion.getIdSesion(),
                grupo.getIdGrupo(),
                grupo.getCodigo(),
                grupo.getAsignatura().getIdAsignatura(),
                grupo.getAsignatura().getCodigo(),
                grupo.getAsignatura().getNombre(),
                sesion.getDiaSemana(),
                sesion.getFechaInicio(),
                sesion.getFechaFin(),
                sesion.getHoraInicio(),
                sesion.getHoraFin(),
                sesion.getPresencial(),
                sesion.getIdEspacio(),
                codigoEspacio
        );

        resultado.add(response);
    }

    private HorarioResponse crearRespuesta(
            PeriodoLectivo periodo,
            List<HorarioSesionResponse> sesiones) {

        sesiones.sort(
                Comparator.comparing(HorarioSesionResponse::diaSemana)
                        .thenComparing(HorarioSesionResponse::horaInicio)
        );

        return new HorarioResponse(
                periodo.getIdPeriodo(),
                periodo.getCodigo(),
                periodo.getFechaInicio(),
                periodo.getFechaFin(),
                sesiones
        );
    }
}
