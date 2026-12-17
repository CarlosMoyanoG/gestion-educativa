# Estrategias transaccionales

Este documento fija límites para las implementaciones y registra el flujo RF-05 disponible. Los demás procesos descritos permanecen como estrategia, no como evidencia de que estén implementados.

## Matrícula — propietario: Pedro

1. Separar `validar` de `confirmar`; una validación no reserva cupo ni persiste matrícula parcial.
2. Confirmar en una transacción local: bloquear/serializar al estudiante, validar período, grupos, sesiones y rubros; reservar cada cupo con `UPDATE grupo SET cupos_disponibles=cupos_disponibles-1 WHERE id_grupo=? AND cupos_disponibles>0`; crear cabecera, detalles y rubros; auditar; confirmar.
3. Si cualquier reserva o escritura falla, rollback completo. Reservar múltiples grupos en orden ascendente para limitar interbloqueos. La consulta de matrículas confirmadas es de Pedro y solo expone filas comprometidas.

## Oferta — propietario: Juan

Las comprobaciones de horario consideran días con fechas reales comunes dentro de vigencias. Los intervalos son semiabiertos: `inicioA < finB && inicioB < finA`. Escrituras concurrentes deben serializarse por docente/espacio o revalidarse con bloqueo antes de confirmar.

## Evaluación — propietario: Carlos

`configuracion_evaluacion` conserva versiones históricas y es fuente autoritativa. Cambiar escala o componentes crea nueva configuración; nunca mutar versión usada por una nota. Una sola versión se marca activa por grupo. Sincronizar dentro de la misma transacción los campos heredados escala/versión de grupo. Antes de calcular nota final, seleccionar una versión única y comprobar que todos sus componentes previstos tienen nota válida; no mezclar componentes de versiones distintas. Calcular con `BigDecimal`, suma de pesos 100 y redondeo convencional a dos decimales. Publicar es una acción autorizada independiente. Rectificación conserva motivo, actor, autorización y valores; invalida/recalcula nota final, que vuelve a no publicada.

RF-05 serializa por bloqueo de fila de grupo, desactiva la configuración anterior antes de activar una nueva y mantiene sincronizados los datos del grupo dentro de la transacción. RF-24 usa el mismo bloqueo de grupo para evitar carreras entre cierre y escrituras; exige finales publicadas vigentes para cerrar y guarda la versión activa en el acta. Una rectificación conserva actor, autorizador, motivo, fecha y valores en `rectificacion`, deja la calificación sin publicar e invalida la final afectada. El acta permanece cerrada; solo los componentes rectificados después del cierre pueden volver a publicarse, y la final debe recalcularse y publicarse de nuevo. La SRS no define aprobación en dos pasos: se registra el usuario autenticado autorizado como autor y autorizador. Toda escritura requiere auditoría en la transacción. Los beans productivos de seguridad/auditoría siguen pendientes de integración. Véanse `docs/funcionalidad/RF-05-configuracion-evaluacion.md` y `docs/funcionalidad/RF-24-actas-rectificaciones.md`.

## Caja y contabilidad — coordinador Carlos, comprobante Mateo

1. Carlos determina UUID idempotente. Si ya existe: contenido igual retorna el resultado previo; contenido distinto responde conflicto y no sobrescribe.
2. En una transacción local guardar movimiento de caja. Para una venta, debe ser `INGRESO`; invocar `EmisionComprobanteContract.emitir(UUID, comando)` para que Mateo guarde comprobante y líneas en esa misma transacción.
3. Validar que el total de líneas del comprobante sea el importe y corresponda a la transacción UUID. Crear asiento y líneas con cuentas activas y mapeo vigente; validar que débitos y créditos coincidan.
4. Auditar y confirmar solo al final. Falta de mapeo, comprobante incompatible, diferencia de totales, asiento descuadrado o fallo de persistencia provoca rollback integral.

Mateo no inicia ni confirma una transacción independiente. No se usa llamada remota, evento asíncrono ni transacción separada entre módulos. Totales y balance entre filas son validaciones del servicio, no CHECK ni triggers.

La implementación local expone `POST /api/v1/transacciones-caja` y consulta individual por UUID. Un bloqueo advisory transaccional de PostgreSQL serializa reintentos del mismo UUID; PK/UNIQUE de V4 siguen siendo la defensa final. La emisión debe dejar el comprobante en estado `EMITIDO` y sus líneas visibles en la transacción actual. La categoría `servicioEducativo` se recibe explícitamente porque V4 no la conserva en la transacción de caja. El esquema tampoco incluye vigencia en `mapeo_contable`: se valida la actividad de ambas cuentas vía contrato, pero no puede comprobarse un estado activo del propio mapeo. No se alteró V1–V4. Seguridad, auditoría, cuentas y emisor requieren sus adaptadores productivos; sin ellos, la operación no confirma y devuelve error controlado.

## Base y API

Las restricciones FK/UNIQUE/CHECK rechazan combinaciones imposibles. Se traducen a respuestas ProblemDetail sin filtrar detalles SQL. Para la lectura RF-26, usar transacción de solo lectura `REPEATABLE_READ` con snapshot consistente y preservar las filas de matrículas/componentes aunque no haya calificación. Valores no publicados se mapean a `null`; publicado cero se conserva. La traza RF-28 se registra al terminar el flujo HTTP en una transacción `REQUIRES_NEW` para sobrevivir al rollback de consulta; solo persiste hora, ID de consumidor legítimamente identificado, ID de solicitud y código HTTP.
