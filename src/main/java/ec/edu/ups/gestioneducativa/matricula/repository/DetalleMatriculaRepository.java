package ec.edu.ups.gestioneducativa.matricula.repository;

import ec.edu.ups.gestioneducativa.matricula.model.DetalleMatricula;
import org.springframework.data.repository.Repository;
import java.util.List;

public interface DetalleMatriculaRepository extends Repository<DetalleMatricula, Integer> {
    List<DetalleMatricula> findByIdEstudianteAndIdPeriodo(String estudiante, Integer periodo);
}
