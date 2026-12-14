# Gestión Educativa — Grupo 11

Backend de la T02.03 para la Universidad Politécnica Salesiana. Monolito modular con Java 21, Spring Boot 4.1.3, PostgreSQL 16, JPA y Flyway. La aplicación expone actualmente el endpoint técnico de health; las funcionalidades de los 34 RF están pendientes de implementación.

## Requisitos previos

- Git y acceso al repositorio del grupo.
- JDK 21 (Maven Wrapper incluido; no hace falta instalar Maven).
- Docker Desktop con Docker Compose.

## Clonar el proyecto

Sustituye `TU_USUARIO` y el nombre del repositorio por la URL real que publique el equipo; el valor de ejemplo no es un enlace de clonación:

```bash
git clone https://github.com/TU_USUARIO/gestion-educativa-grupo11.git
cd gestion-educativa-grupo11
```

En PowerShell se utilizan los mismos comandos `git clone` y `cd`.

## Configurar y ejecutar

1. Inicia PostgreSQL de desarrollo:

```bash
docker compose up -d postgres
```

2. Configura la conexión de Spring Boot en el entorno del proceso. Compose puede leer `.env` para interpolar variables de Docker; Maven y Spring Boot **no** cargan ese archivo automáticamente.

PowerShell:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5433/gestion_educativa'
$env:DB_USER = 'gestion_user'
$env:DB_PASSWORD = 'gestion_dev_password'
.\mvnw.cmd spring-boot:run
```

Linux, macOS o Git Bash:

```bash
export DB_URL=jdbc:postgresql://localhost:5433/gestion_educativa
export DB_USER=gestion_user
export DB_PASSWORD=gestion_dev_password
./mvnw spring-boot:run
```

La configuración de ejemplo en Compose es solo para desarrollo local. Para cambiarla, define las variables `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` y `POSTGRES_PORT` en el entorno de Compose o en un `.env` local; no guardes secretos reales en el repositorio.

Al iniciar, Flyway aplica las migraciones pendientes. La última versión verificada de las bases locales es **V4**; Hibernate valida el esquema y no lo actualiza automáticamente.

## Probar

Inicia la base aislada de pruebas:

```bash
docker compose --profile test up -d postgres-test
```

Ejecuta la suite:

```powershell
.\mvnw.cmd --batch-mode --no-transfer-progress clean verify
```

Linux/macOS/CI:

```bash
bash ./mvnw --batch-mode --no-transfer-progress clean verify
```

El perfil de pruebas usa exclusivamente `TEST_DB_URL`, `TEST_DB_USER` y `TEST_DB_PASSWORD`, por defecto en `localhost:5434/gestion_educativa_test`. No uses las variables `DB_*` para redirigir pruebas a desarrollo. Si cambias valores por defecto, configura explícitamente las tres variables `TEST_DB_*`.

## Endpoints técnicos

- Health: [http://localhost:8080/api/v1/health](http://localhost:8080/api/v1/health)
- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## Datos sintéticos opcionales

El script de demostración es explícito y no forma parte de Flyway. Su guía está en [docs/desarrollo/guia-inicio.md](docs/desarrollo/guia-inicio.md). Ejecútalo solo contra una base local autorizada de pruebas; nunca contra producción.

## Módulos y responsables

- Pedro: seguridad, auditoría y matrícula.
- Carlos: calificaciones, actas, API académica y contabilidad.
- Juan: períodos, personas, oferta académica y horarios.
- Mateo: cuentas, rubros, comprobantes, certificación y reportes.

Las entidades, contratos y migraciones compartidas son infraestructura; no acreditan la implementación funcional de ningún RF. La distribución exacta de los 34 RF y el backlog se encuentran en [docs/desarrollo/backlog.md](docs/desarrollo/backlog.md).

## Documentación y colaboración

Consulta [docs/](docs/README.md) para SRS, SDD, modelo, contratos, casos de prueba, planificación y declaraciones de IA. Se conservan el plan de desarrollo y el manual de Git originales. Para ramas, Issues, revisiones, PR y commits, sigue [docs/desarrollo/guia-git.md](docs/desarrollo/guia-git.md) y el Manual_Git_GitHub_Grupo11.docx. Configura manualmente la URL de clonación y las reglas de protección cuando el repositorio se publique.

Detén contenedores sin borrar sus datos con `docker compose stop postgres` y `docker compose --profile test stop postgres-test`. No uses comandos que eliminen volúmenes.

