# Matriz de verificación de requisitos no funcionales

Los objetivos siguen pendientes hasta que exista evidencia medible. Los responsables indicados son principales; los demás módulos aportan pruebas de sus flujos.

| ID | Responsable principal | Evidencia requerida | Estado |
|---|---|---|---|
| RNF-01 | Pedro | Pruebas de acceso/roles, expiración a 15 min e integración API con Carlos. | Pendiente |
| RNF-02 | Pedro | Registros de actor, fecha, operación y recurso dentro de cada transacción. | Pendiente |
| RNF-03 | Juan | Prueba reproducible: 1.000 consultas, 100 concurrentes, 10.000 estudiantes; demostrar p95 ≤3 s. | Pendiente, sin mediciones |
| RNF-04 | Carlos | Respaldo diario, restauración aislada, evidencia de RPO 24 h/RTO 8 h y calendario trimestral. | Pendiente |
| RNF-05 | Pedro | TLS para credenciales/datos personales y verificación de hash con sal; Carlos integra consumidor externo. | Pendiente |
| RNF-06 | Pedro | Pruebas de autorización con identidad propia y ajena para datos personales/notas. | Pendiente |
| RNF-07 | Pedro | Contrato ProblemDetail común; cada módulo prueba errores de sus campos y ausencia de persistencia inválida. | Pendiente |
| RNF-08 | Mateo | PDF de Libro Diario, récord, horario (Juan apoya) y comprobantes con fecha/filtros/paginación. | Pendiente |

La restauración trimestral es una actividad futura; no se afirma que haya ocurrido durante esta preparación.
