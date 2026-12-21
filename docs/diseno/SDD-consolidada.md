# Diseño de software de Gestión Educativa

## 1. Contexto y decisiones

La solución es un monolito modular Java 21 / Spring Boot 4.1.3, PostgreSQL 16, JPA y Flyway. Cada entorno tiene una aplicación y una base relacional. Los módulos comparten contratos Java en `common.contract`; las entidades persistentes tienen un único paquete propietario. RF-05 cuenta con lógica de configuración versionada, pero su integración productiva sigue parcial por ausencia de los beans de seguridad y auditoría.

### Decisiones arquitectónicas (DA)

| ID | Decisión vigente |
|---|---|
| DA-01 | Monolito modular por capas y transacciones locales. |
| DA-02 | PostgreSQL aplica claves, nulabilidad, `UNIQUE`, `CHECK` y FK; servicios aplican invariantes entre filas. |
| DA-03 | Reservar cupos mediante actualización condicional dentro de la confirmación transaccional. |
| DA-04 | Caja, comprobante aplicable, asiento y auditoría se confirman sincrónicamente bajo un UUID idempotente. |
| DA-05 | API REST de solo lectura con DTO, autenticación/permiso y estado separado del valor de nota. |
| DA-06 | Estados explícitos de calificación/nota/acta; rectificación autorizada y auditada. |
| DA-07 | Autorización por perfil/módulo; auditoría dentro de la transacción que registra el cambio. |

## 2. Capas y límites de módulo

Cada módulo funcional organiza `controller`, `service`, `repository`, `model` y `dto`. El controlador valida transporte y delega; el servicio aplica reglas y delimita transacciones; el repositorio persiste; DTO impiden exponer entidades. La inyección se realiza por constructor. No se añaden controladores CRUD ni servicios ficticios.

| Módulo | Paquete | Propietario | Tablas principales |
|---|---|---|---|
| Seguridad | `seguridad` | Pedro | perfil, usuario, permiso_perfil, auditoria |
| Configuración | `configuracion` | Juan / Carlos para parámetros de evaluación | periodo_lectivo, parametro_sistema |
| Personas | `personas` | Juan | estudiante, docente |
| Oferta académica | `ofertaacademica` | Juan | plan_estudio, nivel, asignatura, grupo, asignacion_docente, espacio, sesion |
| Matrícula | `matricula` | Pedro | matricula, detalle_matricula, matricula_rubro |
| Calificaciones | `calificaciones` | Carlos | configuracion_evaluacion, componente_evaluacion, calificacion, nota_final, acta, rectificacion |
| Tesorería | `tesoreria` | Mateo | cuenta_contable, rubro, comprobante, linea_comprobante |
| Contabilidad | `contabilidad` | Carlos | mapeo_contable, transaccion_caja, asiento, linea_asiento |
| Certificación | `certificacion` | Mateo | certificado |
| API | `api` | Carlos; seguridad externa: Pedro | consumidor_api, registro_consulta_api |

La base contiene 35 entidades JPA. Sus constructores sin argumentos son públicos para servicios de otros paquetes; Hibernate sigue usando acceso por campo. Las claves compuestas `PermisoPerfil.Key` y `MatriculaRubro.Key` son públicas y serializables.

## 3. Persistencia, nulabilidad y valores por defecto

Las migraciones son la fuente autoritativa del esquema. El estado actual local es V5: V5 añade la copia detallada de notas certificadas. V1 define las tablas iniciales; V2 retira un índice redundante; V3 añade permisos del consumidor externo, relación explícita de notas con versión, coherencia de matrícula/rubro por período, única configuración activa por grupo y restricciones de escala; V4 completa solo las versiones históricas inequívocas de notas finales. V1–V4 no se modifican.

Los campos escalares `id_*` son los campos escribibles de FK. Las asociaciones `@ManyToOne` se mapean con `insertable=false, updatable=false`; no escribir a la vez la asociación y el escalar. El mapeo de doble propósito evita que Hibernate compita por la columna FK.

Hibernate puede enviar `NULL` y con ello el valor `DEFAULT` de PostgreSQL no se aplica. Por eso los booleanos con default de negocio/base (`activo`, permisos) y `versionEvaluacion` se inicializan también en Java. Las fechas técnicas de creación usan un instante UTC al construir la entidad; las fechas del dominio (matrícula, vigencias, sesión) son obligatorias y las asigna el servicio. Los IDs `IDENTITY` permanecen nulos antes de persistir; el UUID de caja debe venir del coordinador. Los constructores no contienen validaciones de negocio.

## 4. Contratos compartidos

| Contrato | Propietario | Consumidores y regla |
|---|---|---|
| Personas / períodos / oferta | Juan | Lecturas; períodos se buscan por ID o código y los activos se devuelven como lista. |
| Reserva de cupos | Pedro | Actualización condicional dentro de la transacción de matrícula; `false` si no reserva. |
| Matrículas confirmadas | Pedro | Lectura de datos confirmados para Carlos y Mateo; no confirma ni valida. |
| Rubros / cuentas | Mateo | Rubros por período y fecha inclusiva de vigencia; excluir cuenta inactiva. |
| Seguridad / usuario / auditoría | Pedro | Identidad académica explícita, permisos resueltos y auditoría transaccional. |
| Consumidores API | Pedro, integración de Carlos | Resultado distingue no autenticado, inactivo, sin permiso y autorizado; nunca retorna hash. |
| Notas publicadas | Carlos | Lectura para certificado/reporte de Mateo; solo valor publicado. |
| Consulta académica completa | Carlos | Incluye matrículas y todos los componentes definidos, aun sin fila de calificación. |
| Transacción financiera | Carlos | Orquesta movimiento, comprobante opcional, asiento, idempotencia y rollback. |
| Emisión interna de comprobante | Mateo | Recibe el UUID creado por Carlos y participa en su misma transacción local. |

Los contratos son interfaces/DTO y no tienen beans productivos simulados. Consulta completa representa `no_registrada`, `registrada_no_publicada` y `publicada`; los dos primeros presentan `null`; cero publicado permanece cero. El DTO incluye solicitud y hora de consulta.

## 5. Integridad de evaluación y períodos

`configuracion_evaluacion` es la fuente autoritativa e inmutable de escala, versión y componentes. Un índice único parcial permite una configuración `activa` por grupo. Una edición crea una versión nueva; no se alteran componentes históricos referenciados. Los campos heredados de escala/versión de `grupo` se sincronizan en la transacción que cambia la configuración. La implementación RF-05 bloquea la fila del grupo para serializar cambios, desactiva y vacía la versión anterior antes de activar la siguiente, y rechaza cambios con acta cerrada o notas asociadas hasta integrar rectificación RF-24. Los servicios reales de seguridad/auditoría siguen siendo una dependencia antes de exponer operaciones exitosas.

Cada `calificacion` guarda `id_configuracion`; FK compuesta garantiza que coincide con la configuración del componente y el grupo. El servicio que calcula una nota final debe exigir que todos los componentes pertenezcan a la misma versión seleccionada. Una nota final nueva debe guardar grupo y configuración; acta guarda la versión cerrada. V4 completa una versión histórica solo si todas sus calificaciones indican la misma configuración; si no hay evidencia inequívoca, conserva `NULL`. `rectificacion.id_detalle` referencia una nota final real. El historial permanece consultable por versión; una rectificación conserva auditoría, no reescribe configuraciones antiguas.

`matricula_rubro.id_periodo` se valida contra ambos padres. Una sola pareja de escala nula es inválida. El período puede estar activo junto a otros: no se introduce unicidad global de estado. Aplicabilidad de rubro también depende de fecha inclusiva y cuenta activa, que se valida en servicio.

## 6. Límites de base de datos y servicio

La base garantiza FK, unicidad, importes/rangos locales, coherencia grupo-detalle y período de matrícula/rubro, una configuración activa y una cuenta referenciada existente. Los servicios deben garantizar, en una misma transacción: cupos y conflictos concurrentes, fechas reales de horario, permisos, suma de pesos 100 %, publicación, totales de comprobante, balance de asiento, tipo de movimiento compatible con comprobante, cuentas activas, y UUID reintentado con contenido idéntico. Error en un componente financiero produce rollback completo. No se usan triggers para estas reglas.

### Secuencia financiera de referencia

Carlos coordina una transacción local: comprobar/reutilizar UUID; guardar movimiento de caja; si es ingreso de venta, invocar a Mateo con ese UUID para guardar comprobante y líneas; verificar total y vínculo ingreso; generar líneas/asiento balanceado; registrar auditoría; confirmar una sola vez. Reintento idéntico retorna el resultado existente; UUID con contenido incompatible produce conflicto. Mateo no abre ni confirma una transacción independiente. Comprobación de totales es entre filas, por lo que pertenece al servicio.

## 7. Errores y API

Los errores de transporte/validación son `400`; falta de identidad `401`; permiso denegado `403`; método no permitido `405`; recurso o ruta inexistente `404`; conflicto de integridad/duplicidad `409`; regla de negocio `422`; dependencia de datos, seguridad o auditoría indisponible `503`; error inesperado `500`. Se usa `ProblemDetail`, con campos de validación cuando existan. El detalle público no contiene SQL, stack trace, secretos ni mensajes internos. El log inesperado registra método, ruta y tipo de excepción, sin volcar el objeto de excepción.

## 8. Migraciones y perfiles

Flyway aplica `classpath:db/migration` al inicio. `application.properties` usa `DB_URL`, `DB_USER`, `DB_PASSWORD` para desarrollo. El perfil `test` usa exclusivamente `TEST_DB_URL`, `TEST_DB_USER`, `TEST_DB_PASSWORD` y apunta por defecto a PostgreSQL en el puerto local 5434. GitHub Actions usa el servicio PostgreSQL de CI y las variables `TEST_DB_*`. Compose lee `.env` para interpolar servicios; Maven/Spring Boot no importan ese archivo automáticamente. `mvnw` se invoca con `bash ./mvnw` en CI para no depender del bit de ejecución publicado desde Windows.

## 9. Disponibilidad de evidencia

Las verificaciones de compilación, migración, Hibernate, salud, Swagger y OpenAPI se registran en `docs/desarrollo/verificacion-inicial.md`. Pruebas unitarias RF-05 pasan; las pruebas de persistencia PostgreSQL requieren iniciar el contenedor de test. Requisitos funcionales restantes, pruebas de carga, TLS productivo y restauraciones periódicas no se consideran satisfechos por esta base técnica. Detalle funcional RF-05: `docs/funcionalidad/RF-05-configuracion-evaluacion.md`.
