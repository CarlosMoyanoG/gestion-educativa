# Uso de IA — Integración final (Carlos)

- **Herramienta:** Codex; modelo/versión exacta no se expone en esta sesión.
- **Fecha:** 2026-12-20.
- **Área:** integración, depuración, contratos, pruebas, auditoría y documentación T02.03.
- **Prompt original íntegro:** `prompt-integracion-final-original.txt`.
- **Instrucción de continuación íntegra:** `prompt-continuacion-integracion-2026-12-20.txt`.

## Respuesta obtenida

El trabajo local integró Pedro, Juan y Mateo; corrigió la incompatibilidad de pruebas Spring Boot 4, el BOM UTF-8, repositorio JPA duplicado y adaptadores de contrato faltantes para personas y notas publicadas. Se añadió `PersonasConsultaService` y prueba de contrato; la matriz enumera las brechas que aún impiden aceptar todos los requisitos. No se archivó una transcripción literal completa de cada respuesta y llamada de herramienta; el resumen de resultados no sustituye una transcripción exacta.

## Fragmento de código

```java
public Optional<EstudianteRef> buscarEstudiantePorCedula(String cedula) {
    if (cedula == null || cedula.isBlank()) return Optional.empty();
    return estudiantes.findByCedula(cedula.trim()).map(PersonasConsultaService::referencia);
}
```

Archivo: `src/main/java/ec/edu/ups/gestioneducativa/personas/service/PersonasConsultaService.java`.

## Revisión crítica personal de Carlos (máximo 100 palabras)

**Pendiente de revisión y redacción por Carlos. No se atribuye una revisión humana.**

## Validaciones, errores y correcciones

- `docker compose config`: configuración válida.
- `mvnw --batch-mode --no-transfer-progress clean verify`: 295 pruebas, 0 fallos, 0 errores, 0 omitidas.
- Backend empaquetado arrancó contra PostgreSQL de pruebas; health, Swagger UI y OpenAPI respondieron HTTP 200.
- Se corrigieron imports/test starters Spring Boot 4, BOM en fuentes de Juan, nombre duplicado de `AsignacionDocenteRepository`, beans Mockito que reemplazaban servicios productivos, colisión de nombres de periodo/matrícula en datos de prueba, y contratos productivos de personas/notas.
- Revisor humano: no registrado para esta intervención.
