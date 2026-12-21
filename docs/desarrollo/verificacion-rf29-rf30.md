# Verificación de RF-29 y RF-30

> Registro histórico de la verificación de esa intervención; para el estado vigente y evidencia posterior, consulta `docs/entrega/matriz-trazabilidad.md`.


**Fecha:** 2026-12-16 · **Base:** PostgreSQL 16 de pruebas, Flyway V4.

## CP-08 comprobado

`TransaccionCajaIntegrationTest` usa PostgreSQL real para movimientos, asientos, líneas y comprobantes. Seguridad, auditoría, cuentas activas y emisión de comprobantes se proveen como dobles de contratos dentro de la configuración de pruebas; por ello, estas pruebas verifican coordinación local y atomicidad, no la interoperabilidad de adaptadores productivos.

La clase cubre ingreso/egreso, usuario derivado de contexto, comprobante ligado al UUID y rechazado en egreso, validación HTTP, ausencia de mapeo y cuenta inactiva, fallo del emisor, fallo de auditoría, idempotencia/conflicto, concurrencia, falta de permiso, rechazo de asiento desbalanceado y modificación del crédito a nivel PostgreSQL. Para la última situación se verifica que movimiento, asiento, líneas, comprobante y líneas de comprobante no permanezcan tras rollback. La consulta individual comprueba que se entregue un DTO con las líneas balanceadas.

## Resultados

- Suite previa, con el servicio PostgreSQL de pruebas activo: 74 pruebas; 0 fallos, 0 errores, 0 omitidas.
- Suite RF-29/30: 13 pruebas; 0 fallos, 0 errores, 0 omitidas.
- Verificación final `\.\mvnw.cmd --batch-mode --no-transfer-progress clean verify`: 87 pruebas; 0 fallos, 0 errores, 0 omitidas; `BUILD SUCCESS`.

## Alcance de evidencia

Flyway validó y conservó el esquema V4 durante las ejecuciones. No se modificaron migraciones. Las pruebas no acreditan conexión con los adaptadores productivos pendientes. La carencia de vigencia en `mapeo_contable` y de un discriminador persistente para ingresos educativos se registra en [la descripción funcional](../funcionalidad/RF-29-RF-30-diario-caja.md).
