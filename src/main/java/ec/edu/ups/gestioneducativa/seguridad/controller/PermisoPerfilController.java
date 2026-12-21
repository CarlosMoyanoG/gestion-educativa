package ec.edu.ups.gestioneducativa.seguridad.controller;

import ec.edu.ups.gestioneducativa.seguridad.dto.ActualizarPermisoRequest;
import ec.edu.ups.gestioneducativa.seguridad.dto.PermisoPerfilResponse;
import ec.edu.ups.gestioneducativa.seguridad.service.PermisoPerfilService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/permisos")
@Tag(name = "Permisos", description = "Permisos por perfil y módulo - RF-02")
public class PermisoPerfilController {

    private final PermisoPerfilService permisoService;

    public PermisoPerfilController(PermisoPerfilService permisoService) {
        this.permisoService = permisoService;
    }

    @GetMapping("/{idPerfil}")
    @Operation(summary = "Consultar los permisos de un perfil")
    public List<PermisoPerfilResponse> listar(
            @PathVariable Integer idPerfil) {

        return permisoService.listar(idPerfil);
    }

    @PutMapping("/{idPerfil}/{modulo}")
    @Operation(summary = "Configurar los permisos de un perfil y módulo")
    public PermisoPerfilResponse actualizar(
            @PathVariable Integer idPerfil,
            @PathVariable String modulo,
            @Valid @RequestBody ActualizarPermisoRequest request) {

        return permisoService.actualizar(idPerfil, modulo, request);
    }
}