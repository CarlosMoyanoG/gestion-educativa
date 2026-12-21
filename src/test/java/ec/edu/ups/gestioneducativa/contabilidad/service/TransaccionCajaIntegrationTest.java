package ec.edu.ups.gestioneducativa.contabilidad.service;

import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.common.exception.GlobalExceptionHandler;
import ec.edu.ups.gestioneducativa.contabilidad.controller.TransaccionCajaController;
import ec.edu.ups.gestioneducativa.contabilidad.model.LineaAsiento;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@ActiveProfiles("test")
@SpringBootTest
@Import(TransaccionCajaIntegrationTest.AdaptadoresPrueba.class)
class TransaccionCajaIntegrationTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired TransaccionCajaService service;
    @Autowired TransaccionCajaController controller;
    @Autowired SeguridadContract seguridad;
    @Autowired AuditoriaContract auditoria;
    @Autowired CuentasActivasContract cuentas;
    @Autowired EmisionComprobanteContract emisor;
    MockMvc mvc;

    private final List<UUID> ids = new ArrayList<>();
    private String suffix, concept;
    private Integer profileId, userId, debitAccount, creditAccount;
    private UsuarioContexto actor;
    private boolean unbalanceTrigger;

    @BeforeEach void preparar() {
        ids.clear();
        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator).build();
        reset(seguridad, auditoria, cuentas, emisor);
        suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        concept = "CP-" + suffix;
        profileId = insert("INSERT INTO perfil(nombre) VALUES (?) RETURNING id_perfil", "CASH-" + suffix);
        userId = insert("INSERT INTO usuario(id_perfil,identificador,nombre,correo,hash_contrasena) VALUES (?,?,?,?,?) RETURNING id_usuario",
                profileId, "CASH-" + suffix, "Test actor", "cash-" + suffix + "@test.invalid", "not-a-real-secret");
        debitAccount = insert("INSERT INTO cuenta_contable(codigo,nombre,activa) VALUES (?,?,true) RETURNING id_cuenta", "DB-" + suffix, "Debit test");
        creditAccount = insert("INSERT INTO cuenta_contable(codigo,nombre,activa) VALUES (?,?,true) RETURNING id_cuenta", "CR-" + suffix, "Credit test");
        jdbc.update("INSERT INTO mapeo_contable(tipo,concepto,id_cuenta_debito,id_cuenta_credito) VALUES ('INGRESO',?,?,?)", concept, debitAccount, creditAccount);
        jdbc.update("INSERT INTO mapeo_contable(tipo,concepto,id_cuenta_debito,id_cuenta_credito) VALUES ('EGRESO',?,?,?)", concept, debitAccount, creditAccount);
        actor = new UsuarioContexto(userId, "CASH-" + suffix, null, null, "CAJERO", java.util.Set.of("contabilidad:registrar", "contabilidad:consultar"));
        when(seguridad.usuarioActual()).thenReturn(Optional.of(actor));
        when(seguridad.autorizado(anyString(), anyString())).thenReturn(true);
        when(cuentas.estaActiva(debitAccount)).thenReturn(true);
        when(cuentas.estaActiva(creditAccount)).thenReturn(true);
        doNothing().when(auditoria).registrar(anyString(), anyString(), anyString());
        doAnswer(invocation -> emitirEnPostgres(invocation.getArgument(0), invocation.getArgument(1)))
                .when(emisor).emitir(any(UUID.class), any(ComandoComprobante.class));
    }

    @AfterEach void limpiar() {
        if (unbalanceTrigger) {
            jdbc.execute("DROP TRIGGER IF EXISTS tr_test_unbalance_credit ON linea_asiento");
            jdbc.execute("DROP FUNCTION IF EXISTS test_unbalance_credit()");
            unbalanceTrigger = false;
        }
        for (UUID id : ids) {
            jdbc.update("DELETE FROM linea_comprobante WHERE id_comprobante IN (SELECT id_comprobante FROM comprobante WHERE id_transaccion=?)", id);
            jdbc.update("DELETE FROM comprobante WHERE id_transaccion=?", id);
            jdbc.update("DELETE FROM linea_asiento WHERE id_asiento IN (SELECT id_asiento FROM asiento WHERE id_transaccion=?)", id);
            jdbc.update("DELETE FROM asiento WHERE id_transaccion=?", id);
            jdbc.update("DELETE FROM transaccion_caja WHERE id_transaccion=?", id);
        }
        if (concept != null) jdbc.update("DELETE FROM mapeo_contable WHERE concepto=?", concept);
        if (debitAccount != null) jdbc.update("DELETE FROM cuenta_contable WHERE id_cuenta IN (?,?)", debitAccount, creditAccount);
        if (userId != null) jdbc.update("DELETE FROM usuario WHERE id_usuario=?", userId);
        if (profileId != null) jdbc.update("DELETE FROM perfil WHERE id_perfil=?", profileId);
    }

    @Test void registraIngresoYEgresoConAsientosBalanceadosEnPostgres() {
        UUID incomeId = id(); UUID expenseId = id();
        ResultadoCaja income = service.confirmar(comando(incomeId, "INGRESO", "50.00", concept), null);
        ResultadoCaja expense = service.confirmar(comando(expenseId, "EGRESO", "12.35", concept), null);
        assertThat(income.idTransaccion()).isEqualTo(incomeId);
        assertThat(expense.idTransaccion()).isEqualTo(expenseId);
        assertBalanced(incomeId);
        assertBalanced(expenseId);
        assertThat(count("SELECT count(*) FROM transaccion_caja WHERE id_transaccion IN (?,?)", incomeId, expenseId)).isEqualTo(2);
        assertThat(count("SELECT count(*) FROM asiento WHERE id_transaccion IN (?,?)", incomeId, expenseId)).isEqualTo(2);
        verify(auditoria, times(4)).registrar(anyString(), anyString(), anyString());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM transaccion_caja WHERE id_transaccion=? AND id_usuario=?", Integer.class, incomeId, userId)).isEqualTo(1);
    }

    @Test void comprobanteDeIngresoSeEmiteUnaVezYQuedaVinculadoAlUuid() {
        UUID id = id();
        ComandoComprobante receipt = comprobante("25.00");
        ResultadoCaja result = service.confirmar(comando(id, "INGRESO", "25.00", concept), receipt);
        assertThat(result.numeroComprobante()).isEqualTo(receipt.numero());
        assertThat(count("SELECT count(*) FROM comprobante WHERE id_transaccion=? AND total=25 AND estado='EMITIDO'", id)).isEqualTo(1);
        assertThat(count("SELECT count(*) FROM linea_comprobante WHERE id_comprobante=(SELECT id_comprobante FROM comprobante WHERE id_transaccion=?)", id)).isEqualTo(1);
        assertBalanced(id);
    }

    @Test void consultaMovimientoDevuelveDtoConAsientoBalanceado() throws Exception {
        UUID id = id();
        service.confirmar(comando(id, "INGRESO", "25.00", concept), null);
        mvc.perform(get("/api/v1/transacciones-caja/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idTransaccion").value(id.toString()))
                .andExpect(jsonPath("$.asiento.lineas.length()").value(2));
    }

    @Test void egresoNoAdmiteComprobanteYFallaAntesDePersistir() {
        UUID id = id();
        assertThatThrownBy(() -> service.confirmar(comando(id, "EGRESO", "10.00", concept), comprobante("10.00")))
                .isInstanceOf(RuntimeException.class);
        assertNoFinancialRows(id);
        verifyNoInteractions(emisor);
    }

    @Test void rechazaMontoNoPositivoYDatosObligatoriosEnHttp() throws Exception {
        UUID id = id();
        assertThatThrownBy(() -> service.confirmar(comando(id, "INGRESO", "0.00", concept), null))
                .isInstanceOf(RuntimeException.class);
        assertNoFinancialRows(id);
        mvc.perform(post("/api/v1/transacciones-caja").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
        String incompleteReceipt = "{\"idTransaccion\":\"" + id + "\",\"tipo\":\"INGRESO\",\"importe\":10.00,"
                + "\"concepto\":\"" + concept + "\",\"respaldo\":\"proof.pdf\",\"servicioEducativo\":true,"
                + "\"comprobante\":{\"numero\":\"F-1\",\"adquirente\":\"Test\",\"total\":10.00}}";
        mvc.perform(post("/api/v1/transacciones-caja").contentType("application/json").content(incompleteReceipt))
                .andExpect(status().isBadRequest());
    }

    @Test void mapeoAusenteOCuentaInactivaProducenRollbackCompleto() {
        UUID id = id();
        String otherConcept = "NO-MAP-" + suffix;
        assertThatThrownBy(() -> service.confirmar(comando(id, "INGRESO", "8.00", otherConcept), null))
                .isInstanceOf(RuntimeException.class);
        assertNoFinancialRows(id);
        when(cuentas.estaActiva(creditAccount)).thenReturn(false);
        assertThatThrownBy(() -> service.confirmar(comando(id, "INGRESO", "8.00", concept), null))
                .isInstanceOf(RuntimeException.class);
        assertNoFinancialRows(id);
    }

    @Test void falloDeEmisionDeComprobanteHaceRollbackDeMovimientoYAsiento() {
        UUID id = id();
        doThrow(new IllegalStateException("emission failed")).when(emisor).emitir(any(UUID.class), any(ComandoComprobante.class));
        assertThatThrownBy(() -> service.confirmar(comando(id, "INGRESO", "25.00", concept), comprobante("25.00")))
                .isInstanceOf(IllegalStateException.class);
        assertNoFinancialRows(id);
        verify(auditoria, never()).registrar(anyString(), anyString(), anyString());
    }

    @Test void falloDeAuditoriaRevierteMovimientoAsientoYComprobante() {
        UUID id = id();
        doThrow(new IllegalStateException("audit failed")).when(auditoria).registrar(eq("GENERAR_ASIENTO"), anyString(), anyString());
        assertThatThrownBy(() -> service.confirmar(comando(id, "INGRESO", "25.00", concept), comprobante("25.00")))
                .isInstanceOf(IllegalStateException.class);
        assertNoFinancialRows(id);
    }

    @Test void reintentoCompatibleNoDuplicaYDatosDistintosDanConflicto() {
        UUID id = id();
        ComandoCaja request = comando(id, "INGRESO", "25.00", concept);
        ComandoComprobante receipt = comprobante("25.00");
        ResultadoCaja first = service.confirmar(request, receipt);
        ResultadoCaja retry = service.confirmar(request, receipt);
        assertThat(retry).isEqualTo(first);
        assertThat(count("SELECT count(*) FROM transaccion_caja WHERE id_transaccion=?", id)).isEqualTo(1);
        assertThat(count("SELECT count(*) FROM asiento WHERE id_transaccion=?", id)).isEqualTo(1);
        assertThat(count("SELECT count(*) FROM comprobante WHERE id_transaccion=?", id)).isEqualTo(1);
        verify(emisor, times(1)).emitir(eq(id), any(ComandoComprobante.class));
        assertThatThrownBy(() -> service.confirmar(comando(id, "INGRESO", "25.00", "Different concept"), receipt))
                .isInstanceOf(RuntimeException.class);
        assertThat(count("SELECT count(*) FROM transaccion_caja WHERE id_transaccion=?", id)).isEqualTo(1);
    }

    @Test void solicitudesConcurrentesConElMismoUuidConfirmanUnaOperacion() throws Exception {
        UUID id = id();
        ComandoCaja request = comando(id, "INGRESO", "35.00", concept);
        var pool = Executors.newFixedThreadPool(2);
        var start = new CountDownLatch(1);
        try {
            Future<ResultadoCaja> one = pool.submit(() -> { start.await(); return service.confirmar(request, null); });
            Future<ResultadoCaja> two = pool.submit(() -> { start.await(); return service.confirmar(request, null); });
            start.countDown();
            assertThat(one.get()).isEqualTo(two.get());
            assertThat(count("SELECT count(*) FROM transaccion_caja WHERE id_transaccion=?", id)).isEqualTo(1);
            assertThat(count("SELECT count(*) FROM asiento WHERE id_transaccion=?", id)).isEqualTo(1);
            assertBalanced(id);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test void identidadSinPermisoNoConfirmaMovimiento() throws Exception {
        UUID id = id();
        when(seguridad.autorizado("contabilidad", "registrar")).thenReturn(false);
        mvc.perform(post("/api/v1/transacciones-caja").contentType("application/json")
                        .content(json(id, "INGRESO", "10.00", concept)))
                .andExpect(status().isForbidden());
        assertNoFinancialRows(id);
    }

    @Test void validarBalanceRechazaLineasDescuadradas() {
        LineaAsiento debit = line(10, 0);
        LineaAsiento credit = line(0, 9);
        assertThatThrownBy(() -> TransaccionCajaService.validarBalance(List.of(debit, credit)))
                .isInstanceOf(RuntimeException.class);
    }

    @Test void asientoAlteradoAlPersistirProvocaRollbackCompleto() {
        UUID id = id();
        jdbc.execute("""
                CREATE FUNCTION test_unbalance_credit() RETURNS trigger LANGUAGE plpgsql AS $$
                BEGIN
                    IF NEW.credito > 0 THEN NEW.credito := NEW.credito + 1; END IF;
                    RETURN NEW;
                END;
                $$
                """);
        jdbc.execute("CREATE TRIGGER tr_test_unbalance_credit BEFORE INSERT ON linea_asiento FOR EACH ROW EXECUTE FUNCTION test_unbalance_credit()");
        unbalanceTrigger = true;

        assertThatThrownBy(() -> service.confirmar(comando(id, "INGRESO", "8.00", concept), null))
                .isInstanceOf(RuntimeException.class);
        assertNoFinancialRows(id);
    }

    private String emitirEnPostgres(UUID id, ComandoComprobante comprobante) {
        Integer idComprobante = insert("INSERT INTO comprobante(numero,id_transaccion,id_estudiante,adquirente,total,estado) VALUES (?,?,?, ?,?,'EMITIDO') RETURNING id_comprobante",
                comprobante.numero(), id, comprobante.idEstudiante(), comprobante.adquirente(), comprobante.total());
        for (ComandoComprobante.Linea line : comprobante.lineas()) {
            jdbc.update("INSERT INTO linea_comprobante(id_comprobante,id_rubro,concepto,valor) VALUES (?,?,?,?)",
                    idComprobante, line.idRubro(), line.concepto(), line.valor());
        }
        return comprobante.numero();
    }

    private void assertBalanced(UUID id) {
        assertThat(jdbc.queryForObject("SELECT sum(debito) FROM linea_asiento WHERE id_asiento=(SELECT id_asiento FROM asiento WHERE id_transaccion=?)", BigDecimal.class, id))
                .isEqualByComparingTo(jdbc.queryForObject("SELECT sum(credito) FROM linea_asiento WHERE id_asiento=(SELECT id_asiento FROM asiento WHERE id_transaccion=?)", BigDecimal.class, id));
    }
    private void assertNoFinancialRows(UUID id) {
        assertThat(count("SELECT count(*) FROM transaccion_caja WHERE id_transaccion=?", id)).isZero();
        assertThat(count("SELECT count(*) FROM asiento WHERE id_transaccion=?", id)).isZero();
        assertThat(count("SELECT count(*) FROM linea_asiento WHERE id_asiento IN (SELECT id_asiento FROM asiento WHERE id_transaccion=?)", id)).isZero();
        assertThat(count("SELECT count(*) FROM comprobante WHERE id_transaccion=?", id)).isZero();
        assertThat(count("SELECT count(*) FROM linea_comprobante WHERE id_comprobante IN (SELECT id_comprobante FROM comprobante WHERE id_transaccion=?)", id)).isZero();
    }
    private UUID id() { UUID id = UUID.randomUUID(); ids.add(id); return id; }
    private ComandoCaja comando(UUID id, String tipo, String importe, String concepto) {
        return new ComandoCaja(id, -1, tipo, new BigDecimal(importe), concepto, "proof-" + suffix + ".pdf");
    }
    private ComandoComprobante comprobante(String total) {
        BigDecimal amount = new BigDecimal(total);
        return new ComandoComprobante("F-" + suffix, null, "Adquirente de prueba",
                List.of(new ComandoComprobante.Linea(null, "Servicio educativo", amount)), amount);
    }
    private LineaAsiento line(int debit, int credit) {
        LineaAsiento line = new LineaAsiento();
        line.setIdAsiento(1); line.setIdCuenta(debitAccount);
        line.setDebito(new BigDecimal(debit)); line.setCredito(new BigDecimal(credit));
        return line;
    }
    private String json(UUID id, String tipo, String importe, String concepto) {
        return "{\"idTransaccion\":\"" + id + "\",\"tipo\":\"" + tipo + "\",\"importe\":" + importe
                + ",\"concepto\":\"" + concepto + "\",\"respaldo\":\"proof-" + suffix + ".pdf\",\"servicioEducativo\":false}";
    }
    private Integer count(String sql, Object... args) { return jdbc.queryForObject(sql, Integer.class, args); }
    private Integer insert(String sql, Object... args) { return jdbc.queryForObject(sql, Integer.class, args); }

    @TestConfiguration
    static class AdaptadoresPrueba {
        @Bean @Primary SeguridadContract security() { return mock(SeguridadContract.class); }
        @Bean @Primary AuditoriaContract audit() { return mock(AuditoriaContract.class); }
        @Bean @Primary CuentasActivasContract activeAccounts() { return mock(CuentasActivasContract.class); }
        @Bean @Primary EmisionComprobanteContract receiptIssuer() { return mock(EmisionComprobanteContract.class); }
    }
}
