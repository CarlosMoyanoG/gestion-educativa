# RF-29 y RF-30: diario de caja y contabilización automática

**Responsable:** Carlos Moyano · **Estado:** implementación local; integración productiva pendiente · **Esquema:** Flyway V4

## API

Base: `/api/v1/transacciones-caja`.

| Método y ruta | Permiso | Comportamiento |
|---|---|---|
| `POST /api/v1/transacciones-caja` | `contabilidad:registrar` | Confirma un ingreso o egreso, su asiento y, si aplica, su comprobante. Responde con UUID, número de asiento y número de comprobante opcional. |
| `GET /api/v1/transacciones-caja/{idTransaccion}` | `contabilidad:consultar` | Consulta el movimiento como DTO junto con el asiento y sus líneas. |

Ejemplo de solicitud para un ingreso genérico:

```json
{
  "idTransaccion": "9f5b8104-cc58-4c48-960b-c7c64b0b4c82",
  "tipo": "INGRESO",
  "importe": 50.00,
  "concepto": "Matrícula",
  "respaldo": "recibo-2026-001.pdf",
  "servicioEducativo": false,
  "comprobante": null
}
```

Para una venta por servicio educativo, `servicioEducativo` debe ser `true` y `comprobante` debe contener `numero`, `idEstudiante` opcional, `adquirente`, `total` y una lista no vacía de líneas (`idRubro` opcional, `concepto`, `valor`). La suma de líneas y el total deben coincidir con el importe. Un egreso no acepta comprobante. La categoría se declara en la solicitud porque el esquema V4 no persiste un discriminador de origen del ingreso; por tanto, esta clasificación depende del consumidor hasta que se defina su representación de dominio.

## Reglas e integridad

- El usuario se toma de `SeguridadContract`, nunca del cuerpo HTTP. UUID, tipo, monto positivo, escala de dos decimales, concepto y respaldo se validan antes de persistir.
- El mapeo se resuelve por tipo y concepto en `mapeo_contable`. Sus cuentas de débito y crédito deben ser distintas y activas según `CuentasActivasContract`; no se codifican cuentas ni reglas contables en la aplicación.
- V4 no tiene columna de vigencia/estado en `mapeo_contable`. Se usa el mapeo configurado existente y se comprueba la actividad de las cuentas. No se puede afirmar que el mapeo tenga estado activo ni se alteró la migración.
- El asiento se asocia al UUID de caja y al respaldo mediante la relación con la transacción. Se generan líneas de débito y crédito por el importe y se valida que ambas sumas sean iguales.
- La confirmación, emisión y verificación del comprobante `EMITIDO`, asiento, líneas y auditoría participan en la transacción local. Un fallo produce rollback integral. La emisión se invoca por `EmisionComprobanteContract` con el UUID de la caja.
- El UUID se serializa con un bloqueo transaccional PostgreSQL y se respalda con las claves únicas de V4. Un reintento con el mismo contenido devuelve el resultado previo; un contenido incompatible genera conflicto.
- La consulta valida el balance persistido y no expone entidades JPA.

## Respuestas y dependencias

OpenAPI documenta `200`, `400`, `401`, `403`, `404`, `409`, `422` y `503`. La autorización y auditoría se solicitan mediante los contratos existentes. Al momento de esta implementación faltan los adaptadores productivos de seguridad, auditoría, cuentas activas y emisión de comprobantes; no se añaden sustitutos de producción. La operación falla de forma controlada con `503` cuando una dependencia obligatoria no está integrada. Las pruebas de integración sustituyen esos contratos con dobles exclusivos de test; la persistencia financiera se comprueba contra PostgreSQL.

Esta entrega cubre el registro y la consulta individual del diario de caja. No implementa el reporte Libro Diario RF-31.
