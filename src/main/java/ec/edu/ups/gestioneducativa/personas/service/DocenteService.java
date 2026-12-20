
package ec.edu.ups.gestioneducativa.personas.service;

import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.personas.dto.CrearDocenteRequest;
import ec.edu.ups.gestioneducativa.personas.model.Docente;
import ec.edu.ups.gestioneducativa.personas.repository.DocenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DocenteService {

    private final DocenteRepository repository;

    public DocenteService(DocenteRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Docente registrarDocente(CrearDocenteRequest request) {

        if (request == null) {
            throw new BusinessRuleException(
                    "Los datos del docente son obligatorios");
        }

        String idDocente = request.idDocente() == null
                ? null : request.idDocente().trim();

        String nombres = request.nombres() == null
                ? null : request.nombres().trim();

        String apellidos = request.apellidos() == null
                ? null : request.apellidos().trim();

        String correo = request.correo() == null
                ? null : request.correo().trim();

        String estado = request.estado() == null
                ? null : request.estado().trim();

        String areaAcademica = request.areaAcademica() == null
                ? null : request.areaAcademica().trim();

        String cedula = request.cedula() == null
                ? null : request.cedula().trim();

        if (idDocente == null || idDocente.isBlank()) {
            throw new BusinessRuleException(
                    "El identificador del docente es obligatorio");
        }

        if (idDocente.length() > 20) {
            throw new BusinessRuleException(
                    "El identificador no puede superar los 20 caracteres");
        }

        if (nombres == null || nombres.isBlank()) {
            throw new BusinessRuleException(
                    "Los nombres del docente son obligatorios");
        }

        if (nombres.length() > 80) {
            throw new BusinessRuleException(
                    "Los nombres no pueden superar los 80 caracteres");
        }

        if (apellidos == null || apellidos.isBlank()) {
            throw new BusinessRuleException(
                    "Los apellidos del docente son obligatorios");
        }

        if (apellidos.length() > 80) {
            throw new BusinessRuleException(
                    "Los apellidos no pueden superar los 80 caracteres");
        }

        if (correo == null || correo.isBlank()) {
            throw new BusinessRuleException(
                    "El correo del docente es obligatorio");
        }

        if (correo.length() > 120) {
            throw new BusinessRuleException(
                    "El correo no puede superar los 120 caracteres");
        }

        if (estado == null
                || (!estado.equals("ACTIVO")
                && !estado.equals("INACTIVO"))) {
            throw new BusinessRuleException(
                    "El estado debe ser ACTIVO o INACTIVO");
        }

        if (areaAcademica == null || areaAcademica.isBlank()) {
            throw new BusinessRuleException(
                    "El área académica es obligatoria");
        }

        if (areaAcademica.length() > 80) {
            throw new BusinessRuleException(
                    "El área académica no puede superar los 80 caracteres");
        }

        if (cedula != null && cedula.isBlank()) {
            cedula = null;
        }

        if (cedula != null && cedula.length() > 10) {
            throw new BusinessRuleException(
                    "La cédula no puede superar los 10 caracteres");
        }

        if (repository.existsById(idDocente)) {
            throw new ConflictException(
                    "Ya existe un docente con ese identificador");
        }

        if (cedula != null && repository.existsByCedula(cedula)) {
            throw new ConflictException(
                    "Ya existe un docente con esa cédula");
        }

        Docente docente = new Docente();
        docente.setIdDocente(idDocente);
        docente.setNombres(nombres);
        docente.setApellidos(apellidos);
        docente.setCorreo(correo);
        docente.setEstado(estado);
        docente.setAreaAcademica(areaAcademica);
        docente.setCedula(cedula);

        return repository.save(docente);
    }
}
