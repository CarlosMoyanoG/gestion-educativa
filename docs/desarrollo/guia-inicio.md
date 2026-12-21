# Guia de inicio

1. Instalar JDK 21 y Docker Desktop.
2. Opcional: copiar `.env.example` a `.env` para personalizar variables de Docker Compose; Maven y Spring Boot no cargan `.env` por sí solos.
3. Iniciar las bases: `docker compose up -d` y `docker compose --profile test up -d postgres-test`. Desarrollo usa puerto 5433; pruebas, puerto 5434.
4. Para el backend, Compose usa el `.env`; para Maven/Spring Boot asigna variables al proceso. En PowerShell: `$env:DB_URL='jdbc:postgresql://localhost:5433/gestion_educativa'; $env:DB_USER='gestion_user'; $env:DB_PASSWORD='gestion_dev_password'; .\mvnw.cmd spring-boot:run`. En CI usa `bash ./mvnw`.
5. Health: `http://localhost:8080/api/v1/health`; Swagger: `http://localhost:8080/swagger-ui.html`; OpenAPI: `http://localhost:8080/v3/api-docs`.
6. Build/pruebas: `./mvnw.cmd clean verify`; el perfil test solo lee `TEST_DB_URL`, `TEST_DB_USER`, `TEST_DB_PASSWORD` y apunta al puerto 5434 por defecto.
7. Para datos de ejemplo, confirma que `postgres-test` está activo y carga explícitamente `scripts/demo/cargar-datos-demo.sql` en una base local de prueba con `Get-Content -Raw scripts/demo/cargar-datos-demo.sql | docker compose exec -T postgres-test psql -v ON_ERROR_STOP=1 -U gestion_test_user -d gestion_educativa_test`. El usuario de ejemplo está inactivo y no tiene credencial válida. No ejecutar en producción. Cada dueño puede reutilizar los catálogos demo; Pedro prueba matrícula, Carlos evaluación/API/contabilidad, Juan oferta y Mateo rubros/comprobantes/reportes.
8. Puedes regenerar el diccionario desde el esquema de pruebas con `python scripts/generar-diccionario-datos.py`.
9. Detener servicios sin eliminar datos: `docker compose stop postgres` y `docker compose --profile test stop postgres-test`.

Las pruebas usan el perfil test y una base aislada. Cada integrante debe tener su propia base; no compartir una DB mutable. RF-05 está implementado parcialmente, pendiente de integrar seguridad/auditoría y completar pruebas PostgreSQL; los demás RF siguen pendientes.
