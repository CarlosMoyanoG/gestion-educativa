package ec.edu.ups.gestioneducativa.seguridad.controller;

import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.common.contract.UsuarioContexto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación")
public class AutenticacionController {

    private final SeguridadContract seguridadContract;

    public AutenticacionController(SeguridadContract seguridadContract) {
        this.seguridadContract = seguridadContract;
    }

    @GetMapping("/csrf")
    @Operation(summary = "Obtener el token CSRF")
    public Map<String, String> csrf(@io.swagger.v3.oas.annotations.Parameter(hidden = true) CsrfToken token) {

        return Map.of(
                "headerName", token.getHeaderName(),
                "parameterName", token.getParameterName(),
                "token", token.getToken()
        );
    }

    @GetMapping("/me")
    @Operation(summary = "Consultar el usuario autenticado")
    public ResponseEntity<UsuarioContexto> usuarioActual() {

        return seguridadContract.usuarioActual()
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.status(401).build());
    }
}