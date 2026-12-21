# RF-24: cierre de actas y rectificaciones

**Estado:** implementación parcial con persistencia y pruebas PostgreSQL. La integración productiva de seguridad y auditoría sigue pendiente. Se conserva el esquema V4; las tablas existentes `acta` y `rectificacion` almacenan el estado y el historial.

## Endpoints

| Método y ruta | Descripción | Permiso |
|---|---|---|
| GET `/api/v1/grupos/{idGrupo}/acta` | Consulta estado, fecha de cierre y cantidad de finales pendientes, ausentes o desactualizadas | `calificaciones:consultar_acta` |
| POST `/api/v1/grupos/{idGrupo}/acta/cerrar` | Cierra el acta si hay matrículas y todas tienen final publicada y vigente | `calificaciones:cerrar_acta` |
| GET `/api/v1/grupos/{idGrupo}/acta/rectificaciones` | Lista la trazabilidad de rectificaciones del grupo | `calificaciones:consultar_rectificaciones` |
| POST `/api/v1/matriculas/detalles/{idDetalle}/calificaciones/{idCalificacion}/rectificar` | Rectifica una calificación de componente | `calificaciones:rectificar` |
| POST `/api/v1/matriculas/detalles/{idDetalle}/nota-final/rectificar` | Registra una corrección autorizada del valor final | `calificaciones:rectificar` |

Una solicitud de rectificación usa `{"nuevoValor":7.00,"motivo":"Corrección autorizada de evaluación"}`. No acepta autor ni autorizador del cliente: se obtienen del contrato de identidad. Swagger/OpenAPI describe permisos, entrada y códigos HTTP.

## Reglas y transacciones

- El cierre bloquea primero la fila del grupo, luego consulta las matrículas, finales y configuración activa. Requiere al menos un detalle de matrícula y que cada final tenga valor, estado `publicada`, configuración vigente y coincida con el cálculo actual. El acta conserva el identificador de la configuración usada. Un cierre duplicado o una final pendiente/desactualizada responde conflicto.
- El acta cerrada no se reabre. El registro/cambio ordinario de calificaciones y de configuración sigue rechazado.
- La rectificación requiere permiso específico, valor dentro de la escala histórica aplicable y motivo no vacío de hasta 500 caracteres. La misma transacción guarda valor anterior/nuevo, motivo, fecha UTC, usuario y auditoría.
- Rectificar un componente lo deja en `registrada_no_publicada` e invalida la final asociada. Para una final, el nuevo valor se acepta solo si coincide con el cálculo ponderado vigente; queda sin publicar.
- Tras una rectificación posterior al cierre, se permite publicar el componente rectificado y recalcular/publicar la final afectada. El cierre permanece registrado. La excepción se basa en el historial de rectificación posterior al cierre; no habilita cambios ordinarios a otros componentes.
- Los bloqueos por grupo serializan cierre, registro, rectificación, cálculo y publicación. Una falla de auditoría participa de la transacción y marca rollback.
- La SRS consolidada no describe aprobación en dos pasos: la implementación registra al usuario autenticado y autorizado como autor y autorizador. Si la rúbrica exige solicitante y aprobador distintos, debe definirse ese flujo antes de la integración productiva; el cliente no puede asignar esas identidades.

## Validación y dependencias

`CalificacionControllerIntegrationTest` verifica el cierre exitoso, rechazos por ausencia/desactualización/cierre duplicado, bloqueos tras cierre, permisos, validación de motivo/escala, historial, invalidación, recálculo y rollback ante fallo de auditoría en PostgreSQL de pruebas. Los sustitutos de seguridad/auditoría existen solo en tests.

La aplicación aún requiere los adaptadores productivos de `SeguridadContract` y `AuditoriaContract`, responsabilidad del módulo de Pedro. En ausencia de estos contratos, las operaciones protegidas responden 503. RF-24 no agrega endpoints para reabrir actas, ni modifica V1–V4. La última ejecución de Maven `clean verify` finalizó con 72 pruebas, 0 fallos, 0 errores y 0 omitidas.
