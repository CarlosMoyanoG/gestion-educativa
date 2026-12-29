package ec.edu.ups.gestioneducativa.tesoreria.service;

import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import ec.edu.ups.gestioneducativa.tesoreria.dto.RubroDto;
import ec.edu.ups.gestioneducativa.tesoreria.model.CuentaContable;
import ec.edu.ups.gestioneducativa.tesoreria.model.Rubro;
import ec.edu.ups.gestioneducativa.tesoreria.repository.CuentaContableRepository;
import ec.edu.ups.gestioneducativa.tesoreria.repository.RubroRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class RubroServiceTest {
    private final RubroRepository rubros=mock(RubroRepository.class);
    private final CuentaContableRepository cuentas=mock(CuentaContableRepository.class);
    private final AuditoriaTesoreria auditoria=mock(AuditoriaTesoreria.class);
    private final EntityManager em=mock(EntityManager.class);
    private final RubroService servicio=new RubroService(rubros,cuentas,auditoria,em);

    @Test void rechazaVigenciaFueraDelPeriodo() {
        var periodo=new PeriodoLectivo();
        periodo.setFechaInicio(LocalDate.of(2026,1,1));
        periodo.setFechaFin(LocalDate.of(2026,6,30));
        when(em.find(PeriodoLectivo.class,1)).thenReturn(periodo);
        var solicitud=new RubroDto.Solicitud(1,2,"MAT","Matrícula",new BigDecimal("25.00"),
            LocalDate.of(2026,6,1),LocalDate.of(2026,7,1));

        assertThatThrownBy(()->servicio.crear(solicitud))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessage("La vigencia debe estar dentro del período");
        verify(rubros,never()).save(any());
        verifyNoInteractions(auditoria);
    }

    private PeriodoLectivo periodo() {
        var p=new PeriodoLectivo();
        p.setFechaInicio(LocalDate.of(2026,1,1));
        p.setFechaFin(LocalDate.of(2026,6,30));
        when(em.find(PeriodoLectivo.class,1)).thenReturn(p);
        return p;
    }
    private RubroDto.Solicitud solicitud(LocalDate inicio,LocalDate fin) {
        return new RubroDto.Solicitud(1,2," MAT "," Matrícula ",new BigDecimal("25.00"),inicio,fin);
    }
    @Test void rechazaFechasInvertidasAntesDeConsultar() {
        assertThatThrownBy(()->servicio.crear(solicitud(LocalDate.of(2026,3,2),LocalDate.of(2026,3,1))))
            .isInstanceOf(BusinessRuleException.class).hasMessageContaining("precede");
        verifyNoInteractions(em,rubros,cuentas,auditoria);
    }
    @Test void periodoInexistenteNoSeLista() {
        assertThatThrownBy(()->servicio.listar(99)).isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(rubros);
    }
    @Test void rubroInexistenteProduceError() {
        assertThatThrownBy(()->servicio.obtener(99)).isInstanceOf(ResourceNotFoundException.class);
    }
    @Test void cuentaInactivaImpideCrear() {
        periodo();
        var cuenta=new CuentaContable(); cuenta.setActiva(false);
        when(cuentas.findById(2)).thenReturn(Optional.of(cuenta));
        assertThatThrownBy(()->servicio.crear(solicitud(LocalDate.of(2026,1,1),LocalDate.of(2026,6,30))))
            .isInstanceOf(BusinessRuleException.class).hasMessageContaining("activa");
        verify(rubros,never()).save(any());
        verifyNoInteractions(auditoria);
    }
    @Test void codigoDuplicadoNoSeGuarda() {
        periodo();
        when(cuentas.findById(2)).thenReturn(Optional.of(new CuentaContable()));
        when(rubros.existsByIdPeriodoAndCodigo(1,"MAT")).thenReturn(true);
        assertThatThrownBy(()->servicio.crear(solicitud(LocalDate.of(2026,1,1),LocalDate.of(2026,6,30))))
            .isInstanceOf(ConflictException.class);
        verify(rubros,never()).save(any());
    }
    @Test void creaEnLosLimitesDelPeriodoYRegistraAuditoria() {
        periodo();
        when(cuentas.findById(2)).thenReturn(Optional.of(new CuentaContable()));
        when(rubros.save(any())).thenAnswer(i->{ Rubro r=i.getArgument(0); r.setIdRubro(8); return r; });
        var resultado=servicio.crear(solicitud(LocalDate.of(2026,1,1),LocalDate.of(2026,6,30)));
        assertThat(resultado.idRubro()).isEqualTo(8);
        assertThat(resultado.codigo()).isEqualTo("MAT");
        assertThat(resultado.concepto()).isEqualTo("Matrícula");
        assertThat(resultado.importe()).isEqualByComparingTo("25.00");
        verify(auditoria).registrar("CREAR","rubro",8);
    }
    @Test void listaYConsultaLosRubrosDelPeriodo() {
        periodo();
        var rubro=new Rubro(); rubro.setIdRubro(8); rubro.setIdPeriodo(1); rubro.setCodigo("MAT");
        when(rubros.findByIdPeriodoOrderByCodigo(1)).thenReturn(List.of(rubro));
        when(rubros.findById(8)).thenReturn(Optional.of(rubro));
        assertThat(servicio.listar(1)).extracting(RubroDto.Respuesta::idRubro).containsExactly(8);
        assertThat(servicio.obtener(8).codigo()).isEqualTo("MAT");
        assertThat(servicio.buscarRubrosAplicables(1,LocalDate.of(2026,2,1))).isEmpty();
        assertThatThrownBy(()->servicio.buscarRubrosAplicables(null,LocalDate.of(2026,2,1)))
            .isInstanceOf(BusinessRuleException.class);
    }
}
