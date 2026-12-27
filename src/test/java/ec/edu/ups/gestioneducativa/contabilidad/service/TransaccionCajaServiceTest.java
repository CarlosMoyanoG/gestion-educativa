package ec.edu.ups.gestioneducativa.contabilidad.service;

import ec.edu.ups.gestioneducativa.common.contract.ComandoCaja;
import ec.edu.ups.gestioneducativa.common.contract.CuentasActivasContract;
import ec.edu.ups.gestioneducativa.common.contract.EmisionComprobanteContract;
import ec.edu.ups.gestioneducativa.common.contract.UsuarioContexto;
import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.service.AccesoModuloService;
import ec.edu.ups.gestioneducativa.contabilidad.repository.AsientoRepository;
import ec.edu.ups.gestioneducativa.contabilidad.repository.LineaAsientoRepository;
import ec.edu.ups.gestioneducativa.contabilidad.repository.MapeoContableRepository;
import ec.edu.ups.gestioneducativa.contabilidad.repository.TransaccionCajaRepository;
import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TransaccionCajaServiceTest {
    private TransaccionCajaRepository transacciones;
    private MapeoContableRepository mapeos;
    private AsientoRepository asientos;
    private LineaAsientoRepository lineas;
    private AccesoModuloService acceso;
    private ObjectProvider<CuentasActivasContract> cuentas;
    private ObjectProvider<EmisionComprobanteContract> comprobantes;
    private JdbcTemplate jdbc;
    private TransaccionCajaService servicio;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        transacciones = mock(TransaccionCajaRepository.class);
        mapeos = mock(MapeoContableRepository.class);
        asientos = mock(AsientoRepository.class);
        lineas = mock(LineaAsientoRepository.class);
        acceso = mock(AccesoModuloService.class);
        cuentas = mock(ObjectProvider.class);
        comprobantes = mock(ObjectProvider.class);
        jdbc = mock(JdbcTemplate.class);
        servicio = new TransaccionCajaService(transacciones, mapeos, asientos, lineas, acceso, cuentas, comprobantes, jdbc);
        when(acceso.exigir("contabilidad", "registrar"))
                .thenReturn(new UsuarioContexto(7, "cajero", null, null, "ADMIN", Set.of()));
    }

    @Test
    void rechazaImporteNegativoAntesDeAccederAPersistencia() {
        ComandoCaja movimiento = movimiento(new BigDecimal("-1.00"), "INGRESO", "Matricula");

        assertThatThrownBy(() -> servicio.confirmar(movimiento, null, false))
                .isInstanceOf(BusinessRuleException.class);

        verify(transacciones, never()).findById(movimiento.idTransaccion());
        verifyNoInteractions(jdbc);
    }

    @Test
    void rechazaImporteQueRequeririaRedondeo() {
        ComandoCaja movimiento = movimiento(new BigDecimal("1.001"), "INGRESO", "Matricula");

        assertThatThrownBy(() -> servicio.confirmar(movimiento, null, false))
                .isInstanceOf(BusinessRuleException.class);

        verify(transacciones, never()).saveAndFlush(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void rechazaConceptoVacioAntesDeBuscarMapeo() {
        ComandoCaja movimiento = movimiento(new BigDecimal("25.00"), "INGRESO", " ");

        assertThatThrownBy(() -> servicio.confirmar(movimiento, null, false))
                .isInstanceOf(BusinessRuleException.class);

        verify(mapeos, never()).findByTipoAndConcepto(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    private ComandoCaja movimiento(BigDecimal importe, String tipo, String concepto) {
        return new ComandoCaja(UUID.randomUUID(), null, tipo, importe, concepto, "recibo interno");
    }
}
