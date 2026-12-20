package ec.edu.ups.gestioneducativa.personas.repository;

import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EstudianteRepository
        extends JpaRepository<Estudiante, String> {

    Optional<Estudiante> findByCedula(String cedula);

    Optional<Estudiante> findByTipoDocumentoAndNumeroDocumento(
            String tipoDocumento,
            String numeroDocumento);

    boolean existsByCedula(String cedula);

    boolean existsByTipoDocumentoAndNumeroDocumento(
            String tipoDocumento,
            String numeroDocumento);

    // Buscar estudiantes por coincidencia parcial de apellidos.
    List<Estudiante> findByApellidosContainingIgnoreCase(
            String apellidos);

    // Contar matrículas vinculadas a períodos lectivos activos.
    @Query("""
            SELECT COUNT(m)
            FROM Matricula m
            WHERE m.idEstudiante = :idEstudiante
            AND m.periodoLectivo.estado = 'ACTIVO'
            """)
    long contarMatriculasEnPeriodoActivo(
            @Param("idEstudiante") String idEstudiante);
}