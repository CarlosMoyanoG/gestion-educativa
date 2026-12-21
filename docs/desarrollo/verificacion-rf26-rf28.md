# Evidencia de verificación RF-26 a RF-28

> Registro histórico de la verificación de esa intervención; para el estado vigente y evidencia posterior, consulta `docs/entrega/matriz-trazabilidad.md`.


Fecha: 2026-12-15. Entorno: Java 21, PostgreSQL 16.16 en `gestion_educativa_test`; Flyway validó cuatro migraciones y reportó esquema V4 actualizado.

| Verificación | Resultado |
|---|---|
| Estado previo de la rama de trabajo | Limpio antes de esta intervención; no se ejecutó ninguna operación de escritura Git. |
| Suite previa | 72 pruebas, 0 fallos, 0 errores, 0 omitidas. |
| `ConsultaAcademicaIntegrationTest` | 2 pruebas PostgreSQL; incluye CP-06 y CP-07. |
| `clean verify` | BUILD SUCCESS; 74 pruebas, 0 fallos, 0 errores, 0 omitidas. |
| Migraciones | Flyway validó V1–V4; ninguna migración nueva o editada. |

CP-06 comprueba asignaturas/componentes no calificados, estado no publicado con valor nulo, cero y valor publicado, final invalidada con registro de rectificación y conservación de todas las matrículas. CP-07 verifica autenticación ausente/inválida, campos omitidos, permiso denegado, estudiante/período inexistentes y lista vacía; inspecciona registros persistidos para HTTP 200/400/401/403/404.

La integración productiva de los contratos de consumidores externos, personas y períodos sigue pendiente; en ausencia de adaptador el endpoint informa indisponibilidad controlada `503`. Los sustitutos usados para esos contratos se declaran solo en pruebas.
