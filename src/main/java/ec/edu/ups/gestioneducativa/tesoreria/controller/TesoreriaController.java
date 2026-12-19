package ec.edu.ups.gestioneducativa.tesoreria.controller;
import ec.edu.ups.gestioneducativa.tesoreria.dto.*;
import ec.edu.ups.gestioneducativa.tesoreria.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1")
@Tag(name="Tesorería")
public class TesoreriaController {
    private final CuentaService cuentas; private final RubroService rubros;
    public TesoreriaController(CuentaService cuentas,RubroService rubros) { this.cuentas=cuentas; this.rubros=rubros; }
    @GetMapping("/cuentas-contables") @Operation(summary="Listar cuentas contables",description="RF-03")
    public List<CuentaDto.Respuesta> cuentas() { return cuentas.listar(); }
    @GetMapping("/cuentas-contables/{id}") @Operation(summary="Consultar una cuenta",description="RF-03")
    public CuentaDto.Respuesta cuenta(@PathVariable @Positive Integer id) { return cuentas.obtener(id); }
    @PostMapping("/cuentas-contables") @Operation(summary="Registrar una cuenta",description="RF-03")
    public ResponseEntity<CuentaDto.Respuesta> crearCuenta(@Valid @RequestBody CuentaDto.Solicitud s) {
        var r=cuentas.crear(s); return ResponseEntity.created(URI.create("/api/v1/cuentas-contables/"+r.idCuenta())).body(r);
    }
    @PutMapping("/cuentas-contables/{id}") @Operation(summary="Actualizar nombre o estado de una cuenta",description="RF-03. El código es inmutable.")
    public CuentaDto.Respuesta actualizarCuenta(@PathVariable @Positive Integer id,@Valid @RequestBody CuentaDto.Solicitud s) { return cuentas.actualizar(id,s); }
    @GetMapping("/rubros") @Operation(summary="Listar rubros por período",description="RF-17")
    public List<RubroDto.Respuesta> rubros(@RequestParam @Positive Integer idPeriodo) { return rubros.listar(idPeriodo); }
    @PostMapping("/rubros") @Operation(summary="Registrar un rubro vigente",description="RF-17")
    public ResponseEntity<RubroDto.Respuesta> crearRubro(@Valid @RequestBody RubroDto.Solicitud s) {
        var r=rubros.crear(s); return ResponseEntity.created(URI.create("/api/v1/rubros/"+r.idRubro())).body(r);
    }
}
