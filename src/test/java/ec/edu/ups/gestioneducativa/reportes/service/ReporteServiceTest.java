package ec.edu.ups.gestioneducativa.reportes.service;
import ec.edu.ups.gestioneducativa.reportes.repository.LibroDiarioRepository;
import ec.edu.ups.gestioneducativa.tesoreria.repository.ComprobanteRepository;
import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import ec.edu.ups.gestioneducativa.tesoreria.model.Comprobante;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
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
}
