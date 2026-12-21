# Sistema de Gestión Educativa

Backend académico de la T02.03 para la Universidad Politécnica Salesiana. Proporciona una API REST en una arquitectura de monolito modular para apoyar los procesos de una institución educativa.

## Información académica

- Universidad Politécnica Salesiana, Carrera de Computación.
- Asignatura: Ingeniería de Software; grupo 11; tarea T02.03.
- Integrantes: Pedro José González, Carlos Moyano, Juan Rodríguez y Mateo Orellana.

## Tecnologías y arquitectura

Java 21, Spring Boot 4.1.3, Maven Wrapper, PostgreSQL 16, Spring Data JPA, Flyway, Docker Compose, Swagger/OpenAPI, JUnit, Mockito y GitHub Actions.

El backend es un monolito modular organizado por responsabilidad. Cada módulo separa `controller` (HTTP), `service` (reglas y transacciones), `repository` (persistencia), `model` (entidades) y `dto` (contratos de entrada y salida). Los módulos comparten interfaces en `common.contract`; los controladores no exponen entidades JPA.

## Requisitos

- Git.
- JDK 21.
- Docker Desktop con Docker Compose.

Maven y PostgreSQL se ejecutan mediante Maven Wrapper y Docker Compose, respectivamente; no es necesario instalarlos aparte.

## Clonar

```bash
git clone https://github.com/CarlosMoyanoG/gestion-educativa.git
cd gestion-educativa
```

## Configurar y ejecutar

Inicia la base de desarrollo (PostgreSQL escucha en `localhost:5433`):

```bash
docker compose up -d postgres
```

La aplicación lee `DB_URL`, `DB_USER` y `DB_PASSWORD`. Compose puede leer un `.env` local para interpolar variables de contenedor, pero Maven/Spring Boot no carga `.env` automáticamente.

PowerShell:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5433/gestion_educativa'
$env:DB_USER = 'gestion_user'
$env:DB_PASSWORD = 'gestion_dev_password'
.\mvnw.cmd spring-boot:run
```

Linux y macOS:

```bash
export DB_URL='jdbc:postgresql://localhost:5433/gestion_educativa'
export DB_USER='gestion_user'
export DB_PASSWORD='gestion_dev_password'
bash ./mvnw spring-boot:run
```

Los valores mostrados son los predeterminados locales de Compose, no credenciales de producción. Para cambiarlos, configura `.env` a partir de `.env.example`; no publiques secretos.

Flyway administra el esquema y las migraciones locales vigentes son V1–V5. Hibernate valida el esquema (`ddl-auto=validate`), sin actualizarlo automáticamente. Para bases vacías, Flyway aplica las cinco migraciones al arrancar. V5 añade el detalle de los certificados.

## Ejecutar pruebas

La base de pruebas es independiente y escucha en `localhost:5434`. Iníciala sin borrar volúmenes:

```bash
docker compose --profile test up -d postgres-test
```

Después ejecuta la verificación completa:

```powershell
.\mvnw.cmd --batch-mode --no-transfer-progress clean verify
```

```bash
bash ./mvnw --batch-mode --no-transfer-progress clean verify
```

El perfil `test` utiliza `TEST_DB_URL`, `TEST_DB_USER` y `TEST_DB_PASSWORD` (predeterminados: `jdbc:postgresql://localhost:5434/gestion_educativa_test`, `gestion_test_user` y `gestion_test_password`). Mantén estas variables separadas de `DB_*` para no dirigir pruebas a desarrollo. El pipeline de GitHub Actions ejecuta la verificación con su propio PostgreSQL.

## API

- Health: <http://localhost:8080/api/v1/health>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI: <http://localhost:8080/v3/api-docs>

RF-05 expone endpoints de configuración versionada; RF-22 y RF-23 agregan registro, consulta, publicación y cálculo de calificaciones; RF-24 permite consultar/cerrar actas y rectificar notas de forma autorizada y trazable. RF-26 a RF-28 incluyen `GET /api/v1/consultas-academicas/calificaciones?cedula={cedula}&periodo={codigo}`, DTO con estado y valor visible, y registro persistente de resultados HTTP. RF-29/30 tienen implementación local de registro/consulta de caja y asiento balanceado en `POST /api/v1/transacciones-caja` y `GET /api/v1/transacciones-caja/{idTransaccion}`. La confirmación exige mapeo contable y adaptadores productivos de seguridad, auditoría, cuentas activas y comprobantes; mientras falten, responde 503 controlado. Los adaptadores de contrato usados en las pruebas son exclusivos de test. Consulta [RF-22/RF-23](docs/funcionalidad/RF-22-RF-23-calificaciones.md), [RF-24](docs/funcionalidad/RF-24-actas-rectificaciones.md), [RF-26/RF-27/RF-28](docs/funcionalidad/RF-26-RF-27-RF-28-api-academica.md) y [RF-29/RF-30](docs/funcionalidad/RF-29-RF-30-diario-caja.md) para contratos y limitaciones.

## Responsables y seguimiento

| Integrante | Módulos / alcance asignado | Rama | Issue |
|---|---|---|---:|
| Pedro José González | Seguridad, auditoría y matrícula | `feature/pedro` | #1 |
| Carlos Moyano | Calificaciones, API académica y contabilidad | `feature/carlos` | #2 |
| Juan Rodríguez | Personas, períodos y oferta académica | `feature/juan` | #4 |
| Mateo Orellana | Tesorería, certificados y reportes | `feature/mateo` | #5 |

Los cambios se integran mediante Pull Requests hacia `main`; GitHub Actions es el mecanismo de verificación. La revisión entre compañeros es recomendada y no requiere una aprobación obligatoria. Los alcances asignados se detallan en [distribución de tareas](docs/desarrollo/distribucion-tareas.md) y [backlog](docs/desarrollo/backlog.md).

## Documentación

- [Requerimientos SRS](docs/requerimientos/SRS-consolidada.md)
- [Diseño SDD](docs/diseno/SDD-consolidada.md)
- [Modelo relacional](docs/base-datos/modelo-relacional.md) · [gestión de migraciones](docs/base-datos/gestion-migraciones.md)
- [Contratos entre módulos](docs/contratos/contratos-entre-modulos.md)
- [Distribución y backlog](docs/desarrollo/distribucion-tareas.md) · [guía de inicio](docs/desarrollo/guia-inicio.md) · [manual Git](docs/desarrollo/guia-git.md)
- [Estrategia de pruebas](docs/pruebas/estrategia-pruebas.md) · [matriz de aceptación](docs/pruebas/matriz-aceptacion.md)
- [Uso de IA](docs/ia/README.md)

Consulta [docs/](docs/README.md) para SRS, SDD, modelo, contratos, casos de prueba, planificación y declaraciones de IA. Para ramas, Issues, revisiones, PR y commits, sigue [docs/desarrollo/guia-git.md](docs/desarrollo/guia-git.md).

Detén contenedores sin borrar sus datos con `docker compose stop postgres` y `docker compose --profile test stop postgres-test`.
