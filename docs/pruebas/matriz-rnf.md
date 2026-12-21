# Matriz de verificación de requisitos no funcionales

Los responsables y criterios se conservan; estado actual y evidencia al 20-12-2026 se reflejan aquí y en la matriz de trazabilidad.

## Requisitos no funcionales

| RNF | Responsable | Estado | Evidencia/pendiente |
|---|---|---|---|
| RNF-01 | Pedro | Parcial | `SeguridadIntegrationTest`; falta prueba cronometrada de 15 minutos. |
| RNF-02 | Pedro | Parcial | Auditoría probada en algunos módulos; revisar todas las escrituras. |
| RNF-03 | Juan | Pendiente | No hay medición 1.000/100/p95 ≤3 s. |
| RNF-04 | Carlos | Pendiente | No se observó restauración/RPO/RTO. |
| RNF-05 | Pedro | Parcial | Hash/encoder presente; TLS depende de despliegue seguro. |
| RNF-06 | Pedro | Parcial | Autorización de usuario probada; ampliar identidad propia/ajena por módulo. |
| RNF-07 | Pedro | Parcial | `GlobalExceptionHandlerTest`; cobertura por campo incompleta. |
| RNF-08 | Mateo | Parcial | Pruebas PDF/rutas OpenAPI; revisión visual de cuatro reportes pendiente. |

No se declara Completo ningún requisito: faltan al menos un flujo o evidencia de aceptación integral para cada uno.
