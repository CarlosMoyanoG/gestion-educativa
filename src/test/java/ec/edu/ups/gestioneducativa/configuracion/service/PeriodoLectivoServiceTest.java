
package ec.edu.ups.gestioneducativa.configuracion.service;

import ec.edu.ups.gestioneducativa.common.contract.PeriodoRef;
import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import ec.edu.ups.gestioneducativa.configuracion.repository.PeriodoLectivoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PeriodoLectivoServiceTest {

    private PeriodoLectivoRepository repository;
    private PeriodoLectivoService service;

    @BeforeEach
    void setUp() {
        repository = mock(PeriodoLectivoRepository.class);
        service = new PeriodoLectivoService(repository);
    }

    @Test
    void registraPeriodoCorrectamente() {
        LocalDate inicio = LocalDate.of(2026, 1, 1);
        LocalDate fin = LocalDate.of(2026, 6, 30);

        PeriodoLectivo guardado = new PeriodoLectivo();
        guardado.setIdPeriodo(1);
        guardado.setCodigo("2026-1");
        guardado.setFechaInicio(inicio);
        guardado.setFechaFin(fin);
        guardado.setEstado("ACTIVO");

        when(repository.existsByCodigo("2026-1")).thenReturn(false);
        when(repository.save(org.mockito.ArgumentMatchers.any(PeriodoLectivo.class)))
                .thenReturn(guardado);

        PeriodoRef resultado = service.registrarPeriodo(
                "2026-1", inicio, fin, "ACTIVO");

        assertThat(resultado.idPeriodo()).isEqualTo(1);
        assertThat(resultado.codigo()).isEqualTo("2026-1");
        assertThat(resultado.activo()).isTrue();
    }

    @Test
    void rechazaFechasInvertidas() {
        assertThatThrownBy(() -> service.registrarPeriodo(
                "2026-1",
                LocalDate.of(2026, 6, 30),
                LocalDate.of(2026, 1, 1),
                "ACTIVO"))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaCodigoVacio() {
        assertThatThrownBy(() -> service.registrarPeriodo(
                " ",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                "ACTIVO"))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaCodigoDuplicado() {
        when(repository.existsByCodigo("2026-1")).thenReturn(true);

        assertThatThrownBy(() -> service.registrarPeriodo(
                "2026-1",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                "ACTIVO"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void consultaPeriodosActivos() {
        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setIdPeriodo(1);
        periodo.setCodigo("2026-1");
        periodo.setFechaInicio(LocalDate.of(2026, 1, 1));
        periodo.setFechaFin(LocalDate.of(2026, 6, 30));
        periodo.setEstado("ACTIVO");

        when(repository.findByEstado("ACTIVO")).thenReturn(List.of(periodo));

        List<PeriodoRef> resultado = service.buscarPeriodosActivos();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).codigo()).isEqualTo("2026-1");
        assertThat(resultado.get(0).activo()).isTrue();
    }

        @Test
    void rechazaFechasNulas() {
        assertThatThrownBy(() -> service.registrarPeriodo(
                "2026-1",
                null,
                LocalDate.of(2026, 6, 30),
                "ACTIVO"))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaEstadoInvalido() {
        assertThatThrownBy(() -> service.registrarPeriodo(
                "2026-1",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                "PENDIENTE"))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void buscaPeriodoPorIdExistente() {
        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setIdPeriodo(1);
        periodo.setCodigo("2026-1");
        periodo.setFechaInicio(LocalDate.of(2026, 1, 1));
        periodo.setFechaFin(LocalDate.of(2026, 6, 30));
        periodo.setEstado("ACTIVO");

        when(repository.findById(1)).thenReturn(Optional.of(periodo));

        Optional<PeriodoRef> resultado = service.buscarPeriodo(1);

        assertThat(resultado).isPresent();
        assertThat(resultado.get().idPeriodo()).isEqualTo(1);
        assertThat(resultado.get().codigo()).isEqualTo("2026-1");
        assertThat(resultado.get().activo()).isTrue();
    }

    @Test
    void buscaPeriodoPorIdInexistente() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        Optional<PeriodoRef> resultado = service.buscarPeriodo(99);

        assertThat(resultado).isEmpty();
    }

    @Test
    void buscaPeriodoPorCodigoExistente() {
        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setIdPeriodo(1);
        periodo.setCodigo("2026-1");
        periodo.setFechaInicio(LocalDate.of(2026, 1, 1));
        periodo.setFechaFin(LocalDate.of(2026, 6, 30));
        periodo.setEstado("ACTIVO");

        when(repository.findByCodigo("2026-1")).thenReturn(Optional.of(periodo));

        Optional<PeriodoRef> resultado = service.buscarPeriodoPorCodigo("2026-1");

        assertThat(resultado).isPresent();
        assertThat(resultado.get().codigo()).isEqualTo("2026-1");
        assertThat(resultado.get().fechaInicio()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(resultado.get().fechaFin()).isEqualTo(LocalDate.of(2026, 6, 30));
    }

    @Test
    void buscaPeriodoPorCodigoInexistente() {
        when(repository.findByCodigo("2099-1")).thenReturn(Optional.empty());

        Optional<PeriodoRef> resultado = service.buscarPeriodoPorCodigo("2099-1");

        assertThat(resultado).isEmpty();
    }

    @Test
    void obtienePeriodoExistente() {
        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setIdPeriodo(1);
        periodo.setCodigo("2026-1");
        periodo.setFechaInicio(LocalDate.of(2026, 1, 1));
        periodo.setFechaFin(LocalDate.of(2026, 6, 30));
        periodo.setEstado("ACTIVO");

        when(repository.findById(1)).thenReturn(Optional.of(periodo));

        PeriodoRef resultado = service.obtenerPeriodo(1);

        assertThat(resultado.idPeriodo()).isEqualTo(1);
        assertThat(resultado.codigo()).isEqualTo("2026-1");
        assertThat(resultado.activo()).isTrue();
    }

    @Test
    void rechazaObtenerPeriodoInexistente() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtenerPeriodo(99))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void consultaPeriodosActivosCuandoNoExisten() {
        when(repository.findByEstado("ACTIVO")).thenReturn(List.of());

        List<PeriodoRef> resultado = service.buscarPeriodosActivos();

        assertThat(resultado).isEmpty();
    }
}
