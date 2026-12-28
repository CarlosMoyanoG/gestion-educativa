package ec.edu.ups.gestioneducativa.tesoreria.service;

import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.tesoreria.dto.CuentaDto;
import ec.edu.ups.gestioneducativa.tesoreria.model.CuentaContable;
import ec.edu.ups.gestioneducativa.tesoreria.repository.CuentaContableRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class CuentaServiceTest {
    private final CuentaContableRepository cuentas=mock(CuentaContableRepository.class);
    private final AuditoriaTesoreria auditoria=mock(AuditoriaTesoreria.class);
    private final CuentaService servicio=new CuentaService(cuentas,auditoria);

    @Test void crearNormalizaYRegistraLaCuenta() {
        when(cuentas.save(any())).thenAnswer(i->{ CuentaContable c=i.getArgument(0); c.setIdCuenta(4); return c; });
        var resultado=servicio.crear(new CuentaDto.Solicitud(" 1101 "," Caja ",true));
        assertThat(resultado.idCuenta()).isEqualTo(4);
        assertThat(resultado.codigo()).isEqualTo("1101");
        assertThat(resultado.nombre()).isEqualTo("Caja");
        verify(auditoria).registrar("CREAR","cuenta_contable",4);
    }
    @Test void actualizaNombreYEstadoConservandoCodigo() {
        var c=new CuentaContable(); c.setCodigo("1101"); c.setIdCuenta(4);
        when(cuentas.findById(4)).thenReturn(Optional.of(c));
        var resultado=servicio.actualizar(4,new CuentaDto.Solicitud("1101"," Caja central ",false));
        assertThat(resultado.nombre()).isEqualTo("Caja central");
        assertThat(resultado.activa()).isFalse();
        verify(cuentas).save(c);
        verify(auditoria).registrar("ACTUALIZAR","cuenta_contable",4);
    }
    @Test void consultaYListaCuentas() {
        var c=new CuentaContable(); c.setIdCuenta(4); c.setCodigo("1101");
        when(cuentas.findById(4)).thenReturn(Optional.of(c));
        when(cuentas.findAll()).thenReturn(List.of(c));
        when(cuentas.findByCodigoAndActivaTrue("1101")).thenReturn(Optional.of(c));
        assertThat(servicio.obtener(4).codigo()).isEqualTo("1101");
        assertThat(servicio.listar()).extracting(CuentaDto.Respuesta::idCuenta).containsExactly(4);
        assertThat(servicio.buscarCuentaActiva(" 1101 ")).contains(4);
        assertThat(servicio.estaActiva(4)).isTrue();
        assertThatThrownBy(()->servicio.obtener(99)).isInstanceOf(ResourceNotFoundException.class);
    }
}
