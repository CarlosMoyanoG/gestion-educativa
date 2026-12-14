package ec.edu.ups.gestioneducativa.common.contract;
import java.util.Optional;
/** Owner: Juan. Consumers: Pedro, Carlos, Mateo. Read-only catalog contract for RF-06..09. Implementations map missing identifiers to empty Optional; active-state checks belong to the owning service. */
public interface PersonasConsultaContract { Optional<EstudianteRef> buscarEstudiante(String idEstudiante); Optional<EstudianteRef> buscarEstudiantePorCedula(String cedula); Optional<DocenteRef> buscarDocente(String idDocente); }
