# Declaración individual de uso de IA — Pedro José González

**T02.03 · Seguridad y Matrículas · Issue #1 · `feature/pedro`**

Codex participó en la implementación, las pruebas y la documentación. Las consultas se resumen y cada respuesta incluye extractos literales sobre un punto técnico. El signo […] indica una omisión. Las revisiones críticas son propuestas pendientes de revisión personal.

## 16 de diciembre — Seguridad y autenticación

El commit `5ba397b` incluye autenticación, usuarios, perfiles, permisos y auditoría. El integrante confirmó ocho pruebas específicas aprobadas. Falta la conversación original para documentar el uso de IA en esta jornada.

---

## 17 de diciembre — RF-18 y consumidores API

### Interacción

- **Herramienta y modelo/version, si se conoce:** Codex · gpt-6.3-astra
- **Integrante:** Pedro José González
- **Fecha de la interacción:** 2026-12-17
- **Área/archivo afectado:** T02.03 · Issue #1 · feature/pedro · RF-18 y consumidores API · d91fde8

**Consulta resumida**

Implementación de la autenticación de consumidores API y de las validaciones previas a la matrícula según RF-18. Revisión de los contratos entre módulos y ejecución de pruebas sin modificar la prueba compartida que esperaba HTTP 404.

**Respuesta obtenida (extracto literal)**

````text
**Nuevo endpoint:** `POST /api/v1/matriculas/validaciones`

Incluye validaciones de estudiante, período activo, grupos, cupos, duplicados, cruces de horarios y matrículas existentes. También incorpora autorización, protección CSRF, aislamiento por estudiante y documentación Swagger.

La validación es transaccional de solo lectura y no consume cupos.

## 2. Resultados reales de las pruebas

Ejecuté Maven con Java 21 y PostgreSQL de pruebas.

| Pruebas | Aprobadas | Fallidas |
|---|---:|---:|
| Seguridad | 10 | 0 |
| Matrícula | 5 | 0 |
| Restantes del proyecto | 18 | 1 |
| **Total** | **33** | **1** |

**Las 15 pruebas de tus módulos pasaron correctamente.**

La suite general continúa con `BUILD FAILURE` por el problema conocido en `GestionEducativaApplicationTests.java`, línea 47.

- Esperado: HTTP 404.
- Recibido: HTTP 401.

Conservé la protección de Spring Security y la prueba compartida original.
````

**Fragmento de código generado o modificado con apoyo de IA**

```text
    @Transactional(readOnly = true)
    public void validar(SeleccionRequest solicitud) {
        String estudiante = solicitud.idEstudiante();
        Integer periodo = solicitud.idPeriodo();
        personas.orElseThrow(CatalogoNoDisponible::new).buscarEstudiante(estudiante)
                .orElseThrow(() -> new ResourceNotFoundException("Estudiante no encontrado"));
        var referencia = periodos.orElseThrow(CatalogoNoDisponible::new).buscarPeriodo(periodo)
                .orElseThrow(() -> new ResourceNotFoundException("Período no encontrado"));
        if (!referencia.activo()) {
            throw new BusinessRuleException("El período está inactivo");
        }
```

- **Archivo y ubicación del fragmento:** `src/main/java/ec/edu/ups/gestioneducativa/matricula/service/SeleccionService.java`, líneas 43–53 en `d91fde8`

**Revisión crítica (máximo 100 palabras)**

Propuesta pendiente de revisión personal. La validación de solo lectura separa las reglas académicas de la reserva de cupos. Distinguir un catálogo ausente de un estudiante inexistente evita comunicar un falso 404. La disponibilidad puede cambiar después de validar. Conviene repetir la validación al confirmar y comprobar la desactivación inmediata del consumidor.

- **Conteo de palabras de la revisión:** 52

**Validaciones ejecutadas**

| Comando o revisión | Resultado observado | Evidencia/ruta |
|---|---|---|
| Maven, seguridad y selección | 15 aprobadas | d91fde8 · SeguridadIntegrationTest y SeleccionServiceTest |
| Integración con los demás módulos | Pendiente | Informe original de la sesión |

**Errores detectados y correcciones realizadas**

- Error detectado: La prueba de desactivación por SQL volvió a leer el estado anterior del consumidor dentro de la transacción.
- Corrección realizada: Se ajustó la lectura del estado del consumidor y se repitieron las pruebas.
- Revisor humano, si existió: No hubo revisión humana registrada.

---

## 18 de diciembre — Confirmación de matrícula y concurrencia

### Interacción

- **Herramienta y modelo/version, si se conoce:** Codex · gpt-6.3-astra
- **Integrante:** Pedro José González
- **Fecha de la interacción:** 2026-12-19
- **Área/archivo afectado:** T02.03 · Issue #1 · feature/pedro · RF-19 y RF-20, jornada del viernes 18 registrada tras medianoche · 0b0682d

**Consulta resumida**

Implementación de RF-19 y RF-20 con confirmación transaccional, control de permisos y reserva de cupos. Pruebas de solicitudes simultáneas, duplicados y reversión de escrituras ante un fallo.

**Respuesta obtenida (extracto literal)**

````text
La reserva implementa `ReservaCuposContract` mediante la actualización condicional documentada.

```sql
UPDATE grupo
SET cupos_disponibles = cupos_disponibles - 1
WHERE id_grupo = ?
  AND cupos_disponibles > 0;
```

Si ninguna fila resulta actualizada, se produce un conflicto HTTP 409 y se revierte la operación completa.

[…]

### CP-03 — Dos estudiantes por el último cupo

Se ejecutaron solicitudes HTTP concurrentes con sesiones autenticadas y tokens CSRF. Una barrera de sincronización permitió que ambas solicitudes superaran RF-18 antes de comenzar las reservas.

| Comprobación | Resultado verificado |
|---|---|
| Solicitudes concurrentes | 2 |
| Cupos disponibles inicialmente | 1 |
| Respuestas HTTP 201 | 1 |
| Respuestas HTTP 409 | 1 |
| Matrículas persistidas | 1 |
| Detalles persistidos | 1 |
| Rubros aplicados | 1 |
| Auditorías de matrícula | 1 |
| Cupos restantes | 0 |

**CP-03 aprobado.**

También pasó una segunda variante con dos grupos, donde la solicitud perdedora debía revertir una reserva anterior.
````

**Fragmento de código generado o modificado con apoyo de IA**

```text
    @Transactional(rollbackFor = Exception.class)
    public Resultado confirmar(@Valid SeleccionRequest solicitud) {
        var actor = seguridad.usuarioActual()
                .filter(u -> u.permite("matricula", "crear"))
                .filter(u -> u.idEstudiante() == null || u.idEstudiante().equals(solicitud.idEstudiante()))
                .orElseThrow(() -> new AccessDeniedException("Acceso denegado"));

        var consulta = tesoreria.orElseThrow(SeleccionService.CatalogoNoDisponible::new);
        registro.bloquearEstudiante(solicitud.idEstudiante());
        seleccion.validar(solicitud);
        var fecha = LocalDate.now(ZoneId.of("America/Guayaquil"));
        var rubros = consulta.buscarRubrosAplicables(solicitud.idPeriodo(), fecha);
        for (var rubro : rubros) {
            if (!solicitud.idPeriodo().equals(rubro.idPeriodo()) || rubro.importe().signum() < 0) {
                throw new BusinessRuleException("Rubro incompatible con la matrícula");
            }
        }
        for (var grupo : solicitud.grupos().stream().sorted().toList()) {
            if (!cupos.reservarCupo(grupo)) {
                throw new ConflictException("Sin cupos en el grupo " + grupo);
            }
        }
```

- **Archivo y ubicación del fragmento:** `src/main/java/ec/edu/ups/gestioneducativa/matricula/service/ConfirmacionService.java`, líneas 44–65 en `0b0682d`

**Revisión crítica (máximo 100 palabras)**

Propuesta pendiente de revisión personal. El servicio comprueba permisos y titularidad antes de bloquear al estudiante. Dos estudiantes aún pueden disputar el último cupo. La reserva condicional resuelve esa carrera. Ordenar los grupos reduce el riesgo de interbloqueo. Conviene repetir la prueba de reversión con los servicios reales para verificar que todas las escrituras compartan la transacción.

- **Conteo de palabras de la revisión:** 57

**Validaciones ejecutadas**

| Comando o revisión | Resultado observado | Evidencia/ruta |
|---|---|---|
| Maven, seguridad y matrícula | 21 aprobadas | 0b0682d · src/test/java |
| Último cupo y rollback | Un 201 y un 409. Tras el fallo inducido se restauró el estado previo | ConfirmacionIntegrationTest.java |
| Integración con los demás módulos | Pendiente | Informe original de la sesión |

**Errores detectados y correcciones realizadas**

- Error detectado: Mockito activaba el control transaccional al preparar la prueba de rollback.
- Corrección realizada: Se corrigió la configuración de la prueba de auditoría manteniendo la exigencia de transacción activa.
- Revisor humano, si existió: No hubo revisión humana registrada.

---

## 19 de diciembre — Cierre técnico y OpenAPI

### Interacción

- **Herramienta y modelo/version, si se conoce:** Codex · gpt-6.3-astra
- **Integrante:** Pedro José González
- **Fecha de la interacción:** 2026-12-19
- **Área/archivo afectado:** T02.03 · Issue #1 · feature/pedro · Cierre técnico, seguridad y OpenAPI · 18593c8

**Consulta resumida**

Revisión y corrección de seguridad y matrículas, ampliación de las pruebas y verificación de Swagger por HTTP. Análisis del fallo compartido y documentación de las dependencias pendientes de integración.

**Respuesta obtenida (extracto literal)**

````text
**Verificado satisfactoriamente mediante HTTP.**

| Recurso | Resultado |
|---|---|
| `/swagger-ui.html` | ✅ 200 tras redirección |
| `/swagger-ui/index.html` | ✅ 200 |
| `/v3/api-docs` | ✅ 200 |

Se documentaron las 13 operaciones de tu responsabilidad, incluyendo autenticación, logout, CSRF, usuarios, perfiles, permisos y matrículas.

También corregí una colisión de esquemas OpenAPI entre validación y confirmación.

La aplicación se levantó durante las pruebas y finalizó al terminar Maven.
````

**Fragmento de código generado o modificado con apoyo de IA**

```text
    @io.swagger.v3.oas.annotations.media.Schema(name = "ValidacionMatricula")
    public record Resultado(boolean valida) {}
```

- **Archivo y ubicación del fragmento:** `src/main/java/ec/edu/ups/gestioneducativa/matricula/controller/SeleccionController.java`, líneas 23–24 en `18593c8`

**Revisión crítica (máximo 100 palabras)**

Propuesta pendiente de revisión personal. Los nombres explícitos distinguen los dos resultados en OpenAPI. Comprobar el documento publicado detecta colisiones que una prueba del controlador podría pasar por alto. Conviene separar el contrato de rutas de MVC de las pruebas con filtros activos. Abrir rutas para satisfacer una aserción podría debilitar la seguridad.

- **Conteo de palabras de la revisión:** 53

**Validaciones ejecutadas**

| Comando o revisión | Resultado observado | Evidencia/ruta |
|---|---|---|
| Maven, pruebas específicas | 28 aprobadas (16 + 5 + 7) | target/surefire-reports/*.txt |
| Suite general | 46 aprobadas y 1 fallida | target/surefire-reports/*.txt |
| Swagger por HTTP | Verificado | docs/pruebas/cierre-pedro.md |
| Integración con los demás módulos | Pendiente | Informe original de la sesión |

**Errores detectados y correcciones realizadas**

- Error detectado: Los dos tipos Resultado compartían un esquema OpenAPI. Además, unknownRouteAndUnsupportedMethodKeepClientHttpStatuses esperaba 404 y recibió 401.
- Corrección realizada: Se separaron ValidacionMatricula y ConfirmacionMatricula y se verificaron ambos esquemas. El fallo compartido sigue pendiente.
- Revisor humano, si existió: No hubo revisión humana registrada.

---
