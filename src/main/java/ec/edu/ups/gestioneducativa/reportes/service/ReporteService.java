package ec.edu.ups.gestioneducativa.reportes.service;
import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.common.exception.*;
import ec.edu.ups.gestioneducativa.tesoreria.service.DependenciaPendienteException;
import ec.edu.ups.gestioneducativa.tesoreria.repository.ComprobanteRepository;
import ec.edu.ups.gestioneducativa.reportes.dto.ReporteDto;
import ec.edu.ups.gestioneducativa.reportes.repository.LibroDiarioRepository;
import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @Transactional(readOnly=true)
public class ReporteService {
    private final LibroDiarioRepository libro; private final ComprobanteRepository comprobantes; private final EntityManager em;
    private final ObjectProvider<NotasPublicadasContract> notas; private final ObjectProvider<MatriculasConfirmadasContract> matriculas;
    public ReporteService(LibroDiarioRepository libro,ComprobanteRepository comprobantes,EntityManager em,
        ObjectProvider<NotasPublicadasContract> notas,ObjectProvider<MatriculasConfirmadasContract> matriculas) {
        this.libro=libro; this.comprobantes=comprobantes; this.em=em; this.notas=notas; this.matriculas=matriculas;
    }
    private void rango(LocalDate inicio,LocalDate fin) {
        if(inicio==null || fin==null || fin.isBefore(inicio) || fin.equals(LocalDate.MAX)) throw new BusinessRuleException("El rango de fechas es inválido");
    }
    private void paginacion(int pagina,int tamano) {
        if(pagina<0 || tamano<1 || tamano>200) throw new BusinessRuleException("La página debe ser no negativa y el tamaño debe estar entre 1 y 200");
    }
    private OffsetDateTime desde(LocalDate d) { return d.atStartOfDay().atOffset(ZoneOffset.UTC); }
    private OffsetDateTime hasta(LocalDate d) { return desde(d.plusDays(1)); }
    public ReporteDto.Pagina<ReporteDto.Asiento> diario(LocalDate inicio,LocalDate fin,int pagina,int tamano) {
        rango(inicio,fin); paginacion(pagina,tamano);
        var a=desde(inicio); var b=hasta(fin);
        return new ReporteDto.Pagina<>(Instant.now(),pagina,tamano,libro.contar(a,b),libro.consultar(a,b,tamano,(long)pagina*tamano));
    }
    public ReporteDto.Pagina<ReporteDto.Academico> academico(String estudiante,List<Integer> periodos,int pagina,int tamano) {
        paginacion(pagina,tamano);
        if(estudiante==null || estudiante.isBlank() || periodos==null || periodos.isEmpty() || periodos.stream().anyMatch(p->p==null || p<=0))
            throw new BusinessRuleException("Estudiante y períodos válidos son obligatorios");
        var n=notas.getIfAvailable(); var m=matriculas.getIfAvailable();
        if(n==null || m==null) throw new DependenciaPendienteException("Los módulos de notas y matrículas deben estar disponibles");
        if(em.find(Estudiante.class,estudiante)==null) throw new ResourceNotFoundException("Estudiante inexistente");
        List<ReporteDto.Academico> filas=new ArrayList<>();
        for(Integer periodo:new LinkedHashSet<>(periodos)) {
            if(em.find(PeriodoLectivo.class,periodo)==null) throw new ResourceNotFoundException("Período inexistente");
            var publicados=n.consultarNotasPublicadas(estudiante,periodo);
            for(var grupo:m.consultarGruposConfirmados(estudiante,periodo)) {
                BigDecimal valor=publicados.stream().filter(x->x.estado()==EstadoNotaConsulta.publicada &&
                    Objects.equals(x.asignaturaCodigo(),grupo.codigoAsignatura()) && Objects.equals(x.grupo(),grupo.codigoGrupo()))
                    .map(NotaPublicadaRef::valor).findFirst().orElse(null);
                filas.add(new ReporteDto.Academico(periodo,grupo.codigoAsignatura(),grupo.asignatura(),grupo.codigoGrupo(),valor));
            }
        }
        return new ReporteDto.Pagina<>(Instant.now(),pagina,tamano,filas.size(),segmento(filas,pagina,tamano));
    }
    public ReporteDto.Resumen comprobantes(LocalDate inicio,LocalDate fin,int pagina,int tamano) {
        rango(inicio,fin); paginacion(pagina,tamano);
        var filas=comprobantes.findByFechaGreaterThanEqualAndFechaLessThanOrderByFechaAscNumeroAsc(desde(inicio),hasta(fin))
            .stream().map(c->new ReporteDto.Comprobante(c.getNumero(),c.getFecha(),c.getEstado(),c.getTotal())).toList();
        Map<String,BigDecimal> totales=new TreeMap<>();
        filas.forEach(c->totales.merge(c.estado(),c.importe(),BigDecimal::add));
        return new ReporteDto.Resumen(Instant.now(),pagina,tamano,filas.size(),segmento(filas,pagina,tamano),totales);
    }
    private <T> List<T> segmento(List<T> datos,int pagina,int tamano) {
        long inicio=(long)pagina*tamano;
        if(inicio>=datos.size()) return List.of();
        return datos.subList((int)inicio,(int)Math.min(inicio+tamano,datos.size()));
    }
}
