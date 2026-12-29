# Integración final T02.04

Fecha de verificación: 2026-12-28. Rama de integración: `integration/t02-04-final`, basada en la punta de `origin/main` observada al iniciar esta integración.

## Ramas integradas

- PR #8, `origin/feature/juan-periodos`; su árbol ya coincidía con los cambios de oferta académica presentes en la base actual. Su integración local no produjo conflictos.
- PR #11, `origin/test/pedro-seguridad-matricula`.
- PR #12, `origin/test/mateo-tesoreria-reportes`.
- PR #13, `origin/test/carlos-calificaciones-contabilidad`.

Los merges locales preservan los commits de cada rama. No se integraron Pull Requests desde la interfaz de GitHub.

## Verificación completa

`.\mvnw.cmd --batch-mode --no-transfer-progress clean verify` terminó con BUILD SUCCESS: 389 pruebas, 0 fallos, 0 errores y 0 omitidas. PostgreSQL de pruebas quedó saludable; Flyway validó cinco migraciones y la base reportó esquema V5.

JaCoCo 0.8.13 reportó:

| Medida | Cubiertos | Total | Cobertura |
|---|---:|---:|---:|
| Métodos | 992 | 1181 | 84.00 % |
| Líneas | 2911 | 3179 | 91.57 % |
| Ramas | 985 | 1358 | 72.53 % |
| Instrucciones | 16056 | 17767 | 90.37 % |

La cobertura global de métodos supera el objetivo de 60 %. Cobertura de métodos por paquete: calificaciones 79.18 %, contabilidad 68.69 %, seguridad 100 %, matrícula 100 %, personas 100 %, oferta académica 87.50 %, tesorería 72.90 %, certificación 78.95 % y reportes 66.67 %.

El script selectivo de Mateo ejecutó 35 pruebas sin fallos y midió 126/190 métodos (66.32 %) en tesorería, certificación y reportes. Se corrigió el script para usar una sola activación JaCoCo: el `pom.xml` ya activa 0.8.13 y la invocación anterior de 0.8.14 cargaba dos agentes y fallaba con `LinkageError`.

## PR #8

La ejecución histórica de `CI / verify` falló en Maven Verify. La API pública de GitHub devolvió 403 al solicitar los logs, por lo que no fue posible inspeccionar el mensaje concreto de aquella ejecución. El árbol integrado, con la punta actual de `main` y las cuatro ramas, completó `clean verify` satisfactoriamente; el fallo no se reprodujo en la integración final.

## Alcance del cambio

Las contribuciones de T02.04 añaden pruebas, JaCoCo y documentación. No se modificaron clases de producción ni migraciones SQL durante esta integración. `git diff --check` se ejecutó antes del commit final.
