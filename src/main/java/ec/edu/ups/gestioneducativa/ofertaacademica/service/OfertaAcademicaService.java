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

@Service
@Transactional(readOnly = true)
public class OfertaAcademicaService {

    private final PlanEstudioRepository planRepository;
    private final NivelRepository nivelRepository;
    private final AsignaturaRepository asignaturaRepository;
    private final GrupoRepository grupoRepository;
    private final PeriodoLectivoRepository periodoRepository;

    public OfertaAcademicaService(
            PlanEstudioRepository planRepository,
            NivelRepository nivelRepository,
            AsignaturaRepository asignaturaRepository,
            GrupoRepository grupoRepository,
            PeriodoLectivoRepository periodoRepository) {
        this.planRepository = planRepository;
        this.nivelRepository = nivelRepository;
        this.asignaturaRepository = asignaturaRepository;
        this.grupoRepository = grupoRepository;
        this.periodoRepository = periodoRepository;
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
}
