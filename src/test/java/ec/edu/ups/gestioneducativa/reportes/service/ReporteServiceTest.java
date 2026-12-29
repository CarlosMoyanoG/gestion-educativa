package ec.edu.ups.gestioneducativa.reportes.service;
import ec.edu.ups.gestioneducativa.reportes.repository.LibroDiarioRepository;
import ec.edu.ups.gestioneducativa.tesoreria.repository.ComprobanteRepository;
import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.tesoreria.service.DependenciaPendienteException;
import ec.edu.ups.gestioneducativa.reportes.dto.ReporteDto;
import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import ec.edu.ups.gestioneducativa.tesoreria.model.Comprobante;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
class ReporteServiceTest {
    @Test void rechazaRangoInvertidoYPaginaInvalida() {
        var servicio=new ReporteService(mock(LibroDiarioRepository.class),mock(ComprobanteRepository.class),
            mock(EntityManager.class),null,null);
        assertThatThrownBy(()->servicio.diario(LocalDate.of(2026,2,1),LocalDate.of(2026,1,1),0,50))
            .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(()->servicio.comprobantes(LocalDate.now(),LocalDate.now(),-1,50))
            .isInstanceOf(BusinessRuleException.class);
    }
    @Test void resumenVacioConservaPaginacion() {
        var repo=mock(ComprobanteRepository.class);
        when(repo.findByFechaGreaterThanEqualAndFechaLessThanOrderByFechaAscNumeroAsc(any(),any())).thenReturn(List.of());
        var servicio=new ReporteService(mock(LibroDiarioRepository.class),repo,mock(EntityManager.class),null,null);
        var resumen=servicio.comprobantes(LocalDate.of(2026,1,1),LocalDate.of(2026,1,2),0,50);
        assertThat(resumen.total()).isZero();
        assertThat(resumen.totalesPorEstado()).isEmpty();
    }
    @Test void resumenSumaTodoElRangoAunqueSoloDevuelvaUnaPagina() {
        var repo=mock(ComprobanteRepository.class);
        var emitido=new Comprobante(); emitido.setNumero("F1"); emitido.setEstado("EMITIDO"); emitido.setTotal(new BigDecimal("12.50"));
        var otro=new Comprobante(); otro.setNumero("F2"); otro.setEstado("EMITIDO"); otro.setTotal(new BigDecimal("7.50"));
        var anulado=new Comprobante(); anulado.setNumero("F3"); anulado.setEstado("ANULADO"); anulado.setTotal(new BigDecimal("3.00"));
        when(repo.findByFechaGreaterThanEqualAndFechaLessThanOrderByFechaAscNumeroAsc(any(),any())).thenReturn(List.of(emitido,otro,anulado));
        var servicio=new ReporteService(mock(LibroDiarioRepository.class),repo,mock(EntityManager.class),null,null);
        var resultado=servicio.comprobantes(LocalDate.of(2026,1,1),LocalDate.of(2026,1,31),0,1);
        assertThat(resultado.datos()).hasSize(1);
        assertThat(resultado.total()).isEqualTo(3);
        assertThat(resultado.totalesPorEstado()).containsEntry("EMITIDO",new BigDecimal("20.00")).containsEntry("ANULADO",new BigDecimal("3.00"));
    }
    @Test @SuppressWarnings("unchecked") void recordConservaCeroPublicadoYAusencia() {
        ObjectProvider<NotasPublicadasContract> notas=mock(ObjectProvider.class);
        ObjectProvider<MatriculasConfirmadasContract> matriculas=mock(ObjectProvider.class);
        var n=mock(NotasPublicadasContract.class); var m=mock(MatriculasConfirmadasContract.class);
        var em=mock(EntityManager.class);
        when(notas.getIfAvailable()).thenReturn(n); when(matriculas.getIfAvailable()).thenReturn(m);
        when(em.find(Estudiante.class,"E1")).thenReturn(new Estudiante());
        when(em.find(PeriodoLectivo.class,1)).thenReturn(new PeriodoLectivo());
        when(m.consultarGruposConfirmados("E1",1)).thenReturn(List.of(
            new GrupoRef(1,"MAT","Matemática",1,"A",1,"P",10,List.of()),
            new GrupoRef(2,"FIS","Física",2,"B",1,"P",10,List.of())));
        when(n.consultarNotasPublicadas("E1",1)).thenReturn(List.of(new NotaPublicadaRef("MAT","Matemática","A",EstadoNotaConsulta.publicada,BigDecimal.ZERO)));
        var servicio=new ReporteService(mock(LibroDiarioRepository.class),mock(ComprobanteRepository.class),em,notas,matriculas);
        var resultado=servicio.academico("E1",List.of(1,1),0,1);
        assertThat(resultado.total()).isEqualTo(2);
        assertThat(resultado.datos().get(0).notaPublicada()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(servicio.academico("E1",List.of(1),1,1).datos().get(0).notaPublicada()).isNull();
    }
    @Test void diarioUsaFinInclusivoUtcYDesplazamientoDePagina() {
        var libro=mock(LibroDiarioRepository.class);
        var inicio=LocalDate.of(2026,2,1); var fin=LocalDate.of(2026,2,28);
        var desde=inicio.atStartOfDay().atOffset(ZoneOffset.UTC);
        var hasta=fin.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC);
        var linea=new ReporteDto.Asiento("A1",desde,"Ingreso","1101","Caja",new BigDecimal("10"),BigDecimal.ZERO);
        when(libro.contar(desde,hasta)).thenReturn(3L);
        when(libro.consultar(desde,hasta,2,2L)).thenReturn(List.of(linea));
        var servicio=new ReporteService(libro,mock(ComprobanteRepository.class),mock(EntityManager.class),null,null);
        var pagina=servicio.diario(inicio,fin,1,2);
        assertThat(pagina.total()).isEqualTo(3);
        assertThat(pagina.datos()).containsExactly(linea);
        verify(libro).consultar(desde,hasta,2,2L);
    }
    @Test @SuppressWarnings("unchecked") void recordValidaEntradasYDependencias() {
        ObjectProvider<NotasPublicadasContract> notas=mock(ObjectProvider.class);
        ObjectProvider<MatriculasConfirmadasContract> matriculas=mock(ObjectProvider.class);
        var em=mock(EntityManager.class);
        var servicio=new ReporteService(mock(LibroDiarioRepository.class),mock(ComprobanteRepository.class),em,notas,matriculas);
        assertThatThrownBy(()->servicio.academico(" ",List.of(1),0,50)).isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(()->servicio.academico("E1",List.of(0),0,50)).isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(()->servicio.academico("E1",List.of(1),0,50)).isInstanceOf(DependenciaPendienteException.class);
        when(notas.getIfAvailable()).thenReturn(mock(NotasPublicadasContract.class));
        when(matriculas.getIfAvailable()).thenReturn(mock(MatriculasConfirmadasContract.class));
        assertThatThrownBy(()->servicio.academico("E1",List.of(1),0,50)).isInstanceOf(ResourceNotFoundException.class);
        when(em.find(Estudiante.class,"E1")).thenReturn(new Estudiante());
        assertThatThrownBy(()->servicio.academico("E1",List.of(1),0,50)).isInstanceOf(ResourceNotFoundException.class);
    }
    @Test void resumenFueraDePaginaConservaTotales() {
        var repo=mock(ComprobanteRepository.class);
        var c=new Comprobante(); c.setNumero("F1"); c.setEstado("EMITIDO"); c.setTotal(new BigDecimal("12.50"));
        when(repo.findByFechaGreaterThanEqualAndFechaLessThanOrderByFechaAscNumeroAsc(any(),any())).thenReturn(List.of(c));
        var servicio=new ReporteService(mock(LibroDiarioRepository.class),repo,mock(EntityManager.class),null,null);
        var resultado=servicio.comprobantes(LocalDate.of(2026,1,1),LocalDate.of(2026,1,31),10,50);
        assertThat(resultado.datos()).isEmpty();
        assertThat(resultado.total()).isEqualTo(1);
        assertThat(resultado.totalesPorEstado()).containsEntry("EMITIDO",new BigDecimal("12.50"));
    }
}
