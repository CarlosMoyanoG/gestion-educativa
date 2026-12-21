# Auditoría de rúbrica T02.03

Estimación de preparación al 20-12-2026, no es una calificación docente. La escala oficial distingue 0, 0.3, 0.6 y 1 punto por criterio.

| Criterio oficial | Evidencia comprobada | Estimación | Límite que impide estimar nivel alto |
|---|---|---:|---|
| Repositorio correctamente documentado | README de clonación/configuración/ejecución/pruebas; SRS, SDD, backlog, matriz funcional, guía Git y base Flyway V5. | 0.6/1 | Revisión humana de la consistencia final y de los datos de integrantes/Issues aún requerida. |
| Participación grupal trazable | Historial conserva merges de `feature/carlos`, `feature/pedro`, `feature/juan-periodos`, `feature/mateo` y autores originales. | 0.6/1 | PR/checks actuales no fueron accesibles; falta revisar los registros personales de IA y validar atribución con integrantes. |
| Servicios funcionales y documentados en Swagger | Arranque Spring Boot, health, Swagger y OpenAPI responden 200; se observaron 60+ rutas; 295 pruebas pasan. | 0.6/1 | Matriz conserva todos los RF como parciales; falta recorrido conjunto completo y revisión visual de PDFs. |
| Uso responsable/revisión crítica de IA | Plantillas individuales, registros disponibles, prompt íntegro original de integración y código local identificable. | 0.3/1 | Revisión crítica personal de Carlos y revisiones faltantes de otros integrantes aún no están verificadas; por eso no se genera PDF definitivo. |

Estimación aritmética: 2.1/4.0. No sustituye la interpretación ni la calificación del docente. El nivel de IA es especialmente sensible a que Carlos complete su revisión personal de hasta 100 palabras y confirme el registro de prompts/respuestas.

## Verificaciones y consultas pendientes

- Repetir el estado/checks y la alerta GitGuardian en GitHub. La conexión de la aplicación a GitHub no estuvo disponible en esta sesión; el estado conocido de PR #7/#8 se reprodujo localmente con `clean verify`.
- Revisar en Word el documento individual, completar datos personales exactos y la revisión crítica de Carlos; exportar PDF solamente después.
- Ejecutar una demostración de extremo a extremo con cuenta/consumidor autorizado de prueba y revisar visualmente cada PDF.
