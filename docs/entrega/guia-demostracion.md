# Guía de demostración del backend integrado

## Preparación

1. Desde la raíz, inicia PostgreSQL: `docker compose up -d postgres`.
2. Configura `DB_URL`, `DB_USER` y `DB_PASSWORD` como indica el README y arranca `.\mvnw.cmd spring-boot:run`.
3. Comprueba `GET /api/v1/health`, abre `http://localhost:8080/swagger-ui.html` y revisa `http://localhost:8080/v3/api-docs`.
4. Si se desea el conjunto sintético predefinido, ejecútalo solo en una base local desechable o aislada. En PowerShell: `Get-Content -Raw scripts/demo/cargar-datos-demo.sql | docker exec -i gestion-educativa-postgres psql -U gestion_user -d gestion_educativa`.

El script crea registros de demostración deterministas, incluyendo una cuenta `demo-estudiante` inactiva y una transacción/recibo ya registrados. No contiene contraseña de acceso. Por ello no permite autenticación y no debe usarse para volver a enviar la misma transacción. No lo ejecutes contra una base compartida.

## Secuencia sugerida

1. Presenta catálogos con `POST /api/v1/periodos`, `/estudiantes`, `/docentes` y `/cuentas-contables`.
2. Crea plan, nivel, asignatura, grupo, asignación docente y sesión con las rutas `/api/v1/oferta-academica/...`; consulta después `/api/v1/oferta-academica/periodos/{idPeriodo}/oferta` y las tres variantes de `/api/v1/horarios/...`.
3. Registra un rubro con `/api/v1/rubros` y demuestra validación de selección/confirmación mediante `/api/v1/matriculas/validaciones` y `/api/v1/matriculas/confirmaciones`.
4. En una cuenta autorizada, versiona componentes/pesos, registra y publica calificaciones, calcula/publica nota final y cierra acta. Usa las rutas documentadas bajo `/api/v1/grupos/{idGrupo}` y `/api/v1/matriculas/detalles/{idDetalle}`.
5. Demuestra caja con `POST /api/v1/transacciones-caja` usando UUID nuevo, mapeo contable existente y un usuario con permiso. Para ingresos educativos incluye líneas de comprobante cuyo total coincida con el ingreso. Consulta el resultado con `GET /api/v1/transacciones-caja/{idTransaccion}`.
6. Consulta API académica con un consumidor externo activo y autorizado en `GET /api/v1/consultas-academicas/calificacionesícedula=...&periodo=...`.
7. Emite y verifica un certificado; consulta Libro Diario, récord y resumen de comprobantes, y usa las rutas `/pdf` para exportarlos.

## Acceso protegido y límites de la demostración

Las rutas protegidas usan sesión y CSRF para usuario humano. En Swagger primero se debe obtener CSRF en `/api/v1/auth/csrf`, conservar cookie/token y enviar el token en las escrituras; el acceso y permisos deben corresponder a una cuenta de demostración provisionada por el equipo. El repositorio no incluye credenciales de acceso activas ni debe fabricarlas.

La API académica externa usa la credencial del consumidor configurada en la base. Los datos demo no configuran un consumidor autorizado. Las pruebas automatizadas sí verifican este contrato con consumidores sintéticos de prueba.

La suite completa ejecutada fue `clean verify`: 295 pruebas, 0 fallos, 0 errores y 0 omitidas. No se afirma que la secuencia completa anterior haya sido ejecutada manualmente; los flujos aún sin evidencia conjunta se identifican en la matriz de trazabilidad.
