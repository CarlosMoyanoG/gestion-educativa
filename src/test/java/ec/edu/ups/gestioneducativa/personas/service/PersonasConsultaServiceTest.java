package ec.edu.ups.gestioneducativa.personas.service;

import ec.edu.ups.gestioneducativa.personas.model.Docente;
import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import ec.edu.ups.gestioneducativa.common.contract.DocenteRef;
import ec.edu.ups.gestioneducativa.common.contract.EstudianteRef;
import ec.edu.ups.gestioneducativa.personas.repository.DocenteRepository;
import ec.edu.ups.gestioneducativa.personas.repository.EstudianteRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PersonasConsultaServiceTest {
    private final EstudianteRepository estudiantes = mock(EstudianteRepository.class);
    private final DocenteRepository docentes = mock(DocenteRepository.class);
    private final PersonasConsultaService service = new PersonasConsultaService(estudiantes, docentes);

    @Test
    void consultaEstudiantePorIdentificadorYCedulaConReferenciasCompartidas() {
        Estudiante estudiante = new Estudiante();
        estudiante.setIdEstudiante("E-1");
        estudiante.setCedula("0102030405");
        estudiante.setNombres("Ana");
        estudiante.setApellidos("Prueba");
        when(estudiantes.findById("E-1")).thenReturn(Optional.of(estudiante));
        when(estudiantes.findByCedula("0102030405")).thenReturn(Optional.of(estudiante));

        assertThat(service.buscarEstudiante(" E-1 "))
                .contains(new EstudianteRef("E-1", "0102030405", "Ana", "Prueba"));
        assertThat(service.buscarEstudiantePorCedula("0102030405"))
                .contains(new EstudianteRef("E-1", "0102030405", "Ana", "Prueba"));
        assertThat(service.buscarEstudiante(" ")).isEmpty();
    }

    @Test
    void consultaEstadoDeDocenteYNoInventaPersonas() {
        Docente docente = new Docente();
        docente.setIdDocente("D-1");
        docente.setNombres("Luis");
        docente.setEstado("INACTIVO");
        when(docentes.findById("D-1")).thenReturn(Optional.of(docente));

        assertThat(service.buscarDocente("D-1")).contains(new DocenteRef("D-1", "Luis", false));
        assertThat(service.buscarDocente(" ")).isEmpty();
    }
}
