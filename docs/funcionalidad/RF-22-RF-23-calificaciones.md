# RF-22 y RF-23: calificaciones

Estado de la intervención inicial: parcial. La integración final incorpora contratos productivos de seguridad y auditoría; consulta la matriz para límites de aceptación.

## API

Base: `/api/v1/matriculas/detalles/{idDetalle}`. Los endpoints usan DTOs y no exponen entidades JPA. Todos requieren identidad y el permiso correspondiente por `SeguridadContract`; registrar además requiere identidad de docente con asignación vigente al grupo. Publicar requiere el permiso `calificaciones:publicar` (coordinación académica según la política de seguridad). Las operaciones de escritura requieren auditoría. Mientras los adaptadores productivos no estén conectados, las operaciones protegidas pueden responder 503.

| Método y ruta | Uso | Entrada y ejemplo | Respuestas principales |
|---|---|---|---|
| PUT `/calificaciones/{idComponente}` | Registra o actualiza una nota no publicada del componente | `{"valor":8.00}` | 200, 400, 401, 403, 404, 409, 422, 503 |
| GET `/calificaciones` | Lista componentes de la configuración activa y su estado | Sin cuerpo | 200, 401, 403, 404, 503 |
| POST `/calificaciones/{idComponente}/publicar` | Publica una calificación registrada | Sin cuerpo | 200, 401, 403, 404, 409, 503 |
| POST `/nota-final/calcular` | Calcula y guarda la nota final no publicada | Sin cuerpo | 200, 401, 403, 404, 409, 422, 503 |
| GET `/nota-final` | Consulta la nota final | Sin cuerpo | 200, 401, 403, 404, 503 |
| POST `/nota-final/publicar` | Publica una nota final vigente | Sin cuerpo | 200, 401, 403, 404, 409, 422, 503 |

Swagger/OpenAPI se encuentra en `/swagger-ui.html` y `/v3/api-docs`. Las descripciones de las operaciones documentan permisos, reglas y respuestas; ejemplo de entrada: `{"valor":8.00}`. La respuesta de componente tiene `idComponente`, `nombre`, `peso`, `idCalificacion`, `valor` y `estado`; la nota final expone `idDetalle`, `idGrupo`, `idConfiguracion`, `valor`, `estado` y `fechaCalculo`.

## Reglas

- Solo se aceptan valores dentro de la escala configurada, con precisión de hasta dos decimales compatible con `numeric(5,2)`. Cero es válido.
- El detalle de matrícula, grupo, configuración activa, componente, versión y asignación vigente deben corresponder. No se combinan calificaciones históricas con la configuración activa.
- Los estados conservan los valores `no_registrada`, `registrada_no_publicada` y `publicada`. La ausencia es `null`, nunca cero. Estudiantes solo consultan sus propias notas publicadas; los valores no publicados se ocultan.
- La nota final es `SUMA(nota × peso) / 100`, con `BigDecimal` y redondeo `HALF_UP` a dos decimales. Los pesos deben ser no negativos y sumar exactamente 100. Con 8 al 40 % y 9 al 60 %, el resultado es 8.60. Si falta un componente, la nota permanece `null` y `no_registrada`.
- Calcular no publica. La publicación comprueba de nuevo que el cálculo corresponde a las notas actuales. Una modificación ordinaria invalida la nota final dentro de la misma transacción; las notas publicadas o las actas cerradas solo admiten el procedimiento autorizado de RF-24.
- Las escrituras bloquean primero el grupo y luego el detalle de matrícula; también bloquean la fila de nota final cuando existe. Auditoría y persistencia forman parte de la transacción.

## Validación y límites

La prueba `CalificacionControllerIntegrationTest` ejercita los endpoints contra PostgreSQL de pruebas con registros sintéticos revertidos por transacción. Los adaptadores de seguridad/auditoría son mocks solo en este contexto. Ejecutar `.mvnw.cmd --batch-mode --no-transfer-progress clean verify` (o `bash ./mvnw --batch-mode --no-transfer-progress clean verify`) con el perfil `test` y PostgreSQL en el puerto 5434. La base de desarrollo no se usa para pruebas.

Los contratos productivos de seguridad y auditoria estan conectados; la cobertura pendiente se detalla en la matriz. RF-24 se documenta en `RF-24-actas-rectificaciones.md`; RF-26 en adelante y las consultas de API academica externa estan fuera de este documento. No se anadieron migraciones; la implementacion integrada valida el esquema Flyway V5. La autorizacion se aplica mediante contratos productivos.
