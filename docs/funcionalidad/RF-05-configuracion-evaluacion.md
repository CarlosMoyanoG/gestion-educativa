# RF-05: configuración versionada de evaluación y parámetros

## Estado y alcance

Se implementó el flujo de persistencia, validación y consulta. La integración sigue **parcial**: en esta rama no hay beans de producción para `SeguridadContract` ni `AuditoriaContract`, así que las rutas responden 503 hasta integrar esos módulos. La verificación de persistencia PostgreSQL y de concurrencia queda pendiente porque Docker no está disponible en el entorno de esta intervención. No se cambió el esquema ni las migraciones V1–V4.

`configuracion_evaluacion` es la fuente de escalas, componentes y versión. Una creación nueva conserva las versiones anteriores, las desactiva y activa una versión nueva en la misma transacción. La fila de grupo se bloquea con `PESSIMISTIC_WRITE`; la desactivación se vacía antes de guardar la nueva configuración por el índice único parcial. Los campos de escala y versión duplicados en `grupo` se sincronizan en esa transacción.

## Configuraciones de grupo

Base: `/api/v1/grupos/{idGrupo}/configuraciones-evaluacion`.

| Método y ruta | Función | Respuestas esperadas |
|---|---|---|
| `POST /api/v1/grupos/{idGrupo}/configuraciones-evaluacion` | Crea la siguiente versión y sus componentes | 201, 400, 401, 403, 404, 409, 422, 503 |
| `GET /api/v1/grupos/{idGrupo}/configuraciones-evaluacion/activa` | Consulta la configuración activa | 200, 401, 403, 404, 503 |
| `GET /api/v1/grupos/{idGrupo}/configuraciones-evaluacion` | Lista el historial, más reciente primero | 200, 401, 403, 404, 503 |
| `GET /api/v1/grupos/{idGrupo}/configuraciones-evaluacion/{version}` | Consulta una versión histórica o activa | 200, 401, 403, 404, 503 |

Ejemplo de cuerpo:

```json
{
  "escalaMin": 0,
  "escalaMax": 20,
  "componentes": [
    { "nombre": "Evaluación parcial", "peso": 40 },
    { "nombre": "Evaluación final", "peso": 60 }
  ]
}
```

El DTO de respuesta contiene identificadores de grupo/configuración, versión, escala, estado activo, fecha, usuario responsable y componentes. No expone entidades JPA.

Validaciones: escala mínima menor que máxima; por lo menos un componente; nombres no vacíos y únicos sin distinguir mayúsculas; pesos entre 0 y 100 con suma exacta de 100; valores compatibles con `numeric(5,2)` sin redondeo. No se fija una escala académica. Las versiones históricas son de solo lectura. Si el acta está cerrada, o si la versión activa ya tiene calificaciones/notas finales ligadas, se rechaza el cambio con 409 mientras no exista el flujo autorizado de RF-24.

## Parámetros versionados

| Método y ruta | Función |
|---|---|
| `POST /api/v1/parametros-sistema` | Crea la siguiente versión de un ámbito y clave |
| `GET /api/v1/parametros-sistema/{ambito}/{clave}/vigente` | Devuelve la versión más reciente |
| `GET /api/v1/parametros-sistema/{ambito}/{clave}/historial` | Lista las versiones descendentes |

El cuerpo `POST` incluye `ambito`, `clave` y `valor`. La respuesta incluye identificador, versión, fecha y actor. No se definen claves, tarifas ni políticas financieras de negocio. La unicidad existente `(ambito, clave, version)` protege colisiones; un registro concurrente en conflicto responde 409.

## Seguridad, auditoría y pruebas

Las rutas exigen una identidad entregada por `SeguridadContract` y el permiso `calificaciones:configurar/consultar` o `configuracion:configurar/consultar`. El actor nunca se acepta desde el cuerpo. Las operaciones de escritura requieren `AuditoriaContract` dentro de la transacción. Falta integrar los beans reales de Pedro. Si no hay contrato, el servicio responde 503; si falta identidad, 401; si se deniega permiso, 403.

Pruebas unitarias con repositorios y acceso simulados: 20 casos RF-05 de configuración, parámetros y fallos seguros de acceso (creación, actor/auditoría, validación de escala/peso/suma/nombres/precisión, grupo inexistente, versiones previas, notas asociadas, acta cerrada, permiso, identidad, valor vigente e historial). Fueron 20/20 exitosas. Las pruebas PostgreSQL y las verificaciones HTTP de aplicación no pudieron completarse porque el daemon Docker no respondió y no se pudo conectar a `localhost:5434`. No se considera probado el guardado real ni la concurrencia hasta ejecutar `.\mvnw.cmd clean verify` con la base de pruebas activa.
