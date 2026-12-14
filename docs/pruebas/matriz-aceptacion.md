# Matriz de casos de aceptación

Todos los casos son pruebas funcionales futuras y permanecen pendientes. La base actual cubre solo verificaciones técnicas descritas en `docs/desarrollo/verificacion-inicial.md`.

| Caso | Criterio | Responsable principal |
|---|---|---|
| CP-01 | Rechazar IDs/cédulas duplicados dentro de cada catálogo; permitir una persona estudiante y docente. | Juan |
| CP-02 | Rechazar sesiones coincidentes de docente/espacio; aceptar sesiones consecutivas y vigencias compatibles. | Juan |
| CP-03 | Dos confirmaciones simultáneas por el último cupo: una sola exitosa; no duplicar y hacer rollback completo. | Pedro |
| CP-04 | Escala 0–10, pesos 40/60 y notas 8/9 producen 8,60; pesos incorrectos o componentes faltantes impiden calcular/publicar. | Carlos |
| CP-05 | Nota solo se publica con permiso; rectificación conserva historial e invalida final; acta cerrada bloquea cambios ordinarios. | Carlos |
| CP-06 | Consulta completa conserva todas las asignaturas/componentes; diferencia ausente, no publicada y publicada cero; solo publica valores autorizados. | Carlos |
| CP-07 | API responde 400/401/403/404/200 según RF-27, devuelve lista vacía cuando no hay matrícula y registra solicitud/resultado sin secretos. | Carlos |
| CP-08 | Ingreso/egreso produce un asiento balanceado único; fallo de mapeo hace rollback; UUID repetido no duplica; venta enlaza comprobante. | Carlos |
| CP-09 | Libro Diario, récord, horario y resumen verifican filtros, importes, totales y formato PDF. | Mateo; Juan apoya horario |

La cobertura técnica de constraints y estados HTTP no equivale a la aceptación de estos flujos funcionales.
