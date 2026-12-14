package ec.edu.ups.gestioneducativa.common.controller;

import ec.edu.ups.gestioneducativa.common.dto.HealthResponse;
import ec.edu.ups.gestioneducativa.common.service.HealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name="Health", description="Technical check of the application and PostgreSQL")
public class HealthController {
    private final HealthService service;
    public HealthController(HealthService service) { this.service = service; }
    @GetMapping @Operation(summary="Comprueba aplicaciÃ³n y conexiÃ³n real con PostgreSQL")
    public ResponseEntity<HealthResponse> health() { return ResponseEntity.ok(service.check()); }
}

