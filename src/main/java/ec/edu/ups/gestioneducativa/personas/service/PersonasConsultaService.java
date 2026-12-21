package ec.edu.ups.gestioneducativa.personas.service;

import ec.edu.ups.gestioneducativa.common.contract.DocenteRef;
import ec.edu.ups.gestioneducativa.common.contract.EstudianteRef;
import ec.edu.ups.gestioneducativa.common.contract.PersonasConsultaContract;
import ec.edu.ups.gestioneducativa.personas.repository.DocenteRepository;
import ec.edu.ups.gestioneducativa.personas.repository.EstudianteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class PersonasConsultaService implements PersonasConsultaContract {
    private final EstudianteRepository estudiantes;
    private final DocenteRepository docentes;

    public PersonasConsultaService(EstudianteRepository estudiantes, DocenteRepository docentes) {
        this.estudiantes = estudiantes;
        this.docentes = docentes;
    }

    @Override
    public Optional<EstudianteRef> buscarEstudiante(String idEstudiante) {
        if (idEstudiante == null || idEstudiante.isBlank()) return Optional.empty();
        return estudiantes.findById(idEstudiante.trim()).map(PersonasConsultaService::referencia);
    }

    @Override
    public Optional<EstudianteRef> buscarEstudiantePorCedula(String cedula) {
        if (cedula == null || cedula.isBlank()) return Optional.empty();
        return estudiantes.findByCedula(cedula.trim()).map(PersonasConsultaService::referencia);
    }

    @Override
    public Optional<DocenteRef> buscarDocente(String idDocente) {
        if (idDocente == null || idDocente.isBlank()) return Optional.empty();
        return docentes.findById(idDocente.trim())
                .map(docente -> new DocenteRef(docente.getIdDocente(), docente.getNombres(),
                        "ACTIVO".equalsIgnoreCase(docente.getEstado())));
    }

    private static EstudianteRef referencia(ec.edu.ups.gestioneducativa.personas.model.Estudiante estudiante) {
        return new EstudianteRef(estudiante.getIdEstudiante(), estudiante.getCedula(),
                estudiante.getNombres(), estudiante.getApellidos());
    }
}
