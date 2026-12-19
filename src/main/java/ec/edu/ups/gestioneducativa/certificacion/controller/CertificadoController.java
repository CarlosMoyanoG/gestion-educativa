package ec.edu.ups.gestioneducativa.certificacion.controller;
import ec.edu.ups.gestioneducativa.certificacion.dto.CertificadoDto;
import ec.edu.ups.gestioneducativa.certificacion.service.CertificadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/certificados") @Tag(name="Certificación")
public class CertificadoController {
    private final CertificadoService servicio;
    public CertificadoController(CertificadoService servicio) { this.servicio=servicio; }
    @PostMapping @Operation(summary="Emitir certificado con notas publicadas",description="RF-25. Conserva una copia de las notas al emitir.")
    public ResponseEntity<CertificadoDto.Respuesta> emitir(@Valid @RequestBody CertificadoDto.Solicitud s) {
        var r=servicio.emitir(s); return ResponseEntity.created(URI.create("/api/v1/certificados/"+r.idCertificado())).body(r);
    }
    @GetMapping("/{id}") @Operation(summary="Consultar certificado emitido",description="RF-25")
    public CertificadoDto.Respuesta obtener(@PathVariable @Positive Integer id) { return servicio.obtener(id); }
    @GetMapping("/verificacion/{codigo}") @Operation(summary="Consultar certificado por código",description="RF-25")
    public CertificadoDto.Respuesta verificar(@PathVariable @Size(max=40) String codigo) { return servicio.verificar(codigo); }
}
