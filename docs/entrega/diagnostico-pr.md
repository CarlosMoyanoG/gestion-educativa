# Diagnóstico local de PR #7 y PR #8

Los registros de checks de GitHub no pudieron consultarse desde esta sesión. El repositorio/conector no proporcionó estado verificable de Actions para PR #7 o PR #8. Se reprodujeron localmente los fallos de integración y se corrigieron antes de la suite final.

## PR #7 — contribución de Pedro

- La integración con servicios nuevos expuso contextos de prueba que registraban dobles de `SeguridadContract`, `AuditoriaContract`, `CuentasActivasContract` y `EmisionComprobanteContract` junto con beans productivos. En algunos tests el doble reemplazaba un servicio concreto; en otros la inyección quedaba ambigua.
- Se anotaron explícitamente los dobles locales `@Primary` donde el test requiere conservarlos y se sustituyeron dobles de contratos productivos por spies cuando el test debía conservar la clase productiva. Las aserciones de dominio se mantienen.
- La prueba de acceso HTTP ahora comprueba 401/403 con filtros de seguridad activos y también conserva 404/405 mediante MockMvc sin filtros. No se eliminó la comprobación del dispatcher.
- La suite final cubre autenticación, permisos, inactividad, matrícula, concurrencia, caja y auditoría dentro de 295 pruebas.

## PR #8 — contribución de Juan

- `clean verify` reprodujo errores de compilación: tres fuentes y dos tests tenían BOM UTF-8 al inicio, y los paquetes de `DataJpaTest`, `AutoConfigureTestDatabase` y `WebMvcTest` correspondían a nombres previos al split de starters de Spring Boot 4.
- Se retiró el BOM conservando UTF-8, se añadieron `spring-boot-starter-data-jpa-test` y `spring-boot-starter-webmvc-test`, y se corrigieron imports a los paquetes Boot 4.
- El contexto integrado detectó dos `AsignacionDocenteRepository` en paquetes distintos para la misma entidad. Se consolidaron consultas y métodos en el repositorio de oferta y `DocenteService` ahora lo consume, evitando el doble bean.
- Se corrigió una fixture con códigos de período/matrícula más largos que las columnas Flyway existentes. No se cambiaron V1–V4.

## Alerta de secretos

Una búsqueda local de claves privadas PEM, tokens `gh*` y claves `AKIA` no encontró patrones. El único archivo `.env*` presente es `.env.example`; no hay `.env` privado. Este chequeo no equivale a una respuesta del servicio GitGuardian ni confirma el estado remoto de una alerta. Carlos debe revisar el resultado de GitGuardian #7 desde GitHub antes de publicar y rotar credenciales si allí se identifica alguna real.

## Resultado local

`.\mvnw.cmd --batch-mode --no-transfer-progress clean verify`: 295 pruebas, 0 fallos, 0 errores y 0 omitidas. Esto valida la rama integrada local; no certifica los checks remotos históricos.
