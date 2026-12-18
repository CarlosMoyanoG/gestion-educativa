package ec.edu.ups.gestioneducativa.matricula.service;

import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.common.exception.*;
import ec.edu.ups.gestioneducativa.matricula.dto.SeleccionRequest;
import ec.edu.ups.gestioneducativa.matricula.repository.DetalleMatriculaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
public class SeleccionService implements MatriculasConfirmadasContract {
    private final Optional<PersonasConsultaContract> personas;
    private final Optional<PeriodosConsultaContract> periodos;
    private final Optional<OfertaAcademicaConsultaContract> oferta;
    private final DetalleMatriculaRepository detalles;

    public SeleccionService(Optional<PersonasConsultaContract> personas,
                            Optional<PeriodosConsultaContract> periodos,
                            Optional<OfertaAcademicaConsultaContract> oferta,
                            DetalleMatriculaRepository detalles) {
        this.personas = personas;
        this.periodos = periodos;
        this.oferta = oferta;
        this.detalles = detalles;
    }

    public static class CatalogoNoDisponible extends RuntimeException {}

    private GrupoRef grupo(Integer id) {
        return oferta.orElseThrow(CatalogoNoDisponible::new).buscarGrupo(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el grupo " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<GrupoRef> consultarGruposConfirmados(String estudiante, Integer periodo) {
        return detalles.findByIdEstudianteAndIdPeriodo(estudiante, periodo).stream()
                .map(detalle -> grupo(detalle.getIdGrupo())).toList();
    }

    @Transactional(readOnly = true)
    public void validar(SeleccionRequest solicitud) {
        String estudiante = solicitud.idEstudiante();
        Integer periodo = solicitud.idPeriodo();
        personas.orElseThrow(CatalogoNoDisponible::new).buscarEstudiante(estudiante)
                .orElseThrow(() -> new ResourceNotFoundException("Estudiante no encontrado"));
        var referencia = periodos.orElseThrow(CatalogoNoDisponible::new).buscarPeriodo(periodo)
                .orElseThrow(() -> new ResourceNotFoundException("Período no encontrado"));
        if (!referencia.activo()) {
            throw new BusinessRuleException("El período está inactivo");
        }

        var anteriores = new ArrayList<>(consultarGruposConfirmados(estudiante, periodo));
        var ids = new HashSet<Integer>();
        anteriores.forEach(g -> ids.add(g.idGrupo()));
        for (Integer id : solicitud.grupos()) {
            if (!ids.add(id)) {
                throw new ConflictException("Grupo repetido o ya matriculado: " + id);
            }
            var actual = grupo(id);
            if (!periodo.equals(actual.idPeriodo())) {
                throw new BusinessRuleException("Grupo de otro período: " + id);
            }
            if (actual.cuposDisponibles() <= 0) {
                throw new ConflictException("Sin cupos en el grupo " + id);
            }
            for (var previo : anteriores) {
                for (var a : previo.sesiones()) {
                    for (var b : actual.sesiones()) {
                        if (coinciden(a, b)) {
                            throw new ConflictException("Choque entre grupo %d sesión %d y grupo %d sesión %d"
                                    .formatted(a.idGrupo(), a.idSesion(), b.idGrupo(), b.idSesion()));
                        }
                    }
                }
            }
            anteriores.add(actual);
        }
    }

    static boolean coinciden(SesionRef a, SesionRef b) {
        if (a.dia() != b.dia() || !a.horaInicio().isBefore(b.horaFin())
                || !b.horaInicio().isBefore(a.horaFin())) {
            return false;
        }
        var inicio = a.fechaInicio().isAfter(b.fechaInicio()) ? a.fechaInicio() : b.fechaInicio();
        var fin = a.fechaFin().isBefore(b.fechaFin()) ? a.fechaFin() : b.fechaFin();
        return !inicio.with(TemporalAdjusters.nextOrSame(a.dia())).isAfter(fin);
    }
}
