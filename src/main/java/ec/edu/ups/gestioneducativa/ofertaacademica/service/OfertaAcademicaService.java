package ec.edu.ups.gestioneducativa.ofertaacademica.service;

import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.configuracion.repository.PeriodoLectivoRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.AsignaturaConsultaResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearAsignaturaRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearGrupoRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearNivelRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearPlanEstudioRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Asignatura;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Nivel;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.PlanEstudio;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.AsignaturaRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.GrupoRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.NivelRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.PlanEstudioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ec.edu.ups.gestioneducativa.personas.model.Docente;
import ec.edu.ups.gestioneducativa.personas.repository.DocenteRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.AsignacionDocente;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Sesion;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.AsignacionDocenteRepository;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.SesionRepository;
import java.time.LocalDate;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearAsignacionDocenteRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearSesionRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Espacio;
import ec.edu.ups.gestioneducativa.ofertaacademica.repository.EspacioRepository;
import ec.edu.ups.gestioneducativa.common.contract.OfertaAcademicaConsultaContract;
import ec.edu.ups.gestioneducativa.common.contract.GrupoRef;
import ec.edu.ups.gestioneducativa.common.contract.SesionRef;
import java.time.DayOfWeek;
import java.util.Optional;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.DocenteOfertaResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.GrupoOfertaResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.HorarioOfertaResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.OfertaPeriodoResponse;


@Service
@Transactional(readOnly = true)
public class OfertaAcademicaService implements OfertaAcademicaConsultaContract {

    private final PlanEstudioRepository planRepository;
    private final NivelRepository nivelRepository;
    private final AsignaturaRepository asignaturaRepository;
    private final GrupoRepository grupoRepository;
    private final PeriodoLectivoRepository periodoRepository;
    private final DocenteRepository docenteRepository;
    private final AsignacionDocenteRepository asignacionDocenteRepository;
    private final SesionRepository sesionRepository;
    private final EspacioRepository espacioRepository;

    public OfertaAcademicaService(
            PlanEstudioRepository planRepository,
            NivelRepository nivelRepository,
            AsignaturaRepository asignaturaRepository,
            GrupoRepository grupoRepository,
            PeriodoLectivoRepository periodoRepository,
            DocenteRepository docenteRepository,
            AsignacionDocenteRepository asignacionDocenteRepository,
            SesionRepository sesionRepository,
            EspacioRepository espacioRepository) {

        this.planRepository = planRepository;
        this.nivelRepository = nivelRepository;
        this.asignaturaRepository = asignaturaRepository;
        this.grupoRepository = grupoRepository;
        this.periodoRepository = periodoRepository;
        this.docenteRepository = docenteRepository;
        this.asignacionDocenteRepository = asignacionDocenteRepository;
        this.sesionRepository = sesionRepository;
        this.espacioRepository = espacioRepository;
    }

    @Transactional
    public PlanEstudio registrarPlan(CrearPlanEstudioRequest request) {
        if (request.vigenciaFin().isBefore(request.vigenciaInicio())) {
            throw new BusinessRuleException(
                    "La vigencia final no puede ser anterior a la inicial");
        }

        String codigo = request.codigo().trim();

        if (planRepository.existsByCodigo(codigo)) {
            throw new ConflictException("Ya existe un plan con ese código");
        }

        PlanEstudio plan = new PlanEstudio();
        plan.setCodigo(codigo);
        plan.setVigenciaInicio(request.vigenciaInicio());
        plan.setVigenciaFin(request.vigenciaFin());

        return planRepository.save(plan);
    }

    @Transactional
    public Nivel registrarNivel(CrearNivelRequest request) {
        if (!planRepository.existsById(request.idPlan())) {
            throw new ResourceNotFoundException(
                    "No existe el plan de estudio indicado");
        }

        if (nivelRepository.existsByIdPlanAndNumero(
                request.idPlan(), request.numero())) {
            throw new ConflictException(
                    "Ya existe ese número de nivel dentro del plan");
        }

        Nivel nivel = new Nivel();
        nivel.setIdPlan(request.idPlan());
        nivel.setNumero(request.numero());
        nivel.setNombre(request.nombre().trim());

        return nivelRepository.save(nivel);
    }

    @Transactional
    public Asignatura registrarAsignatura(CrearAsignaturaRequest request) {
        if (!nivelRepository.existsById(request.idNivel())) {
            throw new ResourceNotFoundException(
                    "No existe el nivel indicado");
        }

        String codigo = request.codigo().trim();

        if (asignaturaRepository.existsByCodigo(codigo)) {
            throw new ConflictException(
                    "Ya existe una asignatura con ese código");
        }

        Asignatura asignatura = new Asignatura();
        asignatura.setIdNivel(request.idNivel());
        asignatura.setCodigo(codigo);
        asignatura.setNombre(request.nombre().trim());
        asignatura.setCargaHoraria(request.cargaHoraria());

        return asignaturaRepository.save(asignatura);
    }

    @Transactional
    public Grupo registrarGrupo(CrearGrupoRequest request) {

        if (!asignaturaRepository.existsById(request.idAsignatura())) {
            throw new ResourceNotFoundException(
                    "No existe la asignatura indicada");
        }

        if (!periodoRepository.existsById(request.idPeriodo())) {
            throw new ResourceNotFoundException(
                    "No existe el período lectivo indicado");
        }

        String codigo = request.codigo().trim();

        if (grupoRepository.existsByIdAsignaturaAndIdPeriodoAndCodigo(
                request.idAsignatura(),
                request.idPeriodo(),
                codigo)) {
            throw new ConflictException(
                    "Ya existe un grupo con esa asignatura, período y código");
        }

        Grupo grupo = new Grupo();
        grupo.setIdAsignatura(request.idAsignatura());
        grupo.setIdPeriodo(request.idPeriodo());
        grupo.setCodigo(codigo);
        grupo.setModalidad(request.modalidad().name());
        grupo.setCupo(request.cupo());
        grupo.setCuposDisponibles(request.cupo());

        return grupoRepository.save(grupo);
    }


    @Transactional
    public AsignacionDocente registrarAsignacionDocente(
            CrearAsignacionDocenteRequest request) {

        Grupo grupo = grupoRepository.findById(request.idGrupo())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe el grupo indicado"));

        Docente docente = docenteRepository.findById(request.idDocente())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe el docente indicado"));

        if (!"ACTIVO".equals(docente.getEstado())) {
            throw new BusinessRuleException(
                    "No se puede asignar un docente que no esté activo");
        }

        var periodo = periodoRepository.findById(grupo.getIdPeriodo())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe el período lectivo del grupo"));

        LocalDate inicio = request.vigenciaInicio();
        LocalDate fin = request.vigenciaFin();

        if (fin.isBefore(inicio)) {
            throw new BusinessRuleException(
                    "La vigencia final no puede ser anterior a la inicial");
        }

        if (inicio.isBefore(periodo.getFechaInicio())
                || fin.isAfter(periodo.getFechaFin())) {
            throw new BusinessRuleException(
                    "La vigencia de la asignación debe estar dentro del período lectivo");
        }

        if (asignacionDocenteRepository
                .existsByIdGrupoAndIdDocenteAndVigenciaInicio(
                        request.idGrupo(),
                        request.idDocente(),
                        inicio)) {
            throw new ConflictException(
                    "Ya existe una asignación del docente para ese grupo y fecha de inicio");
        }

        if (hayConflictoHorario(
                request.idDocente(),
                request.idGrupo(),
                inicio,
                fin)) {
            throw new BusinessRuleException(
                    "El docente ya tiene otra asignación con conflicto de horario");
        }

        AsignacionDocente asignacion = new AsignacionDocente();
        asignacion.setIdGrupo(request.idGrupo());
        asignacion.setIdDocente(request.idDocente());
        asignacion.setRol(request.rol().trim());
        asignacion.setVigenciaInicio(inicio);
        asignacion.setVigenciaFin(fin);

        return asignacionDocenteRepository.save(asignacion);
    }

    private boolean hayConflictoHorario(
            String idDocente,
            Integer idGrupoNuevo,
            LocalDate vigenciaInicio,
            LocalDate vigenciaFin) {

        List<Sesion> sesionesNuevas =
                sesionRepository.findByIdGrupo(idGrupoNuevo);

        List<AsignacionDocente> asignacionesExistentes =
                asignacionDocenteRepository.findByIdDocente(idDocente);

        for (AsignacionDocente existente : asignacionesExistentes) {

            if (existente.getIdGrupo().equals(idGrupoNuevo)) {
                continue;
            }

            List<Sesion> sesionesExistentes =
                    sesionRepository.findByIdGrupo(existente.getIdGrupo());

            for (Sesion nueva : sesionesNuevas) {
                for (Sesion anterior : sesionesExistentes) {

                    if (!nueva.getDiaSemana().equals(anterior.getDiaSemana())) {
                        continue;
                    }

                    if (!nueva.getHoraInicio().isBefore(anterior.getHoraFin())
                            || !nueva.getHoraFin().isAfter(anterior.getHoraInicio())) {
                        continue;
                    }

                    LocalDate desde = vigenciaInicio;
                    if (desde.isBefore(existente.getVigenciaInicio())) {
                        desde = existente.getVigenciaInicio();
                    }
                    if (desde.isBefore(nueva.getFechaInicio())) {
                        desde = nueva.getFechaInicio();
                    }
                    if (desde.isBefore(anterior.getFechaInicio())) {
                        desde = anterior.getFechaInicio();
                    }

                    LocalDate hasta = vigenciaFin;
                    if (hasta.isAfter(existente.getVigenciaFin())) {
                        hasta = existente.getVigenciaFin();
                    }
                    if (hasta.isAfter(nueva.getFechaFin())) {
                        hasta = nueva.getFechaFin();
                    }
                    if (hasta.isAfter(anterior.getFechaFin())) {
                        hasta = anterior.getFechaFin();
                    }

                    if (!desde.isAfter(hasta)) {
                        int diaSemana = nueva.getDiaSemana();

                        int diasHastaCoincidencia = Math.floorMod(
                                diaSemana - desde.getDayOfWeek().getValue(),
                                7
                        );

                        LocalDate primeraCoincidencia =
                                desde.plusDays(diasHastaCoincidencia);

                        if (!primeraCoincidencia.isAfter(hasta)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    private boolean hayConflictoDocenteEnSesion(
            Integer idGrupo,
            Sesion nueva) {

        List<AsignacionDocente> asignacionesGrupo =
                asignacionDocenteRepository.findByIdGrupo(idGrupo);

        for (AsignacionDocente asignacion : asignacionesGrupo) {

            List<AsignacionDocente> asignacionesDocente =
                    asignacionDocenteRepository.findByIdDocente(
                            asignacion.getIdDocente());

            for (AsignacionDocente existente : asignacionesDocente) {

                List<Sesion> sesionesExistentes =
                        sesionRepository.findByIdGrupo(
                                existente.getIdGrupo());

                for (Sesion anterior : sesionesExistentes) {

                    LocalDate desde = nueva.getFechaInicio();

                    if (desde.isBefore(anterior.getFechaInicio())) {
                        desde = anterior.getFechaInicio();
                    }

                    if (desde.isBefore(existente.getVigenciaInicio())) {
                        desde = existente.getVigenciaInicio();
                    }

                    if (desde.isBefore(asignacion.getVigenciaInicio())) {
                        desde = asignacion.getVigenciaInicio();
                    }

                    LocalDate hasta = nueva.getFechaFin();

                    if (hasta.isAfter(anterior.getFechaFin())) {
                        hasta = anterior.getFechaFin();
                    }

                    if (hasta.isAfter(existente.getVigenciaFin())) {
                        hasta = existente.getVigenciaFin();
                    }

                    if (hasta.isAfter(asignacion.getVigenciaFin())) {
                        hasta = asignacion.getVigenciaFin();
                    }

                    if (!desde.isAfter(hasta)
                            && sesionesCoinciden(nueva, anterior, desde, hasta)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private boolean hayConflictoEspacio(Sesion nueva) {

        if (nueva.getIdEspacio() == null) {
            return false;
        }

        List<Sesion> sesionesExistentes =
                sesionRepository.findByIdEspacio(nueva.getIdEspacio());

        for (Sesion anterior : sesionesExistentes) {

            LocalDate desde = nueva.getFechaInicio();

            if (desde.isBefore(anterior.getFechaInicio())) {
                desde = anterior.getFechaInicio();
            }

            LocalDate hasta = nueva.getFechaFin();

            if (hasta.isAfter(anterior.getFechaFin())) {
                hasta = anterior.getFechaFin();
            }

            if (!desde.isAfter(hasta)
                    && sesionesCoinciden(nueva, anterior, desde, hasta)) {
                return true;
            }
        }

        return false;
    }

    private boolean sesionesCoinciden(
            Sesion nueva,
            Sesion anterior,
            LocalDate desde,
            LocalDate hasta) {

        if (!nueva.getDiaSemana().equals(anterior.getDiaSemana())) {
            return false;
        }

        if (!nueva.getHoraInicio().isBefore(anterior.getHoraFin())
                || !nueva.getHoraFin().isAfter(anterior.getHoraInicio())) {
            return false;
        }

        int diaSemana = nueva.getDiaSemana();

        int diasHastaCoincidencia = Math.floorMod(
                diaSemana - desde.getDayOfWeek().getValue(),
                7
        );

        LocalDate primeraCoincidencia =
                desde.plusDays(diasHastaCoincidencia);

        return !primeraCoincidencia.isAfter(hasta);
    }

    @Transactional
    public Sesion registrarSesion(CrearSesionRequest request) {

        Grupo grupo = grupoRepository.findById(request.idGrupo())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe el grupo indicado"));

        if (request.fechaFin().isBefore(request.fechaInicio())) {
            throw new BusinessRuleException(
                    "La fecha final no puede ser anterior a la fecha inicial");
        }

        if (!request.horaFin().isAfter(request.horaInicio())) {
            throw new BusinessRuleException(
                    "La hora final debe ser posterior a la hora inicial");
        }

        Integer idEspacio = null;

        if (Boolean.TRUE.equals(request.presencial())) {

            if (request.idEspacio() == null) {
                throw new BusinessRuleException(
                        "Las sesiones presenciales requieren un espacio");
            }

            Espacio espacio = espacioRepository.findById(request.idEspacio())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "No existe el espacio indicado"));

            if (!Boolean.TRUE.equals(espacio.getActivo())) {
                throw new BusinessRuleException(
                        "No se puede asignar un espacio inactivo");
            }

            if (espacio.getCapacidad() < grupo.getCupo()) {
                throw new BusinessRuleException(
                        "La capacidad del espacio no cubre el cupo del grupo");
            }

            idEspacio = espacio.getIdEspacio();
        }

        Sesion sesion = new Sesion();
        sesion.setIdGrupo(grupo.getIdGrupo());
        sesion.setIdEspacio(idEspacio);
        sesion.setDiaSemana(request.diaSemana());
        sesion.setFechaInicio(request.fechaInicio());
        sesion.setFechaFin(request.fechaFin());
        sesion.setHoraInicio(request.horaInicio());
        sesion.setHoraFin(request.horaFin());
        sesion.setPresencial(request.presencial());

        if (hayConflictoDocenteEnSesion(grupo.getIdGrupo(), sesion)) {
            throw new BusinessRuleException(
                    "Un docente del grupo ya tiene otra sesión con conflicto de horario");
        }

        if (hayConflictoEspacio(sesion)) {
            throw new BusinessRuleException(
                    "El espacio ya está ocupado por otra sesión en ese horario");
        }

        return sesionRepository.save(sesion);

    }

    public List<AsignaturaConsultaResponse> consultarAsignaturas(
            Integer idPlan, Integer idNivel) {

        PlanEstudio plan = planRepository.findById(idPlan)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe el plan de estudio indicado"));

        Nivel nivel = nivelRepository.findById(idNivel)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe el nivel indicado"));

        if (!nivel.getIdPlan().equals(idPlan)) {
            throw new ResourceNotFoundException(
                    "El nivel indicado no pertenece al plan de estudio");
        }

        List<Asignatura> asignaturas =
                asignaturaRepository.buscarPorPlanYNivel(idPlan, idNivel);

        return asignaturas.stream()
                .map(asignatura -> new AsignaturaConsultaResponse(
                        asignatura.getCodigo(),
                        asignatura.getNombre(),
                        asignatura.getCargaHoraria(),
                        plan.getVigenciaInicio(),
                        plan.getVigenciaFin()))
                .toList();
    }

    public OfertaPeriodoResponse consultarOfertaPeriodo(Integer idPeriodo) {
        var periodo = periodoRepository.findById(idPeriodo)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe el período lectivo indicado"));

        List<GrupoOfertaResponse> grupos = grupoRepository
                .findByIdPeriodo(idPeriodo)
                .stream()
                .map(grupo -> {
                    Asignatura asignatura = asignaturaRepository
                            .findById(grupo.getIdAsignatura())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "No existe la asignatura del grupo"));

                    List<DocenteOfertaResponse> docentes =
                            asignacionDocenteRepository
                                    .findByIdGrupo(grupo.getIdGrupo())
                                    .stream()
                                    .filter(asignacion ->
                                            !asignacion.getVigenciaInicio()
                                                    .isAfter(periodo.getFechaFin())
                                            && !asignacion.getVigenciaFin()
                                                    .isBefore(periodo.getFechaInicio()))
                                    .map(asignacion -> {
                                        Docente docente = docenteRepository
                                                .findById(asignacion.getIdDocente())
                                                .orElseThrow(() ->
                                                        new ResourceNotFoundException(
                                                                "No existe el docente asignado"));

                                        return new DocenteOfertaResponse(
                                                docente.getIdDocente(),
                                                docente.getNombres(),
                                                docente.getApellidos(),
                                                asignacion.getRol(),
                                                asignacion.getVigenciaInicio(),
                                                asignacion.getVigenciaFin());
                                    })
                                    .toList();

                    List<HorarioOfertaResponse> horarios =
                            sesionRepository.findByIdGrupo(grupo.getIdGrupo())
                                    .stream()
                                    .map(sesion -> {
                                        String codigoEspacio = null;

                                        if (sesion.getIdEspacio() != null) {
                                            codigoEspacio = espacioRepository
                                                    .findById(sesion.getIdEspacio())
                                                    .map(Espacio::getCodigo)
                                                    .orElse(null);
                                        }

                                        return new HorarioOfertaResponse(
                                                sesion.getIdSesion(),
                                                sesion.getDiaSemana(),
                                                sesion.getFechaInicio(),
                                                sesion.getFechaFin(),
                                                sesion.getHoraInicio(),
                                                sesion.getHoraFin(),
                                                sesion.getPresencial(),
                                                sesion.getIdEspacio(),
                                                codigoEspacio);
                                    })
                                    .toList();

                    return new GrupoOfertaResponse(
                            grupo.getIdGrupo(),
                            grupo.getCodigo(),
                            asignatura.getIdAsignatura(),
                            asignatura.getCodigo(),
                            asignatura.getNombre(),
                            grupo.getModalidad(),
                            grupo.getCupo(),
                            grupo.getCuposDisponibles(),
                            docentes,
                            horarios);
                })
                .toList();

        return new OfertaPeriodoResponse(
                periodo.getIdPeriodo(),
                periodo.getCodigo(),
                periodo.getFechaInicio(),
                periodo.getFechaFin(),
                grupos);
    }

    @Override
    public Optional<GrupoRef> buscarGrupo(Integer idGrupo) {
        return grupoRepository.findById(idGrupo)
                .map(this::convertirGrupoRef);
    }

    @Override
    public List<GrupoRef> buscarGrupos(Integer idPeriodo) {
        return grupoRepository.findByIdPeriodo(idPeriodo)
                .stream()
                .map(this::convertirGrupoRef)
                .toList();
    }

    private GrupoRef convertirGrupoRef(Grupo grupo) {

        Asignatura asignatura = asignaturaRepository.findById(
                grupo.getIdAsignatura())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe la asignatura del grupo"));

        var periodo = periodoRepository.findById(grupo.getIdPeriodo())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe el período lectivo del grupo"));

        List<SesionRef> sesiones = sesionRepository
                .findByIdGrupo(grupo.getIdGrupo())
                .stream()
                .map(sesion -> new SesionRef(
                        sesion.getIdSesion(),
                        sesion.getIdGrupo(),
                        sesion.getIdEspacio(),
                        DayOfWeek.of(sesion.getDiaSemana()),
                        sesion.getFechaInicio(),
                        sesion.getFechaFin(),
                        sesion.getHoraInicio(),
                        sesion.getHoraFin(),
                        Boolean.TRUE.equals(sesion.getPresencial())))
                .toList();

        return new GrupoRef(
                asignatura.getIdAsignatura(),
                asignatura.getCodigo(),
                asignatura.getNombre(),
                grupo.getIdGrupo(),
                grupo.getCodigo(),
                grupo.getIdPeriodo(),
                periodo.getCodigo(),
                grupo.getCuposDisponibles(),
                sesiones);
    }

}
