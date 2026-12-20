package ec.edu.ups.gestioneducativa.personas.repository;

import ec.edu.ups.gestioneducativa.personas.model.Docente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocenteRepository extends JpaRepository<Docente, String> {

    Optional<Docente> findByCedula(String cedula);

    boolean existsByCedula(String cedula);

    List<Docente> findByApellidosContainingIgnoreCase(String apellidos);
}