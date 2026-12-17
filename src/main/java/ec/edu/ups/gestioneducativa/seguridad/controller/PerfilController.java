package ec.edu.ups.gestioneducativa.seguridad.controller;

import ec.edu.ups.gestioneducativa.seguridad.dto.PerfilResponse;
import ec.edu.ups.gestioneducativa.seguridad.service.PerfilService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/perfiles")
@Tag(name = "Perfiles", description = "Consulta de perfiles de usuarios")
public class PerfilController {

    private final PerfilService perfilService;

    public PerfilController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping
    @Operation(summary = "Listar los perfiles disponibles")
    public List<PerfilResponse> listar() {

        return perfilService.listar();
    }
}