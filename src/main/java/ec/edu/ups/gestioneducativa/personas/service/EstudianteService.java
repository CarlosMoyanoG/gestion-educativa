
package ec.edu.ups.gestioneducativa.personas.service;

import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.personas.dto.FichaEstudianteResponse;
import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import ec.edu.ups.gestioneducativa.personas.repository.EstudianteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EstudianteService {

    private final EstudianteRepository repository;

    public EstudianteService(EstudianteRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Estudiante registrarEstudiante(Estudiante estudiante) {

        if (estudiante == null) {
            throw new BusinessRuleException(
                    "Los datos del estudiante son obligatorios");
        }

        if (estudiante.getCorreo() != null
                && estudiante.getCorreo().isBlank()) {
        estudiante.setCorreo(null);
        }

        if (estudiante.getTelefono() != null
                && estudiante.getTelefono().isBlank()) {
        estudiante.setTelefono(null);
        }

        if (estudiante.getCedula() != null
                && estudiante.getCedula().isBlank()) {
        estudiante.setCedula(null);
        }

        if (estudiante.getTipoDocumento() != null
                && estudiante.getTipoDocumento().isBlank()) {
        estudiante.setTipoDocumento(null);
        }

        if (estudiante.getNumeroDocumento() != null
                && estudiante.getNumeroDocumento().isBlank()) {
        estudiante.setNumeroDocumento(null);
        }

        if (estudiante.getIdEstudiante() == null
                || estudiante.getIdEstudiante().isBlank()) {
            throw new BusinessRuleException(
                    "El identificador del estudiante es obligatorio");
        }

        if (estudiante.getIdEstudiante().length() > 20) {
            throw new BusinessRuleException(
                    "El identificador no puede superar los 20 caracteres");
        }

        if (estudiante.getNombres() == null
                || estudiante.getNombres().isBlank()) {
            throw new BusinessRuleException(
                    "Los nombres del estudiante son obligatorios");
        }

        if (estudiante.getNombres().length() > 80) {
            throw new BusinessRuleException(
                    "Los nombres no pueden superar los 80 caracteres");
        }

        if (estudiante.getApellidos() == null
                || estudiante.getApellidos().isBlank()) {
            throw new BusinessRuleException(
                    "Los apellidos del estudiante son obligatorios");
        }

        if (estudiante.getApellidos().length() > 80) {
            throw new BusinessRuleException(
                    "Los apellidos no pueden superar los 80 caracteres");
        }

        if (estudiante.getFechaNacimiento() == null) {
            throw new BusinessRuleException(
                    "La fecha de nacimiento es obligatoria");
        }

        if ((estudiante.getCorreo() == null
                || estudiante.getCorreo().isBlank())
                && (estudiante.getTelefono() == null
                || estudiante.getTelefono().isBlank())) {
            throw new BusinessRuleException(
                    "El estudiante debe tener al menos un medio de contacto");
        }

        if (estudiante.getCorreo() != null
                && estudiante.getCorreo().length() > 120) {
            throw new BusinessRuleException(
                    "El correo no puede superar los 120 caracteres");
        }

        if (estudiante.getTelefono() != null
                && estudiante.getTelefono().length() > 20) {
            throw new BusinessRuleException(
                    "El teléfono no puede superar los 20 caracteres");
        }

        boolean tieneParteDocumentoAlternativo =
                estudiante.getTipoDocumento() != null
                || estudiante.getNumeroDocumento() != null;

        if (tieneParteDocumentoAlternativo
                && (estudiante.getTipoDocumento() == null
                || estudiante.getNumeroDocumento() == null)) {
        throw new BusinessRuleException(
                "El documento alternativo debe incluir tipo y número");
        }
        
        boolean tieneCedula = estudiante.getCedula() != null
                && !estudiante.getCedula().isBlank();

        boolean tieneDocumentoAlternativo =
                estudiante.getTipoDocumento() != null
                && !estudiante.getTipoDocumento().isBlank()
                && estudiante.getNumeroDocumento() != null
                && !estudiante.getNumeroDocumento().isBlank();

        if (!tieneCedula && !tieneDocumentoAlternativo) {
            throw new BusinessRuleException(
                    "Debe proporcionar una cédula o un documento alternativo completo");
        }

        if (estudiante.getCedula() != null
                && estudiante.getCedula().length() > 10) {
            throw new BusinessRuleException(
                    "La cédula no puede superar los 10 caracteres");
        }

        if (estudiante.getTipoDocumento() != null
                && estudiante.getTipoDocumento().length() > 15) {
            throw new BusinessRuleException(
                    "El tipo de documento no puede superar los 15 caracteres");
        }

        if (estudiante.getNumeroDocumento() != null
                && estudiante.getNumeroDocumento().length() > 30) {
            throw new BusinessRuleException(
                    "El número de documento no puede superar los 30 caracteres");
        }

        if (repository.existsById(estudiante.getIdEstudiante())) {
            throw new ConflictException(
                    "Ya existe un estudiante con ese identificador");
        }

        if (tieneCedula
                && repository.existsByCedula(estudiante.getCedula())) {
            throw new ConflictException(
                    "Ya existe un estudiante con esa cédula");
        }

        if (tieneDocumentoAlternativo
                && repository.existsByTipoDocumentoAndNumeroDocumento(
                estudiante.getTipoDocumento(),
                estudiante.getNumeroDocumento())) {
            throw new ConflictException(
                    "Ya existe un estudiante con ese documento");
        }

        return repository.save(estudiante);
    }

    // Buscar estudiantes por coincidencia parcial de apellidos.
    public List<FichaEstudianteResponse> buscarPorApellidos(
            String apellidos) {

        if (apellidos == null || apellidos.isBlank()) {
            throw new BusinessRuleException(
                    "Debe proporcionar los apellidos para realizar la búsqueda");
        }

        List<Estudiante> estudiantes =
                repository.findByApellidosContainingIgnoreCase(
                        apellidos.trim());

        return estudiantes.stream()
                .map(this::construirFicha)
                .toList();
    }

    // Consultar la ficha completa de un estudiante.
    public FichaEstudianteResponse consultarFicha(
            String idEstudiante) {

        if (idEstudiante == null || idEstudiante.isBlank()) {
            throw new BusinessRuleException(
                    "El identificador del estudiante es obligatorio");
        }

        Estudiante estudiante = repository.findById(idEstudiante)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el estudiante solicitado"));

        return construirFicha(estudiante);
    }

    // Construir la ficha y determinar su estado de inscripción.
    private FichaEstudianteResponse construirFicha(
            Estudiante estudiante) {

        long matriculasActivas =
                repository.contarMatriculasEnPeriodoActivo(
                        estudiante.getIdEstudiante());

        String estadoInscripcion = matriculasActivas > 0
                ? "INSCRITO"
                : "SIN MATRÍCULA";

        return new FichaEstudianteResponse(
                estudiante.getIdEstudiante(),
                estudiante.getNombres(),
                estudiante.getApellidos(),
                estudiante.getFechaNacimiento(),
                estudiante.getCorreo(),
                estudiante.getTelefono(),
                estudiante.getCedula(),
                estudiante.getTipoDocumento(),
                estudiante.getNumeroDocumento(),
                estadoInscripcion
        );
    }
}
