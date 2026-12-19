# Declaración de uso de IA de Mateo Orellana

- Herramienta utilizada Codex, modelo GPT-6 según el entorno.
- Fecha 2026-12-19.
- Área Tesorería, certificación y reportes.
- Integrante Mateo Orellana.

## Prompt del usuario

~~~text
Necesito que realices mi parte de la siguiente actividad. yo soy Mateo, ahi te paso los documentos y que parte me toco hacer. Te paso algunas indicaciones, y ademas estoy haciendo esto en una carpeta del escritorio llamada Deber grupal
Repositorio:\
https\://github.com/CarlosMoyanoG/gestion-educativa\
\
\*1. Herramientas necesarias\*\
\- Java 21.\
\- Git.\
\- Docker Desktop.\
\- VS Code o IntelliJ IDEA.\
\
No necesitan instalar Maven ni PostgreSQL por separado.\
\
\*2. Clonar el proyecto\*\
\
powershell\
git clone https\://github.com/CarlosMoyanoG/gestion-educativa.git\
cd gestion-educativa\
\
\
\*3. Crear su propia rama\*\
\
Pedro:\
git switch -c feature/pedro\
git push -u origin feature/pedro\
\
\
Juan:\
git switch -c feature/juan\
git push -u origin feature/juan\
\
\
Mateo:\
git switch -c feature/mateo\
git push -u origin feature/mateo\
\
\
*4. Ejecutar el proyecto*\
\
Con Docker Desktop abierto:\
\
powershell\
docker compose up -d\
.\mvnw\.cmd spring-boot:run\
\
\
Swagger:\
http\://localhost:8080/swagger-ui.html\
\
*5. Responsabilidades*\
\
\- Pedro: Issue #1 — Seguridad y matrículas.\
\- Carlos: Issue #2 — Calificaciones, API y contabilidad.\
\- Juan: Issue #4 — Personas, períodos y oferta académica.\
\- Mateo: Issue #5 — Tesorería, certificados y reportes.\
\
Revisen el README y la carpeta docs antes de programar.\
\
*6. Reglas obligatorias*\
\
\- Trabajar únicamente en su propia rama.\
\- Realizar sus propios commits.\
\- No modificar directamente main.\
\- No modificar módulos de otros compañeros sin coordinación.\
\- No modificar las migraciones V1–V4.\
\- Integrar avances mediante Pull Requests.\
\- Documentar los endpoints en Swagger.\
\- Registrar el uso de IA en su carpeta individual dentro de docs/ia.\
\
La base está preparada. Ya podemos comenzar a desarrollar.
~~~

El contexto incluyó los dos documentos Word adjuntos y la documentación del repositorio.

## Respuesta obtenida

Codex generó los archivos Java de `tesoreria`, `certificacion` y `reportes`, las pruebas correspondientes y la migración V5. El código completo de la respuesta está incorporado en esos archivos. Un fragmento real de `CuentaService.java` es el siguiente.

```java
public boolean estaActiva(Integer id) { return id!=null && cuentas.findById(id).map(CuentaContable::getActiva).orElse(false); }
```

## Revisión crítica asistida

El controlador delega en servicios y los repositorios concentran la persistencia. Las solicitudes validan campos y los servicios comprueban duplicados, vigencias, cuentas y totales. Se añadió una copia persistente de las notas publicadas para conservar el contenido del certificado. La emisión de comprobantes exige una transacción existente. Las escrituras dependen del contrato de auditoría y la certificación de los contratos académicos. Falta la revisión humana del integrante y la integración con los módulos de sus compañeros.

## Verificación

Se ejecutó `clean verify` con PostgreSQL 16. Las pruebas de integración usan una implementación de auditoría exclusiva de pruebas. Consultar los resultados en la sección de verificación de la guía de Mateo.

Revisión humana pendiente. Mateo debe revisar el código y registrar aquí sus observaciones y correcciones reales antes de entregar la tarea.
