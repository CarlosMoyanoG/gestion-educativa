# Informe de verificación técnica

> Registro histórico de la verificación de esa intervención; para el estado vigente y evidencia posterior, consulta `docs/entrega/matriz-trazabilidad.md`.


Ejecución local: 13 de diciembre de 2026 (America/Bogota). No se ejecutaron operaciones Git/GitHub ni CI remota.

| Verificación | Resultado real | Evidencia |
|---|---|---|
| Docker Compose | OK | `docker compose config --quiet`; PostgreSQL 16.16 de desarrollo y test healthy en 5433/5434, loopback y volúmenes separados. |
| Conexión PostgreSQL | OK | Backend se inició con DB de desarrollo y health devolvió `UP` / `CONNECTED`; el contexto test también conectó a su propia DB. |
| Migraciones | OK | Dev y test registran V1–V4 exitosas. Checksum V1=66487456, V2=-198785892 y V3=-1970550855 coincide en ambas; V1/V2 no se editaron. |
| Hibernate | OK | `ddl-auto=validate` pasó en ambos arranques. 35 entidades JPA verificadas contra esquema. |
| Compilación y pruebas | OK | `./mvnw.cmd --batch-mode --no-transfer-progress clean verify`: 19 pruebas, 0 fallos, 0 errores, 0 omitidas. |
| Constructores externos | OK | Prueba del paquete `common.contract` instancia las 35 entidades y las dos claves compuestas desde fuera de `model`. |
| V3: evaluación | OK | Pruebas PostgreSQL rechazan segunda configuración activa para grupo y escala con un solo límite; FK de versión aplicada y validada por Hibernate. |
| HTTP | OK | Pruebas HTTP: ruta inexistente 404 y método no permitido 405; pruebas del manejador: JSON malformado/parámetro omitido 400 y error inesperado 500 sin detalle interno. |
| Health | OK | HTTP 200, estado UP y base conectada. |
| Swagger / OpenAPI | OK | `/swagger-ui.html` redirige a UI; prueba con redirección completada HTTP 200. `/v3/api-docs` HTTP 200, OpenAPI 3.1.0. |
| Carga demo | OK | Script se ejecutó dos veces en `gestion_educativa_test`; una estudiante demo, un UUID financiero, dos líneas de asiento y diferencia débito-crédito 0,00. |
| `mvnw` | OK | Bytes del wrapper sin finales CRLF; `.gitattributes` declara LF. CI ejecuta `bash ./mvnw`. |
| Perfil test | OK | `application-test.properties` consume solo `TEST_DB_URL`, `TEST_DB_USER`, `TEST_DB_PASSWORD`; suite conectó a puerto 5434, no a DB de desarrollo. |
| GitHub Actions | Revisado | `checkout@v7` y `setup-java@v6` son tags disponibles; workflow no se ejecutó remotamente. |

## Estado al terminar

El backend se verificó con Java 21/Spring Boot 4.1.3 y V4 aplicada en desarrollo y test; la evidencia de esta sección corresponde a la ejecución del 13 de diciembre de 2026. En esa ejecución respondía health/OpenAPI. El proceso iniciado para verificar desarrollo fue detenido; no escucha en 8080 ni 18080. Las dos bases y sus volúmenes permanecen activos y conservados. La base test conserva los datos sintéticos demo por elección explícita del entorno de test.

## Alcance pendiente

Los RF, flujos de autenticación definitiva, servicios de negocio, TLS productivo, pruebas de carga RNF-03, respaldo/restauración RNF-04 y generación PDF no se implementaron ni se declaran aceptados. No se ejecutó CI remota. Las fuentes PDF T02.01/T02.02 no estaban disponibles; no se afirman revisadas.

## Verificación RF-05 — 14 de diciembre de 2026

La rama compila. Las veinte pruebas unitarias RF-05 pasan con repositorios y acceso simulados; la ejecución seleccionada de las suites sin PostgreSQL dio 32 pruebas, 0 fallos y 0 errores. `clean verify` descubrió 39 pruebas: 0 fallos y 7 errores al iniciar el contexto de integración, porque `localhost:5434` rechazó la conexión. `docker compose --profile test up -d postgres-test` no pudo iniciar: el daemon Docker Desktop no está activo. No se afirma verificación HTTP, persistencia PostgreSQL, rollback real ni concurrencia para esta intervención. El esquema actual continúa en V4; no se editaron migraciones.
