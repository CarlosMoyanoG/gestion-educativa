# Tesorería certificación y reportes

La contribución de Mateo Orellana cubre RF-03, RF-17, RF-21, RF-25, RF-31, RF-32 y RF-34. Las rutas están disponibles bajo `/api/v1` y se describen en Swagger.

## Tesorería

| Método y ruta | Uso |
|---|---|
| GET /cuentas-contables | Listar cuentas |
| GET /cuentas-contables/{id} | Consultar una cuenta |
| POST /cuentas-contables | Crear una cuenta con código único |
| PUT /cuentas-contables/{id} | Actualizar nombre y estado conservando el código |
| GET /rubros?idPeriodo=1 | Listar rubros del período |
| GET /rubros/{id} | Consultar un rubro |
| POST /rubros | Crear un rubro con cuenta activa y vigencia dentro del período |

Ejemplo de cuenta

```json
{"codigo":"1101","nombre":"Caja","activa":true}
```

Ejemplo de rubro

```json
{"idPeriodo":1,"idCuenta":1,"codigo":"MAT","concepto":"Matrícula","importe":25.00,"vigenciaInicio":"2026-01-01","vigenciaFin":"2026-06-30"}
```

Los identificadores deben existir en la base local. `CuentasActivasContract` y `RubrosConsultaContract` permiten a otros módulos consultar cuentas activas y rubros vigentes. La vigencia incluye ambas fechas.

La emisión de comprobantes es interna mediante `EmisionComprobanteContract`. Carlos debe invocarla dentro de la transacción de caja, después de guardar un ingreso. El servicio verifica el total y las líneas y exige una transacción existente. El coordinador financiero conserva la responsabilidad del balance, la idempotencia y el rollback integral.

## Certificados

`POST /certificados` recibe `{"idEstudiante":"E001","idPeriodo":1}`. Se consultan matrículas confirmadas y notas publicadas mediante los contratos de Pedro y Carlos. La migración V5 añade el detalle histórico de las notas incluidas al emitir. `GET /certificados/{id}` y `GET /certificados/verificacion/{codigo}` recuperan esa copia.

## Reportes

| Ruta | Filtros |
|---|---|
| GET /reportes/libro-diario | inicio, fin |
| GET /reportes/record-academico | idEstudiante, idPeriodos |
| GET /reportes/comprobantes | inicio, fin |

Las fechas usan formato YYYY-MM-DD e incluyen el día final en UTC. `pagina` empieza en cero y `tamano` admite de 1 a 200. Para varios períodos se puede repetir `idPeriodos`. El resumen incluye totales por estado del rango completo. El récord conserva las asignaturas matriculadas y deja en `null` las notas sin publicar.

Añada `/pdf` a cualquiera de las tres rutas para descargar todas las páginas del filtro. El PDF incluye filtros y numeración. El horario corresponde a Juan.

## Integración y pruebas

La auditoría de escrituras requiere `AuditoriaContract` de Pedro. Certificados y récord requieren `NotasPublicadasContract` y `MatriculasConfirmadasContract`. Mientras esos servicios no estén disponibles, las operaciones correspondientes responden 503. La emisión de comprobantes depende del coordinador financiero de Carlos.

Para comprobar la integración se usa PostgreSQL de pruebas según el README y `.\mvnw.cmd --batch-mode --no-transfer-progress clean verify`. Las pruebas de integración usan una implementación de auditoría exclusiva de pruebas y revierten sus datos.

El 19 de diciembre de 2026, `clean verify` terminó correctamente con PostgreSQL 16.16 y Java 25.0.4, compilando para Java 21. Se ejecutaron 35 pruebas sin fallos ni omisiones. SpringDoc emitió advertencias de conversión de esquemas durante la consulta de OpenAPI, aunque la prueba HTTP respondió 200. Queda pendiente comprobar la integración con los contratos reales de los compañeros.

## Evidencia de ejecución

Las capturas corresponden a Swagger con una base PostgreSQL local aislada y datos sintéticos del script `scripts/demo/cargar-datos-demo.sql`.

![Operaciones de tesorería en Swagger](../evidencias/mateo/swagger-cuentas.jpg)

![Consulta del resumen de comprobantes con datos de prueba](../evidencias/mateo/resumen-comprobantes.jpg)
