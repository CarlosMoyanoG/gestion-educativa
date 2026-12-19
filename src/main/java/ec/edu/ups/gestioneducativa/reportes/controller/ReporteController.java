package ec.edu.ups.gestioneducativa.reportes.controller;
import ec.edu.ups.gestioneducativa.reportes.dto.ReporteDto;
import ec.edu.ups.gestioneducativa.reportes.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.*;
import java.util.function.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import static org.springframework.format.annotation.DateTimeFormat.ISO.DATE;
@RestController @RequestMapping("/api/v1/reportes") @Tag(name="Reportes")
@ApiResponses({
    @ApiResponse(responseCode="400",description="Parámetros inválidos"),
    @ApiResponse(responseCode="404",description="Estudiante o período inexistente"),
    @ApiResponse(responseCode="422",description="Rango o paginación inválidos"),
    @ApiResponse(responseCode="503",description="Dependencia de datos no disponible")
})
public class ReporteController {
    private final ReporteService servicio; private final DocumentoPdf pdf;
    public ReporteController(ReporteService servicio,DocumentoPdf pdf) { this.servicio=servicio; this.pdf=pdf; }
    @GetMapping("/libro-diario") @ApiResponse(responseCode="200",description="Libro Diario consultado") @Operation(summary="Consultar Libro Diario",description="RF-31. Fechas inclusivas en UTC; una fila por línea de asiento.")
    public ReporteDto.Pagina<ReporteDto.Asiento> diario(@RequestParam @DateTimeFormat(iso=DATE) LocalDate inicio,
        @RequestParam @DateTimeFormat(iso=DATE) LocalDate fin,@RequestParam(defaultValue="0") @Min(0) int pagina,
        @RequestParam(defaultValue="50") @Min(1) @Max(200) int tamano) { return servicio.diario(inicio,fin,pagina,tamano); }
    @GetMapping(value="/libro-diario/pdf",produces=MediaType.APPLICATION_PDF_VALUE) @ApiResponse(responseCode="200",description="PDF generado")
    @Operation(summary="Exportar Libro Diario en PDF",description="RF-31, RNF-08. Incluye todas las páginas del filtro.")
    public ResponseEntity<byte[]> diarioPdf(@RequestParam @DateTimeFormat(iso=DATE) LocalDate inicio,
        @RequestParam @DateTimeFormat(iso=DATE) LocalDate fin) {
        var filas=recoger(p->servicio.diario(inicio,fin,p,200));
        return archivo("libro-diario",pdf.generar("Libro Diario","Desde "+inicio+" hasta "+fin,
            filas.stream().map(x->x.numero()+" | "+x.fecha()+" | "+x.referencia()+" | "+x.cuenta()+" "+x.nombreCuenta()+" | Debito "+x.debito()+" | Credito "+x.credito()).toList()));
    }
    @GetMapping("/record-academico") @ApiResponse(responseCode="200",description="Récord académico consultado") @Operation(summary="Consultar récord académico",description="RF-32. Las notas sin publicar se muestran como null.")
    public ReporteDto.Pagina<ReporteDto.Academico> academico(@RequestParam String idEstudiante,
        @RequestParam List<Integer> idPeriodos,@RequestParam(defaultValue="0") @Min(0) int pagina,
        @RequestParam(defaultValue="50") @Min(1) @Max(200) int tamano) { return servicio.academico(idEstudiante,idPeriodos,pagina,tamano); }
    @GetMapping(value="/record-academico/pdf",produces=MediaType.APPLICATION_PDF_VALUE) @ApiResponse(responseCode="200",description="PDF generado")
    @Operation(summary="Exportar récord académico en PDF",description="RF-32, RNF-08. Incluye todos los períodos solicitados.")
    public ResponseEntity<byte[]> academicoPdf(@RequestParam String idEstudiante,@RequestParam List<Integer> idPeriodos) {
        var filas=recoger(p->servicio.academico(idEstudiante,idPeriodos,p,200));
        return archivo("record-academico",pdf.generar("Record academico","Estudiante "+idEstudiante+" | Periodos "+idPeriodos,
            filas.stream().map(x->x.idPeriodo()+" | "+x.codigoAsignatura()+" "+x.asignatura()+" | Grupo "+x.grupo()+" | Nota "+(x.notaPublicada()==null?"Sin publicar":x.notaPublicada())).toList()));
    }
    @GetMapping("/comprobantes") @ApiResponse(responseCode="200",description="Resumen consultado") @Operation(summary="Resumir comprobantes",description="RF-34. Totales por estado para todo el rango, con fechas inclusivas UTC.")
    public ReporteDto.Resumen comprobantes(@RequestParam @DateTimeFormat(iso=DATE) LocalDate inicio,
        @RequestParam @DateTimeFormat(iso=DATE) LocalDate fin,@RequestParam(defaultValue="0") @Min(0) int pagina,
        @RequestParam(defaultValue="50") @Min(1) @Max(200) int tamano) { return servicio.comprobantes(inicio,fin,pagina,tamano); }
    @GetMapping(value="/comprobantes/pdf",produces=MediaType.APPLICATION_PDF_VALUE) @ApiResponse(responseCode="200",description="PDF generado")
    @Operation(summary="Exportar resumen de comprobantes en PDF",description="RF-34, RNF-08. Incluye totales del rango completo.")
    public ResponseEntity<byte[]> comprobantesPdf(@RequestParam @DateTimeFormat(iso=DATE) LocalDate inicio,
        @RequestParam @DateTimeFormat(iso=DATE) LocalDate fin) {
        var primera=servicio.comprobantes(inicio,fin,0,200);
        List<String> filas=new ArrayList<>();
        for(int p=0;(long)p*200<primera.total();p++) {
            var pagina=p==0?primera:servicio.comprobantes(inicio,fin,p,200);
            pagina.datos().forEach(x->filas.add(x.numero()+" | "+x.fecha()+" | "+x.estado()+" | "+x.importe()));
        }
        filas.add("Totales por estado"); primera.totalesPorEstado().forEach((estado,total)->filas.add(estado+" | "+total));
        return archivo("comprobantes",pdf.generar("Resumen de comprobantes","Desde "+inicio+" hasta "+fin,filas));
    }
    private <T> List<T> recoger(IntFunction<ReporteDto.Pagina<T>> consulta) {
        List<T> datos=new ArrayList<>(); int p=0;
        ReporteDto.Pagina<T> pagina;
        do { pagina=consulta.apply(p++); datos.addAll(pagina.datos()); }
        while(!pagina.datos().isEmpty() && (long)(p-1)*pagina.tamano()+pagina.datos().size()<pagina.total());
        return datos;
    }
    private ResponseEntity<byte[]> archivo(String nombre,byte[] contenido) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(nombre+".pdf").build().toString()).body(contenido);
    }
}
