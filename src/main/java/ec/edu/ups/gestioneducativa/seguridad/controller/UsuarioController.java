package ec.edu.ups.gestioneducativa.seguridad.controller;

import ec.edu.ups.gestioneducativa.seguridad.dto.CambiarEstadoUsuarioRequest;
import ec.edu.ups.gestioneducativa.seguridad.dto.CrearUsuarioRequest;
import ec.edu.ups.gestioneducativa.seguridad.dto.UsuarioResponse;
import ec.edu.ups.gestioneducativa.seguridad.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Gestión de usuarios - RF-01")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(UsuarioService.CatalogoNoDisponible.class)
    public org.springframework.http.ProblemDetail catalogo(jakarta.servlet.http.HttpServletRequest request) {
        var error = org.springframework.http.ProblemDetail.forStatusAndDetail(
                org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE, "Catálogo de personas no disponible");
        error.setProperty("path", request.getRequestURI());
        return error;
    }

    @PostMapping
    @Operation(summary = "Crear un usuario")
    public ResponseEntity<UsuarioResponse> crear(
            @Valid @RequestBody CrearUsuarioRequest request) {

        UsuarioResponse usuario = usuarioService.crear(request);

        return ResponseEntity
                .created(URI.create("/api/v1/usuarios/" + usuario.idUsuario()))
                .body(usuario);
    }

    @GetMapping
    @Operation(summary = "Listar usuarios")
    public List<UsuarioResponse> listar() {

        return usuarioService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un usuario por ID")
    public UsuarioResponse obtener(@PathVariable Integer id) {

        return usuarioService.obtenerPorId(id);
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Activar o desactivar un usuario")
    public UsuarioResponse cambiarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody CambiarEstadoUsuarioRequest request) {

        return usuarioService.cambiarEstado(id, request.activo());
    }
}