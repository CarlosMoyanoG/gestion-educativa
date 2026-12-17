# Asignación de responsabilidades

La asignación funcional coincide con el plan de desarrollo T02.03 y la distribución confirmada. Los cuatro Issues principales son #1 (Pedro), #2 (Carlos), #4 (Juan) y #5 (Mateo); sus secciones RF del [backlog](backlog.md) son alcance y criterios, no Issues adicionales. RF-05 tiene avance parcial; los RF restantes siguen pendientes de implementación funcional.

| Integrante | Responsabilidades según el plan | RF asignados | Rama | Issue principal | Estado |
|---|---|---|---|---:|---|
| Pedro José González | Seguridad, auditoría, matrícula y concurrencia | RF-01, RF-02, RF-18, RF-19, RF-20 | `feature/pedro` | #1 | Pendientes |
| Carlos Moyano | Evaluación, calificaciones, actas, API académica y contabilidad | RF-05, RF-22, RF-23, RF-24, RF-26, RF-27, RF-28, RF-29, RF-30 | `feature/carlos` | #2 | RF-05/22/23/24 implementados parcialmente; RF-26/27/28 implementados localmente con integración de seguridad/personas/períodos pendiente; RF-29/30 implementados localmente con integración productiva de seguridad/auditoría/cuentas activas/comprobantes pendiente |
| Juan Rodríguez | Períodos, personas, oferta académica, horarios | RF-04, RF-06, RF-07, RF-08, RF-09, RF-10, RF-11, RF-12, RF-13, RF-14, RF-15, RF-16, RF-33 | `feature/juan` | #4 | Pendientes |
| Mateo Orellana | Plan de cuentas, rubros, comprobantes, certificados y reportes | RF-03, RF-17, RF-21, RF-25, RF-31, RF-32, RF-34 | `feature/mateo` | #5 | Pendientes |

El plan asigna a Juan el reporte de horarios y a Mateo Libro Diario, récord y resumen de comprobantes; así quedan distribuidos RF-31 a RF-34. Mateo implementa comprobantes (RF-21); Carlos mantiene la coordinación transaccional de caja y contabilidad (RF-29/30). Los requisitos no funcionales y casos de aceptación tienen responsables principales en `docs/pruebas/matriz-rnf.md` y `docs/pruebas/matriz-aceptacion.md`.

El plan de siete días y el manual Git/GitHub originales se conservan como DOCX. Su flujo de trabajo se resume en `cronograma.md` y `guia-git.md`; Issues, ramas, PR y contribuciones deberán reflejar trabajo real de cada integrante. Este documento no atribuye participación ni revisión humana.
