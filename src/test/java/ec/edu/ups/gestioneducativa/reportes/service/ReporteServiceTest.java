package ec.edu.ups.gestioneducativa.reportes.service;
import ec.edu.ups.gestioneducativa.reportes.repository.LibroDiarioRepository;
import ec.edu.ups.gestioneducativa.tesoreria.repository.ComprobanteRepository;
import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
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
}
