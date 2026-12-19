
package ec.edu.ups.gestioneducativa.personas.controller;

import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.personas.dto.CrearEstudianteRequest;
import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import ec.edu.ups.gestioneducativa.personas.service.EstudianteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/estudiantes")
public class EstudianteController {

    private final EstudianteService service;
    private final SeguridadContract seguridad;

    public EstudianteController(
            EstudianteService service,
            SeguridadContract seguridad) {
        this.service = service;
        this.seguridad = seguridad;
    }

    @PostMapping
    public ResponseEntity<Void> registrarEstudiante(
            @Valid @RequestBody CrearEstudianteRequest request) {

        if (!seguridad.autorizado("personas", "crear")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Estudiante estudiante = new Estudiante();

        estudiante.setIdEstudiante(request.idEstudiante());
        estudiante.setNombres(request.nombres());
        estudiante.setApellidos(request.apellidos());
        estudiante.setFechaNacimiento(request.fechaNacimiento());
        estudiante.setCorreo(request.correo());
        estudiante.setTelefono(request.telefono());
        estudiante.setCedula(request.cedula());
        estudiante.setTipoDocumento(request.tipoDocumento());
        estudiante.setNumeroDocumento(request.numeroDocumento());

        service.registrarEstudiante(estudiante);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
