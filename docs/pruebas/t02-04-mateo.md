# Pruebas de Mateo para T02.04

Se ampliaron las pruebas unitarias de tesorería, certificación y reportes. Los casos comprueban vigencias, duplicados, importes, ausencia de datos y efectos de las operaciones. Las pruebas de integración existentes conservan la comprobación de la persistencia real.

## Medición reproducible

Desde la raíz del repositorio, con Java 21 o posterior compatible con el proyecto y PowerShell

```powershell
./scripts/pruebas/medir-mateo.ps1
```

El script ejecuta las pruebas unitarias seleccionadas con JaCoCo 0.8.14, genera `target/site/jacoco/index.html` y `target/site/jacoco/jacoco.xml`, y comprueba un mínimo del 60 % de métodos en los paquetes de Mateo. Requiere acceso a Maven Central en la primera ejecución. Se puede indicar `-SinConexion` si las dependencias están disponibles localmente.

El 28 de diciembre de 2026 pasaron 35 pruebas sin fallos ni omisiones. El contador de métodos del XML de JaCoCo dio los siguientes resultados, incluyendo controladores, modelos y demás clases de cada área.

| Área | Métodos cubiertos | Cobertura |
|---|---:|---:|
| Tesorería | 73 de 107 | 68,22 % |
| Certificación | 28 de 38 | 73,68 % |
| Reportes | 25 de 45 | 55,56 % |
| Total de las tres áreas | 126 de 190 | 66,32 % |

Con estas pruebas seleccionadas, el proyecto completo registró 145 de 1181 métodos, un 12,28 %. Esta cifra es parcial. La medición conjunta y el mínimo del proyecto quedan pendientes de ejecutar con las pruebas de todos los integrantes. La configuración compartida de Maven corresponde a la coordinación del equipo.

## Revisión de resultados

La primera ejecución ampliada detectó que un caso de comprobante no preparaba el ingreso de caja y fallaba antes de comprobar el importe negativo. Se corrigió la preparación del caso y la ejecución posterior pasó. La declaración del ejemplo asistido y su revisión crítica están en `docs/ia/mateo/t02-04.md`.
