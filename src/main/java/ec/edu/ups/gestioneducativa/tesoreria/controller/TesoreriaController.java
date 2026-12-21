package ec.edu.ups.gestioneducativa.tesoreria.controller;
import ec.edu.ups.gestioneducativa.tesoreria.dto.*;
import ec.edu.ups.gestioneducativa.tesoreria.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.*;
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
@ApiResponses({
    @ApiResponse(responseCode="400",description="Campos o parámetros inválidos"),
    @ApiResponse(responseCode="404",description="Cuenta, rubro o período inexistente"),
    @ApiResponse(responseCode="409",description="Código duplicado o conflicto de datos"),
    @ApiResponse(responseCode="422",description="Regla de negocio incumplida"),
    @ApiResponse(responseCode="503",description="Auditoría o base de datos no disponible")
})
public class TesoreriaController {
    private final CuentaService cuentas; private final RubroService rubros;
    public TesoreriaController(CuentaService cuentas,RubroService rubros) { this.cuentas=cuentas; this.rubros=rubros; }
    @GetMapping("/cuentas-contables") @ApiResponse(responseCode="200",description="Cuentas consultadas") @Operation(summary="Listar cuentas contables",description="RF-03")
    public List<CuentaDto.Respuesta> cuentas() { return cuentas.listar(); }
    @GetMapping("/cuentas-contables/{id}") @ApiResponse(responseCode="200",description="Cuenta consultada") @Operation(summary="Consultar una cuenta",description="RF-03")
    public CuentaDto.Respuesta cuenta(@PathVariable @Positive Integer id) { return cuentas.obtener(id); }
    @PostMapping("/cuentas-contables") @Operation(summary="Registrar una cuenta",description="RF-03")
    @ApiResponse(responseCode="201",description="Cuenta creada")
    public ResponseEntity<CuentaDto.Respuesta> crearCuenta(@Valid @RequestBody CuentaDto.Solicitud s) {
        var r=cuentas.crear(s); return ResponseEntity.created(URI.create("/api/v1/cuentas-contables/"+r.idCuenta())).body(r);
    }
    @PutMapping("/cuentas-contables/{id}") @ApiResponse(responseCode="200",description="Cuenta actualizada") @Operation(summary="Actualizar nombre o estado de una cuenta",description="RF-03. El código es inmutable.")
    public CuentaDto.Respuesta actualizarCuenta(@PathVariable @Positive Integer id,@Valid @RequestBody CuentaDto.Solicitud s) { return cuentas.actualizar(id,s); }
    @GetMapping("/rubros") @ApiResponse(responseCode="200",description="Rubros consultados") @Operation(summary="Listar rubros por período",description="RF-17")
    public List<RubroDto.Respuesta> rubros(@RequestParam @Positive Integer idPeriodo) { return rubros.listar(idPeriodo); }
    @GetMapping("/rubros/{id}") @ApiResponse(responseCode="200",description="Rubro consultado") @Operation(summary="Consultar un rubro",description="RF-17")
    public RubroDto.Respuesta rubro(@PathVariable @Positive Integer id) { return rubros.obtener(id); }
    @PostMapping("/rubros") @Operation(summary="Registrar un rubro vigente",description="RF-17")
    @ApiResponse(responseCode="201",description="Rubro creado")
    public ResponseEntity<RubroDto.Respuesta> crearRubro(@Valid @RequestBody RubroDto.Solicitud s) {
        var r=rubros.crear(s); return ResponseEntity.created(URI.create("/api/v1/rubros/"+r.idRubro())).body(r);
    }
}
