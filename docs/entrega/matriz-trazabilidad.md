# Matriz de trazabilidad de integración

Corte: 20-12-2026, `integration/entrega-t02-03`. Estado basado en comportamiento y evidencia observables. La existencia de una entidad, contrato o endpoint por sí sola no acredita cumplimiento completo. La suite ejecutó 295 pruebas (0 fallos, 0 errores, 0 omitidas).

## Requerimientos funcionales

| RF | Responsable | Estado | Endpoint/servicio y evidencia | Observación |
|---|---|---|---|---|
| RF-01 | Pedro González | Parcial | Usuarios; `SeguridadIntegrationTest` | Alta/estado/login; aceptación de ciclo y duplicados incompleta. |
| RF-02 | Pedro González | Parcial | Permisos; `AccesoModuloServiceTest`, `SeguridadIntegrationTest` | Control por módulo; falta matriz exhaustiva de roles. |
| RF-03 | Mateo Orellana | Parcial | `/api/v1/cuentas-contables`; pruebas Tesorería | Falta demostrar todos los rechazos de cuenta inactiva en caja. |
| RF-04 | Juan Rodríguez | Parcial | `POST /api/v1/periodos`; pruebas de servicio/repositorio | Validación básica; aceptación de múltiples períodos activos pendiente. |
| RF-05 | Carlos Moyano | Parcial | Configuraciones de evaluación/parametría; `CalificacionControllerIntegrationTest` | Faltan historial completo, auditoría y efecto sobre actas cerradas. |
| RF-06 | Juan Rodríguez | Parcial | `/api/v1/estudiantes`; pruebas de controller/repository | Alta y restricciones; falta flujo completo de documentos/contacto. |
| RF-07 | Juan Rodríguez | Parcial | GET estudiantes/ficha; `EstudianteServiceTest` | Búsqueda/ficha; estado de inscripción requiere aceptación integral. |
| RF-08 | Juan Rodríguez | Parcial | `/api/v1/docentes`; pruebas de controller/servicio | Alta; completar escenarios de duplicidad/estado. |
| RF-09 | Juan Rodríguez | Parcial | `/api/v1/docentes/{idDocente}/grupos`; `DocenteServiceTest` | Consulta presente; vigencias/conflictos incompletos. |
| RF-10 | Juan Rodríguez | Parcial | planes/niveles/asignaturas; pruebas de oferta | CRUD comprobado; vigencias completas pendientes. |
| RF-11 | Juan Rodríguez | Parcial | consulta asignaturas por plan/nivel; pruebas de repositorio/controller | No se verificaron todos los campos en flujo integral. |
| RF-12 | Juan Rodríguez | Parcial | `POST /api/v1/oferta-academica/grupos`; pruebas de oferta | Alta/cupo presentes; falta aceptación API de escenarios inválidos. |
| RF-13 | Juan Rodríguez | Parcial | asignaciones docentes; pruebas de oferta/horario | Asignación presente; conflictos y vigencias parcialmente probados. |
| RF-14 | Juan Rodríguez | Parcial | sesiones; `OfertaAcademicaServiceTest` | Validación de espacio/capacidad; modalidades requieren más pruebas. |
| RF-15 | Juan Rodríguez | Parcial | sesiones; pruebas de oferta/horario | Faltan límites de vigencia y conflictos simultáneos exhaustivos. |
| RF-16 | Juan Rodríguez | Parcial | `/api/v1/oferta-academica/periodos/{idPeriodo}/oferta` | Ruta probada; combinación total docente/cupo/horario pendiente. |
| RF-17 | Mateo Orellana | Parcial | `/api/v1/rubros`; pruebas Tesorería | Cuenta/vigencia; consumo desde matrícula sin aceptación integrada completa. |
| RF-18 | Pedro González | Parcial | `/api/v1/matriculas/validaciones`; `SeleccionServiceTest` | Cupos/choques; falta cubrir todas las reglas con catálogos reales. |
| RF-19 | Pedro González | Parcial | confirmaciones; `ConfirmacionIntegrationTest` | Transacción PostgreSQL; flujo con rubro real pendiente. |
| RF-20 | Pedro González | Parcial | `ConfirmacionRepository`; `ConfirmacionIntegrationTest` | Último cupo/rollback probados; falta prueba de carga. |
| RF-21 | Mateo Orellana | Parcial | `EmisionComprobanteService` vía contrato interno | Sin endpoint directo; falta flujo conjunto caja-comprobante. |
| RF-22 | Carlos Moyano | Parcial | rutas de calificaciones; `CalificacionControllerIntegrationTest` | Registro/estado; permisos docentes requieren cobertura total. |
| RF-23 | Carlos Moyano | Parcial | rutas nota final; pruebas de configuración/cálculo | Cálculo/publicación presentes; faltan todas las versiones/actores. |
| RF-24 | Carlos Moyano | Parcial | rutas acta/rectificación; `CalificacionControllerIntegrationTest` | Cierre y rectificación; auditoría productiva integral pendiente. |
| RF-25 | Mateo Orellana | Parcial | `/api/v1/certificados`; `CertificadoServiceTest` | `NotasPublicadasContract` y matrícula conectados; falta prueba real conjunta. |
| RF-26 | Carlos Moyano | Parcial | `/api/v1/consultas-academicas/calificaciones`; `ConsultaAcademicaIntegrationTest` | Lectura/estados; esa prueba usa adaptadores para personas/períodos. |
| RF-27 | Carlos Moyano | Parcial | misma ruta; caso CP-07 | 400/401/403/404/200 verificados; falta repetir con contratos productivos. |
| RF-28 | Carlos Moyano | Parcial | `RegistroConsultaApiFilter`; caso CP-07 | Registra estados sin tokens; faltan retención/acceso en producción. |
| RF-29 | Carlos Moyano | Parcial | `/api/v1/transacciones-caja`; `TransaccionCajaIntegrationTest` | Caja e idempotencia probadas; respaldos de todos los tipos pendientes. |
| RF-30 | Carlos Moyano | Parcial | `TransaccionCajaService` y contratos de cuenta/comprobante | Adaptadores productivos conectados; falta prueba integral de persistencia. |
| RF-31 | Mateo Orellana | Parcial | `/api/v1/reportes/libro-diario` y `/pdf`; pruebas de reporte/PDF | Consulta/exportación probadas; conciliación con caja real pendiente. |
| RF-32 | Mateo Orellana | Parcial | `/api/v1/reportes/record-academico`; pruebas de reporte | Usa contratos productivos; falta escenario real de matrícula/notas. |
| RF-33 | Juan Rodríguez | Parcial | `/api/v1/horarios/{grupos,estudiantes,docentes}/...`; pruebas Horario | Rutas/servicio; flujo conjunto con oferta/matrícula pendiente. |
| RF-34 | Mateo Orellana | Parcial | `/api/v1/reportes/comprobantes` y `/pdf`; pruebas de reporte/PDF | Resumen/filtros; conciliación con comprobantes reales pendiente. |

## Reglas de negocio

| ID | Responsable | Estado | Evidencia/observación |
|---|---|---|---|
| RN-01 | Pedro | Parcial | `ConfirmacionIntegrationTest`; constraints y casos principales, combinaciones faltantes. |
| RN-02 | Carlos | Parcial | `CalificacionControllerIntegrationTest`; estados y rectificación, auditoría transversal pendiente. |
| RN-03 | Juan | Parcial | `SeleccionService`/oferta; vigencia y solapamiento, límites requieren más casos. |
| RN-04 | Carlos | Parcial | `ConsultaAcademicaIntegrationTest`; publicada/no publicada/cero; certificados por probar. |
| RN-05 | Carlos | Parcial | `TransaccionCajaIntegrationTest`; rollback/idempotencia, comprobante real conjunto pendiente. |

## Casos de aceptación

| CP | Responsable | Estado | Evidencia y brecha |
|---|---|---|---|
| CP-01 | Juan | Parcial | Pruebas de catálogos; falta flujo completo de identidad dual/documentos. |
| CP-02 | Juan | Parcial | Pruebas de oferta/horario; falta validar todos los conflictos en PostgreSQL/API. |
| CP-03 | Pedro | Parcial | `ConfirmacionIntegrationTest`; catálogo/rubros reales conjuntamente pendientes. |
| CP-04 | Carlos | Parcial | `CalificacionControllerIntegrationTest`; escenarios totales de permisos pendientes. |
| CP-05 | Carlos | Parcial | `CalificacionControllerIntegrationTest`; comprobar auditoría y roles completos. |
| CP-06 | Carlos | Parcial | `ConsultaAcademicaIntegrationTest`; personas/períodos usan adaptadores de prueba. |
| CP-07 | Carlos | Parcial | HTTP y registro probados; falta flujo con consumidores/catálogos reales completo. |
| CP-08 | Carlos | Parcial | Pruebas de caja y tesorería; falta una transacción conjunta con comprobante real. |
| CP-09 | Mateo | Parcial | Horarios, reportes y PDF; falta integración de datos y revisión visual. |

## Requisitos no funcionales

| RNF | Responsable | Estado | Evidencia/pendiente |
|---|---|---|---|
| RNF-01 | Pedro | Parcial | `SeguridadIntegrationTest`; falta prueba cronometrada de 15 minutos. |
| RNF-02 | Pedro | Parcial | Auditoría probada en algunos módulos; revisar todas las escrituras. |
| RNF-03 | Juan | Pendiente | No hay medición 1.000/100/p95 ≤3 s. |
| RNF-04 | Carlos | Pendiente | No se observó restauración/RPO/RTO. |
| RNF-05 | Pedro | Parcial | Hash/encoder presente; TLS depende de despliegue seguro. |
| RNF-06 | Pedro | Parcial | Autorización de usuario probada; ampliar identidad propia/ajena por módulo. |
| RNF-07 | Pedro | Parcial | `GlobalExceptionHandlerTest`; cobertura por campo incompleta. |
| RNF-08 | Mateo | Parcial | Pruebas PDF/rutas OpenAPI; revisión visual de cuatro reportes pendiente. |

No se declara Completo ningún requisito: faltan al menos un flujo o evidencia de aceptación integral para cada uno.
