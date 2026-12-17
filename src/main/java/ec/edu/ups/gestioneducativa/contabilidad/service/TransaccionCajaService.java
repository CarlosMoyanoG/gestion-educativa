package ec.edu.ups.gestioneducativa.contabilidad.service;

import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.common.exception.*;
import ec.edu.ups.gestioneducativa.common.service.AccesoModuloService;
import ec.edu.ups.gestioneducativa.contabilidad.dto.*;
import ec.edu.ups.gestioneducativa.contabilidad.model.*;
import ec.edu.ups.gestioneducativa.contabilidad.repository.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Coordinates cash, receipt adapter, balanced journal and audit in one database transaction. */
@Service
public class TransaccionCajaService implements TransaccionesFinancierasContract {
    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private final TransaccionCajaRepository transacciones;
    private final MapeoContableRepository mapeos;
    private final AsientoRepository asientos;
    private final LineaAsientoRepository lineas;
    private final AccesoModuloService acceso;
    private final ObjectProvider<CuentasActivasContract> cuentas;
    private final ObjectProvider<EmisionComprobanteContract> comprobantes;
    private final JdbcTemplate jdbc;

    public TransaccionCajaService(TransaccionCajaRepository transacciones,
            MapeoContableRepository mapeos, AsientoRepository asientos, LineaAsientoRepository lineas,
            AccesoModuloService acceso, ObjectProvider<CuentasActivasContract> cuentas,
            ObjectProvider<EmisionComprobanteContract> comprobantes, JdbcTemplate jdbc) {
        this.transacciones = transacciones;
        this.mapeos = mapeos;
        this.asientos = asientos;
        this.lineas = lineas;
        this.acceso = acceso;
        this.cuentas = cuentas;
        this.comprobantes = comprobantes;
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public ResultadoCaja confirmar(ComandoCaja solicitud, ComandoComprobante comprobanteSolicitud) {
        return confirmar(solicitud, comprobanteSolicitud, comprobanteSolicitud != null);
    }

    @Transactional
    public ResultadoCaja confirmar(ComandoCaja solicitud, ComandoComprobante comprobanteSolicitud, boolean servicioEducativo) {
        UsuarioContexto actor = acceso.exigir("contabilidad", "registrar");
        ComandoCaja movimiento = validarMovimiento(solicitud, actor.idUsuario());
        ComandoComprobante comprobante = normalizarComprobante(comprobanteSolicitud, movimiento.importe());
        if (servicioEducativo != (comprobante != null)) {
            throw new BusinessRuleException("Un ingreso por servicio educativo requiere comprobante; no se permite comprobante para otro origen");
        }
        if (servicioEducativo && !TipoTransaccionCaja.INGRESO.name().equals(movimiento.tipo())) {
            throw new BusinessRuleException("Un servicio educativo debe registrarse como ingreso");
        }
        if (comprobante != null && !TipoTransaccionCaja.INGRESO.name().equals(movimiento.tipo())) {
            throw new BusinessRuleException("No se puede asociar un comprobante de venta a un egreso");
        }

        bloquearUuid(movimiento.idTransaccion());
        var existente = transacciones.findById(movimiento.idTransaccion());
        if (existente.isPresent()) return reintentoCompatible(existente.get(), movimiento, comprobante);
        if (asientos.findByIdTransaccion(movimiento.idTransaccion()).isPresent()) {
            throw new ConflictException("Existe un asiento sin su movimiento de caja asociado");
        }

        TipoTransaccionCaja tipo = TipoTransaccionCaja.valueOf(movimiento.tipo());
        MapeoContable mapeo = mapeos.findByTipoAndConcepto(tipo.name(), movimiento.concepto())
                .orElseThrow(() -> new BusinessRuleException("No existe mapeo contable para el tipo y concepto solicitados"));
        if (Objects.equals(mapeo.getIdCuentaDebito(), mapeo.getIdCuentaCredito())) {
            throw new BusinessRuleException("El mapeo contable debe definir cuentas distintas para débito y crédito");
        }
        CuentasActivasContract cuentasActivas = cuentas.getIfAvailable();
        if (cuentasActivas == null) throw new DependencyUnavailableException("El adaptador de cuentas activas no está integrado");
        if (!cuentasActivas.estaActiva(mapeo.getIdCuentaDebito()) || !cuentasActivas.estaActiva(mapeo.getIdCuentaCredito())) {
            throw new BusinessRuleException("El mapeo contable referencia una cuenta inactiva");
        }

        TransaccionCaja transaccion = new TransaccionCaja();
        transaccion.setIdTransaccion(movimiento.idTransaccion());
        transaccion.setIdUsuario(actor.idUsuario());
        transaccion.setFecha(OffsetDateTime.now(ZoneOffset.UTC));
        transaccion.setTipo(tipo.name());
        transaccion.setImporte(movimiento.importe());
        transaccion.setConcepto(movimiento.concepto());
        transaccion.setRespaldo(movimiento.respaldo());
        transacciones.saveAndFlush(transaccion);

        String numeroComprobante = null;
        if (comprobante != null) numeroComprobante = emitirComprobante(transaccion, comprobante);

        Asiento asiento = new Asiento();
        asiento.setIdTransaccion(transaccion.getIdTransaccion());
        asiento.setFecha(transaccion.getFecha());
        asiento.setReferencia(transaccion.getIdTransaccion().toString());
        asiento.setNumero(numeroTemporal(transaccion.getIdTransaccion()));
        asiento = asientos.saveAndFlush(asiento);
        asiento.setNumero(numeroAsiento(asiento.getIdAsiento()));
        asiento = asientos.saveAndFlush(asiento);

        List<LineaAsiento> lineasAsiento = crearLineas(asiento.getIdAsiento(), mapeo, movimiento.importe());
        validarBalance(lineasAsiento);
        lineas.saveAllAndFlush(lineasAsiento);
        validarBalancePersistido(asiento.getIdAsiento());

        acceso.auditar("REGISTRAR_" + tipo.name(), "transaccion_caja", movimiento.idTransaccion().toString());
        acceso.auditar("GENERAR_ASIENTO", "asiento", asiento.getIdAsiento().toString());
        return new ResultadoCaja(movimiento.idTransaccion(), asiento.getNumero(), numeroComprobante);
    }

    @Transactional(readOnly = true)
    public TransaccionCajaRespuesta consultar(UUID idTransaccion) {
        acceso.exigir("contabilidad", "consultar");
        TransaccionCaja transaccion = transacciones.findById(idTransaccion)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la transacción de caja solicitada"));
        Asiento asiento = asientos.findByIdTransaccion(idTransaccion)
                .orElseThrow(() -> new BusinessRuleException("La transacción existente no tiene asiento asociado"));
        List<LineaAsiento> lineasPersistidas = lineas.findByIdAsientoOrderByIdLinea(asiento.getIdAsiento());
        validarBalance(lineasPersistidas);
        List<LineaAsientoRespuesta> detalles = lineasPersistidas.stream()
                .map(linea -> new LineaAsientoRespuesta(linea.getIdCuenta(), linea.getDebito(), linea.getCredito())).toList();
        AsientoRespuesta asientoRespuesta = new AsientoRespuesta(asiento.getIdAsiento(), asiento.getNumero(),
                asiento.getFecha(), asiento.getReferencia(), detalles);
        return new TransaccionCajaRespuesta(transaccion.getIdTransaccion(), transaccion.getFecha(), transaccion.getTipo(),
                transaccion.getImporte(), transaccion.getConcepto(), transaccion.getRespaldo(), transaccion.getIdUsuario(),
                leerComprobante(transaccion.getIdTransaccion()).map(ComprobanteGuardado::numero).orElse(null), asientoRespuesta);
    }

    private void bloquearUuid(UUID id) {
        long clave = id.getMostSignificantBits() ^ id.getLeastSignificantBits();
        jdbc.query("SELECT pg_advisory_xact_lock(?)", rs -> { if (rs.next()) rs.getObject(1); }, clave);
    }

    private void validarBalancePersistido(Integer idAsiento) {
        var totales = jdbc.queryForMap("SELECT COALESCE(sum(debito), 0) AS debitos, COALESCE(sum(credito), 0) AS creditos FROM linea_asiento WHERE id_asiento=?", idAsiento);
        BigDecimal debitos = (BigDecimal) totales.get("debitos");
        BigDecimal creditos = (BigDecimal) totales.get("creditos");
        if (debitos.compareTo(creditos) != 0) throw new BusinessRuleException("El asiento persistido quedó descuadrado");
    }

    private ResultadoCaja reintentoCompatible(TransaccionCaja existente, ComandoCaja solicitud,
                                               ComandoComprobante comprobanteSolicitud) {
        boolean iguales = Objects.equals(existente.getIdUsuario(), solicitud.idUsuario())
                && Objects.equals(existente.getTipo(), solicitud.tipo())
                && existente.getImporte().compareTo(solicitud.importe()) == 0
                && Objects.equals(existente.getConcepto(), solicitud.concepto())
                && Objects.equals(existente.getRespaldo(), solicitud.respaldo());
        if (!iguales) throw new ConflictException("El UUID ya se utilizó con datos distintos");
        Asiento asiento = asientos.findByIdTransaccion(existente.getIdTransaccion())
                .orElseThrow(() -> new ConflictException("El UUID existe sin asiento; no se puede reintentar"));
        List<LineaAsiento> persistedLines = lineas.findByIdAsientoOrderByIdLinea(asiento.getIdAsiento());
        validarBalance(persistedLines);
        var receipt = leerComprobante(existente.getIdTransaccion());
        if (comprobanteSolicitud == null ? receipt.isPresent() : receipt.isEmpty() || !receipt.get().compatible(comprobanteSolicitud)) {
            throw new ConflictException("El UUID ya se utilizó con un comprobante distinto");
        }
        return new ResultadoCaja(existente.getIdTransaccion(), asiento.getNumero(), receipt.map(ComprobanteGuardado::numero).orElse(null));
    }

    private String emitirComprobante(TransaccionCaja transaccion, ComandoComprobante solicitud) {
        EmisionComprobanteContract emisor = comprobantes.getIfAvailable();
        if (emisor == null) throw new DependencyUnavailableException("El adaptador de emisión de comprobantes no está integrado");
        String numero = emisor.emitir(transaccion.getIdTransaccion(), solicitud);
        if (numero == null || numero.isBlank()) throw new BusinessRuleException("El emisor de comprobantes no devolvió un número válido");
        ComprobanteGuardado guardado = leerComprobante(transaccion.getIdTransaccion())
                .orElseThrow(() -> new BusinessRuleException("El emisor no persistió el comprobante en la transacción actual"));
        if (!"EMITIDO".equals(guardado.estado()) || !numero.equals(guardado.numero()) || !guardado.compatible(solicitud)) {
            throw new BusinessRuleException("El comprobante emitido no corresponde al movimiento y sus líneas");
        }
        return numero;
    }

    private java.util.Optional<ComprobanteGuardado> leerComprobante(UUID idTransaccion) {
        List<ComprobanteLineaRow> rows = jdbc.query("""
                SELECT c.numero, c.id_estudiante, c.adquirente, c.total, c.estado,
                       l.id_rubro, l.concepto AS concepto_linea, l.valor
                FROM comprobante c LEFT JOIN linea_comprobante l ON l.id_comprobante = c.id_comprobante
                WHERE c.id_transaccion = ? ORDER BY l.id_linea
                """, (rs, rowNum) -> new ComprobanteLineaRow(rs.getString("numero"), rs.getString("id_estudiante"),
                rs.getString("adquirente"), rs.getBigDecimal("total"), rs.getString("estado"),
                (Integer) rs.getObject("id_rubro"), rs.getString("concepto_linea"), rs.getBigDecimal("valor")), idTransaccion);
        if (rows.isEmpty()) return java.util.Optional.empty();
        ComprobanteLineaRow header = rows.getFirst();
        List<ComandoComprobante.Linea> receiptLines = new ArrayList<>();
        for (ComprobanteLineaRow row : rows) {
            if (row.lineaConcepto() != null) receiptLines.add(new ComandoComprobante.Linea(row.idRubro(), row.lineaConcepto(), row.valor()));
        }
        return java.util.Optional.of(new ComprobanteGuardado(header.numero(), header.idEstudiante(), header.adquirente(),
                header.total(), header.estado(), receiptLines));
    }

    private static ComandoCaja validarMovimiento(ComandoCaja solicitud, Integer idUsuario) {
        if (solicitud == null || solicitud.idTransaccion() == null) throw new BusinessRuleException("El UUID de transacción es obligatorio");
        if (solicitud.tipo() == null || (!solicitud.tipo().equals("INGRESO") && !solicitud.tipo().equals("EGRESO"))) {
            throw new BusinessRuleException("El tipo debe ser INGRESO o EGRESO");
        }
        if (solicitud.importe() == null || solicitud.importe().signum() <= 0) throw new BusinessRuleException("El importe debe ser positivo");
        BigDecimal importe = escalaDinero(solicitud.importe(), false);
        if (importe.precision() > 10) throw new BusinessRuleException("El importe excede la precisión numeric(10,2)");
        if (solicitud.concepto() == null || solicitud.concepto().isBlank() || solicitud.concepto().strip().length() > 60) {
            throw new BusinessRuleException("El concepto es obligatorio y debe caber en el mapeo contable");
        }
        if (solicitud.respaldo() == null || solicitud.respaldo().isBlank() || solicitud.respaldo().strip().length() > 255) {
            throw new BusinessRuleException("El respaldo es obligatorio y admite hasta 255 caracteres");
        }
        return new ComandoCaja(solicitud.idTransaccion(), idUsuario, solicitud.tipo(), importe,
                solicitud.concepto().strip(), solicitud.respaldo().strip());
    }

    private static ComandoComprobante normalizarComprobante(ComandoComprobante solicitud, BigDecimal importe) {
        if (solicitud == null) return null;
        if (solicitud.numero() == null || solicitud.numero().isBlank() || solicitud.numero().strip().length() > 20
                || solicitud.adquirente() == null || solicitud.adquirente().isBlank() || solicitud.adquirente().strip().length() > 120
                || solicitud.lineas() == null || solicitud.lineas().isEmpty()) {
            throw new BusinessRuleException("El comprobante requiere número, adquirente y al menos una línea");
        }
        if (solicitud.idEstudiante() != null && solicitud.idEstudiante().length() > 20) {
            throw new BusinessRuleException("El identificador de estudiante excede 20 caracteres");
        }
        BigDecimal total = escalaDinero(solicitud.total(), true);
        List<ComandoComprobante.Linea> lineas = new ArrayList<>();
        BigDecimal suma = ZERO;
        for (ComandoComprobante.Linea linea : solicitud.lineas()) {
            if (linea == null || linea.concepto() == null || linea.concepto().isBlank() || linea.concepto().strip().length() > 120
                    || linea.valor() == null || linea.valor().signum() < 0
                    || linea.idRubro() != null && linea.idRubro() <= 0) {
                throw new BusinessRuleException("Las líneas del comprobante contienen datos inválidos");
            }
            BigDecimal valor = escalaDinero(linea.valor(), true);
            if (valor.precision() > 10) throw new BusinessRuleException("El valor de línea excede numeric(10,2)");
            lineas.add(new ComandoComprobante.Linea(linea.idRubro(), linea.concepto().strip(), valor));
            suma = suma.add(valor);
        }
        if (total.precision() > 10 || total.compareTo(importe) != 0 || suma.compareTo(total) != 0) {
            throw new BusinessRuleException("El total del comprobante y la suma de sus líneas deben coincidir con el movimiento");
        }
        return new ComandoComprobante(solicitud.numero().strip(), solicitud.idEstudiante(), solicitud.adquirente().strip(), lineas, total);
    }

    private static BigDecimal escalaDinero(BigDecimal valor, boolean permiteCero) {
        if (valor == null || (permiteCero ? valor.signum() < 0 : valor.signum() <= 0)) {
            throw new BusinessRuleException(permiteCero ? "El valor monetario no puede ser negativo" : "El importe debe ser positivo");
        }
        try { return valor.setScale(2, RoundingMode.UNNECESSARY); }
        catch (ArithmeticException ex) { throw new BusinessRuleException("El valor monetario admite como máximo dos decimales"); }
    }

    private static List<LineaAsiento> crearLineas(Integer asientoId, MapeoContable mapeo, BigDecimal importe) {
        LineaAsiento debito = new LineaAsiento();
        debito.setIdAsiento(asientoId); debito.setIdCuenta(mapeo.getIdCuentaDebito());
        debito.setDebito(importe); debito.setCredito(ZERO);
        LineaAsiento credito = new LineaAsiento();
        credito.setIdAsiento(asientoId); credito.setIdCuenta(mapeo.getIdCuentaCredito());
        credito.setDebito(ZERO); credito.setCredito(importe);
        return List.of(debito, credito);
    }

    static void validarBalance(List<LineaAsiento> asiento) {
        if (asiento == null || asiento.size() < 2) throw new BusinessRuleException("El asiento requiere al menos dos líneas");
        BigDecimal debitos = BigDecimal.ZERO, creditos = BigDecimal.ZERO;
        for (LineaAsiento linea : asiento) {
            if (linea.getDebito() == null || linea.getCredito() == null || linea.getDebito().signum() < 0
                    || linea.getCredito().signum() < 0 || (linea.getDebito().signum() == 0) == (linea.getCredito().signum() == 0)) {
                throw new BusinessRuleException("Cada línea del asiento debe tener débito o crédito positivo, nunca ambos");
            }
            debitos = debitos.add(linea.getDebito());
            creditos = creditos.add(linea.getCredito());
        }
        if (debitos.compareTo(creditos) != 0) throw new BusinessRuleException("El asiento contable está descuadrado");
    }

    private static String numeroTemporal(UUID id) { return "P-" + id.toString().replace("-", "").substring(0, 18); }
    private static String numeroAsiento(Integer id) { return "AS-" + String.format("%010d", id); }

    private record ComprobanteLineaRow(String numero, String idEstudiante, String adquirente, BigDecimal total,
                                       String estado, Integer idRubro, String lineaConcepto, BigDecimal valor) {}
    private record ComprobanteGuardado(String numero, String idEstudiante, String adquirente, BigDecimal total,
                                       String estado, List<ComandoComprobante.Linea> lineas) {
        boolean compatible(ComandoComprobante solicitado) {
            if (!Objects.equals(numero, solicitado.numero()) || !Objects.equals(idEstudiante, solicitado.idEstudiante())
                    || !Objects.equals(adquirente, solicitado.adquirente()) || total.compareTo(solicitado.total()) != 0
                    || lineas.size() != solicitado.lineas().size()) return false;
            for (int i = 0; i < lineas.size(); i++) {
                ComandoComprobante.Linea actual = lineas.get(i), esperado = solicitado.lineas().get(i);
                if (!Objects.equals(actual.idRubro(), esperado.idRubro()) || !Objects.equals(actual.concepto(), esperado.concepto())
                        || actual.valor().compareTo(esperado.valor()) != 0) return false;
            }
            return true;
        }
    }
}
