package ec.edu.ups.gestioneducativa.tesoreria.service;

import ec.edu.ups.gestioneducativa.common.contract.ComandoComprobante;
import ec.edu.ups.gestioneducativa.common.exception.*;
import ec.edu.ups.gestioneducativa.contabilidad.model.TransaccionCaja;
import ec.edu.ups.gestioneducativa.tesoreria.dto.CuentaDto;
import ec.edu.ups.gestioneducativa.tesoreria.model.*;
import ec.edu.ups.gestioneducativa.tesoreria.repository.*;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class TesoreriaServiceTest {
    private final CuentaContableRepository cuentas=mock(CuentaContableRepository.class);
    private final AuditoriaTesoreria auditoria=mock(AuditoriaTesoreria.class);
    private final CuentaService servicio=new CuentaService(cuentas,auditoria);

    @Test void rechazaCodigoDuplicado() {
        when(cuentas.findByCodigo("1101")).thenReturn(Optional.of(new CuentaContable()));
        assertThatThrownBy(()->servicio.crear(new CuentaDto.Solicitud(" 1101 ","Caja",true)))
            .isInstanceOf(ConflictException.class);
        verify(cuentas,never()).save(any());
    }
    @Test void cuentaInactivaNoSeOfreceComoActiva() {
        CuentaContable c=new CuentaContable(); c.setActiva(false);
        when(cuentas.findById(5)).thenReturn(Optional.of(c));
        assertThat(servicio.estaActiva(5)).isFalse();
        assertThat(servicio.buscarCuentaActiva(null)).isEmpty();
    }
    @Test void noPermiteCambiarCodigoHistorico() {
        CuentaContable c=new CuentaContable(); c.setCodigo("1101");
        when(cuentas.findById(1)).thenReturn(Optional.of(c));
        assertThatThrownBy(()->servicio.actualizar(1,new CuentaDto.Solicitud("1102","Caja",true)))
            .isInstanceOf(BusinessRuleException.class);
    }
    @Test void comprobanteRechazaEgresoYTotalIncorrecto() {
        var comprobantes=mock(ComprobanteRepository.class);
        var lineas=mock(LineaComprobanteRepository.class);
        var em=mock(EntityManager.class);
        var emision=new EmisionComprobanteService(comprobantes,lineas,em,auditoria);
        UUID id=UUID.randomUUID(); var caja=new TransaccionCaja(); caja.setTipo("EGRESO"); caja.setImporte(new BigDecimal("10.00"));
        when(em.find(TransaccionCaja.class,id)).thenReturn(caja);
        var comando=new ComandoComprobante("F-1",null,"Estudiante",List.of(
            new ComandoComprobante.Linea(null,"Servicio",new BigDecimal("9.00"))),new BigDecimal("10.00"));
        assertThatThrownBy(()->emision.emitir(id,comando)).isInstanceOf(BusinessRuleException.class);
        caja.setTipo("INGRESO");
        assertThatThrownBy(()->emision.emitir(id,comando)).isInstanceOf(BusinessRuleException.class);
        verify(comprobantes,never()).save(any());
    }
    @Test void comprobanteGuardaLineasConElMismoTotal() {
        var comprobantes=mock(ComprobanteRepository.class);
        var lineas=mock(LineaComprobanteRepository.class);
        var em=mock(EntityManager.class);
        var emision=new EmisionComprobanteService(comprobantes,lineas,em,auditoria);
        UUID id=UUID.randomUUID(); var caja=new TransaccionCaja(); caja.setTipo("INGRESO"); caja.setImporte(new BigDecimal("10.00"));
        when(em.find(TransaccionCaja.class,id)).thenReturn(caja);
        when(comprobantes.save(any())).thenAnswer(i->{ Comprobante c=i.getArgument(0); c.setIdComprobante(7); return c; });
        var comando=new ComandoComprobante("F-1",null,"Estudiante",List.of(
            new ComandoComprobante.Linea(null,"Servicio",new BigDecimal("10.00"))),new BigDecimal("10.00"));
        assertThat(emision.emitir(id,comando)).isEqualTo("F-1");
        verify(lineas).save(argThat(l->l.getIdComprobante().equals(7) && l.getValor().compareTo(caja.getImporte())==0));
        verify(auditoria).registrar("EMITIR","comprobante",7);
    }
}
