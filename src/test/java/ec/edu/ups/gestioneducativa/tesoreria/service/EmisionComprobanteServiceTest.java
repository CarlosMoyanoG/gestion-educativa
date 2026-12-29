package ec.edu.ups.gestioneducativa.tesoreria.service;

import ec.edu.ups.gestioneducativa.common.contract.ComandoComprobante;
import ec.edu.ups.gestioneducativa.common.exception.*;
import ec.edu.ups.gestioneducativa.contabilidad.model.TransaccionCaja;
import ec.edu.ups.gestioneducativa.tesoreria.repository.*;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmisionComprobanteServiceTest {
    private final ComprobanteRepository comprobantes=mock(ComprobanteRepository.class);
    private final LineaComprobanteRepository lineas=mock(LineaComprobanteRepository.class);
    private final EntityManager em=mock(EntityManager.class);
    private final AuditoriaTesoreria auditoria=mock(AuditoriaTesoreria.class);
    private final EmisionComprobanteService servicio=new EmisionComprobanteService(comprobantes,lineas,em,auditoria);
    private final UUID id=UUID.randomUUID();
    private final BigDecimal total=new BigDecimal("10.00");

    private void ingreso() {
        var caja=new TransaccionCaja(); caja.setTipo("INGRESO"); caja.setImporte(total);
        when(em.find(TransaccionCaja.class,id)).thenReturn(caja);
    }
    private ComandoComprobante comando(BigDecimal valor) {
        return new ComandoComprobante("F-1",null,"Estudiante",
            List.of(new ComandoComprobante.Linea(null,"Servicio",valor)),total);
    }
    @Test void rechazaImporteNegativoSinPersistir() {
        ingreso();
        assertThatThrownBy(()->servicio.emitir(id,comando(new BigDecimal("-10.00"))))
            .isInstanceOf(BusinessRuleException.class).hasMessageContaining("Línea");
        verify(comprobantes,never()).save(any());
        verifyNoInteractions(lineas,auditoria);
    }
    @Test void rechazaNumeroDuplicado() {
        ingreso();
        when(comprobantes.existsByNumero("F-1")).thenReturn(true);
        assertThatThrownBy(()->servicio.emitir(id,comando(total))).isInstanceOf(ConflictException.class);
        verify(comprobantes,never()).save(any());
        verifyNoInteractions(lineas,auditoria);
    }
    @Test void rechazaTotalDistintoDelIngreso() {
        ingreso();
        var solicitud=new ComandoComprobante("F-1",null,"Estudiante",
            List.of(new ComandoComprobante.Linea(null,"Servicio",new BigDecimal("9.00"))),new BigDecimal("9.00"));
        assertThatThrownBy(()->servicio.emitir(id,solicitud))
            .isInstanceOf(BusinessRuleException.class).hasMessageContaining("ingreso");
        verify(comprobantes,never()).save(any());
    }
    @Test void ingresoInexistenteNoEmite() {
        assertThatThrownBy(()->servicio.emitir(id,comando(total))).isInstanceOf(BusinessRuleException.class);
        verify(comprobantes,never()).save(any());
    }
}
