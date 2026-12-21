# Backlog de requerimientos y criterios de aceptación

Este backlog organiza los 34 RF dentro de los Issues principales #1 Pedro, #2 Carlos, #4 Juan y #5 Mateo. Las secciones preservan alcance y criterios originales. Para el estado observado al 20-12-2026, evidencia y brechas, consulta [matriz de trazabilidad](../entrega/matriz-trazabilidad.md).

## Issue RF-01 — Usuarios y perfiles

- **Responsable:** Pedro.
- **Descripción:** Implementar el comportamiento de RF-01; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-01, RNF-01, RNF-06.
- **Dependencias:** Esquema actual V1-V5 y contratos compartidos. Estado y evidencia actuales: matriz de trazabilidad.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /usuarios, /perfiles (propuesta; alinear con convención API).
- **Paquetes autorizados:** seguridad/**.
- **Contratos que debe implementar:** SeguridadContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 1.

## Issue RF-02 — Permisos por perfil y módulo

- **Responsable:** Pedro.
- **Descripción:** Implementar el comportamiento de RF-02; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-02.
- **Dependencias:** RF-01.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /permisos (propuesta; alinear con convención API).
- **Paquetes autorizados:** seguridad/**.
- **Contratos que debe implementar:** SeguridadContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 2.

## Issue RF-03 — Cuentas contables

- **Responsable:** Mateo.
- **Descripción:** Implementar el comportamiento de RF-03; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-03.
- **Dependencias:** Esquema V1–V3 y contratos actuales.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /cuentas-contables (propuesta; alinear con convención API).
- **Paquetes autorizados:** tesoreria/**.
- **Contratos que debe implementar:** CuentasActivasContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 1.

## Issue RF-04 — Períodos lectivos

- **Responsable:** Juan.
- **Descripción:** Implementar el comportamiento de RF-04; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-04.
- **Dependencias:** Esquema V1–V3 y contratos actuales.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /periodos (propuesta; alinear con convención API).
- **Paquetes autorizados:** configuracion/**.
- **Contratos que debe implementar:** PeriodosConsultaContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 1.

## RF-05 — Versionado de evaluación y parámetros (Issue #2; avance parcial)

- **Responsable:** Carlos.
- **Descripción:** Implementado el versionamiento y sus rutas REST documentadas; falta integrar beans reales de seguridad/auditoría y completar la validación de persistencia específica de RF-05. Véase [detalle RF-05](../funcionalidad/RF-05-configuracion-evaluacion.md).
- **Requerimientos:** RF-05, RNF-02.
- **Dependencias:** RF-12, RF-22.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas realizadas:** la verificación histórica ejecutó 72 pruebas; la integración final ejecuta 295; RF-05 conserva pruebas unitarias de servicio. Pendientes: autorización/auditoría con contratos integrados, persistencia específica, historial y concurrencia PostgreSQL.
- **Endpoints:** ver `docs/funcionalidad/RF-05-configuracion-evaluacion.md`.
- **Paquetes autorizados:** calificaciones/**, configuracion/**.
- **Estado de integración:** Contratos productivos conectados en la rama local; ver estado real y pruebas pendientes en `docs/entrega/matriz-trazabilidad.md`.
- **Prioridad:** P0.
- **Día objetivo:** Día 2.

## Issue RF-06 — Alta de estudiantes

- **Responsable:** Juan.
- **Descripción:** Implementar el comportamiento de RF-06; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-06.
- **Dependencias:** RF-04.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /estudiantes (propuesta; alinear con convención API).
- **Paquetes autorizados:** personas/**.
- **Contratos que debe implementar:** PersonasConsultaContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 2.

## Issue RF-07 — Búsqueda y ficha de estudiantes

- **Responsable:** Juan.
- **Descripción:** Implementar el comportamiento de RF-07; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-07.
- **Dependencias:** RF-06.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /estudiantes/{id}, /estudiantesíapellido= (propuesta; alinear con convención API).
- **Paquetes autorizados:** personas/**.
- **Contratos que debe implementar:** PersonasConsultaContract.
- **Prioridad:** P1.
- **Día objetivo:** Día 3.

## Issue RF-08 — Alta de docentes

- **Responsable:** Juan.
- **Descripción:** Implementar el comportamiento de RF-08; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-08.
- **Dependencias:** RF-04.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /docentes (propuesta; alinear con convención API).
- **Paquetes autorizados:** personas/**.
- **Contratos que debe implementar:** PersonasConsultaContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 2.

## Issue RF-09 — Búsqueda y grupos de docentes

- **Responsable:** Juan.
- **Descripción:** Implementar el comportamiento de RF-09; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-09.
- **Dependencias:** RF-08, RF-12.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /docentes/{id}/grupos (propuesta; alinear con convención API).
- **Paquetes autorizados:** personas/**, ofertaacademica/**.
- **Contratos que debe implementar:** PersonasConsultaContract, OfertaAcademicaConsultaContract.
- **Prioridad:** P1.
- **Día objetivo:** Día 4.

## Issue RF-10 — Planes, niveles y asignaturas

- **Responsable:** Juan.
- **Descripción:** Implementar el comportamiento de RF-10; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-10.
- **Dependencias:** Esquema V1–V3 y contratos actuales.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /planes, /niveles, /asignaturas (propuesta; alinear con convención API).
- **Paquetes autorizados:** ofertaacademica/**.
- **Contratos que debe implementar:** —.
- **Prioridad:** P0.
- **Día objetivo:** Día 2.

## Issue RF-11 — Consulta de asignaturas por nivel

- **Responsable:** Juan.
- **Descripción:** Implementar el comportamiento de RF-11; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-11.
- **Dependencias:** RF-10.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /planes/{id}/niveles/{id}/asignaturas (propuesta; alinear con convención API).
- **Paquetes autorizados:** ofertaacademica/**.
- **Contratos que debe implementar:** OfertaAcademicaConsultaContract.
- **Prioridad:** P1.
- **Día objetivo:** Día 3.

## Issue RF-12 — Creación de grupos y cupos

- **Responsable:** Juan.
- **Descripción:** Implementar el comportamiento de RF-12; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-12.
- **Dependencias:** RF-04, RF-10.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /grupos (propuesta; alinear con convención API).
- **Paquetes autorizados:** ofertaacademica/**.
- **Contratos que debe implementar:** GrupoRef.
- **Prioridad:** P0.
- **Día objetivo:** Día 3.

## Issue RF-13 — Asignaciones docentes

- **Responsable:** Juan.
- **Descripción:** Implementar el comportamiento de RF-13; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-13, RN-03.
- **Dependencias:** RF-09, RF-12.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /grupos/{id}/docentes (propuesta; alinear con convención API).
- **Paquetes autorizados:** ofertaacademica/**.
- **Contratos que debe implementar:** PersonasConsultaContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 4.

## Issue RF-14 — Espacios y capacidad

- **Responsable:** Juan.
- **Descripción:** Implementar el comportamiento de RF-14; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-14.
- **Dependencias:** RF-12.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /espacios, /sesiones (propuesta; alinear con convención API).
- **Paquetes autorizados:** ofertaacademica/**.
- **Contratos que debe implementar:** SesionRef.
- **Prioridad:** P0.
- **Día objetivo:** Día 4.

## Issue RF-15 — Sesiones y conflictos de horario

- **Responsable:** Juan.
- **Descripción:** Implementar el comportamiento de RF-15; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-15, RN-03.
- **Dependencias:** RF-13, RF-14.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /grupos/{id}/sesiones (propuesta; alinear con convención API).
- **Paquetes autorizados:** ofertaacademica/**.
- **Contratos que debe implementar:** SesionRef.
- **Prioridad:** P0.
- **Día objetivo:** Día 5.

## Issue RF-16 — Consulta de oferta académica

- **Responsable:** Juan.
- **Descripción:** Implementar el comportamiento de RF-16; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-16.
- **Dependencias:** RF-10 a RF-15.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /oferta?periodo= (propuesta; alinear con convención API).
- **Paquetes autorizados:** ofertaacademica/**.
- **Contratos que debe implementar:** OfertaAcademicaConsultaContract.
- **Prioridad:** P1.
- **Día objetivo:** Día 6.

## Issue RF-17 — Rubros por período y vigencia

- **Responsable:** Mateo.
- **Descripción:** Implementar el comportamiento de RF-17; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-17.
- **Dependencias:** RF-03, RF-04.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /rubros (propuesta; alinear con convención API).
- **Paquetes autorizados:** tesoreria/**.
- **Contratos que debe implementar:** RubrosConsultaContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 2.

## Issue RF-18 — Validación de selección de matrícula

- **Responsable:** Pedro.
- **Descripción:** Implementar el comportamiento de RF-18; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-18, RN-01, RN-03.
- **Dependencias:** RF-06, RF-12, RF-15.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /matriculas/validaciones (propuesta; alinear con convención API).
- **Paquetes autorizados:** matricula/**.
- **Contratos que debe implementar:** OfertaAcademicaConsultaContract, ReservaCuposContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 3.

## Issue RF-19 — Confirmación transaccional de matrícula

- **Responsable:** Pedro.
- **Descripción:** Implementar el comportamiento de RF-19; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-19, RN-01.
- **Dependencias:** RF-18, RF-17.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /matriculas (propuesta; alinear con convención API).
- **Paquetes autorizados:** matricula/**.
- **Contratos que debe implementar:** ReservaCuposContract, RubrosConsultaContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 4.

## Issue RF-20 — Concurrencia y rollback de matrícula

- **Responsable:** Pedro.
- **Descripción:** Implementar el comportamiento de RF-20; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-20, RN-01.
- **Dependencias:** RF-19.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /matriculas (propuesta; alinear con convención API).
- **Paquetes autorizados:** matricula/**.
- **Contratos que debe implementar:** ReservaCuposContract, AuditoriaContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 5.

## Issue RF-21 — Emisión de comprobante de venta

- **Responsable:** Mateo.
- **Descripción:** Implementar el comportamiento de RF-21; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-21, RN-05.
- **Dependencias:** RF-17.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /comprobantes; operación interna (propuesta; alinear con convención API).
- **Paquetes autorizados:** tesoreria/**.
- **Contratos que debe implementar:** EmisionComprobanteContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 4.

## Issue RF-22 — Registro de calificaciones (avance parcial)

- **Responsable:** Carlos.
- **Estado de integración:** Contratos productivos conectados en la rama local; ver estado real y pruebas pendientes en `docs/entrega/matriz-trazabilidad.md`.
- **Requerimientos:** RF-22, RN-02.
- **Dependencias:** RF-05, RF-13.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas realizadas:** cobertura de integración PostgreSQL en `CalificacionControllerIntegrationTest`; suite completa `clean verify`: 72 pruebas en esa verificación histórica; la integración final ejecutó 295 pruebas con 0 fallos, 0 errores y 0 omitidas.
- **Endpoints:** ver [RF-22/RF-23](../funcionalidad/RF-22-RF-23-calificaciones.md).
- **Paquetes autorizados:** calificaciones/**.
- **Estado de integración:** Contratos productivos conectados en la rama local; ver estado real y pruebas pendientes en `docs/entrega/matriz-trazabilidad.md`.
- **Prioridad:** P0.
- **Día objetivo:** Día 3.

## Issue RF-23 — Cálculo y publicación de nota final (avance parcial)

- **Responsable:** Carlos.
- **Descripción:** Implementados cálculo ponderado, invalidación, consulta y publicación de nota final con comprobación de vigencia. Queda pendiente la integración productiva de seguridad y auditoría. Véase [RF-22/RF-23](../funcionalidad/RF-22-RF-23-calificaciones.md).
- **Requerimientos:** RF-23, RN-02, RN-04.
- **Dependencias:** RF-05, RF-22.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas realizadas:** cobertura de integración PostgreSQL en `CalificacionControllerIntegrationTest`; suite completa `clean verify`: 72 pruebas en esa verificación histórica; la integración final ejecutó 295 pruebas con 0 fallos, 0 errores y 0 omitidas.
- **Endpoints:** ver [RF-22/RF-23](../funcionalidad/RF-22-RF-23-calificaciones.md).
- **Paquetes autorizados:** calificaciones/**.
- **Estado de integración:** Contratos productivos conectados en la rama local; ver estado real y pruebas pendientes en `docs/entrega/matriz-trazabilidad.md`.
- **Prioridad:** P0.
- **Día objetivo:** Día 4.

## Issue RF-24 — Cierre de actas y rectificaciones (avance parcial)

- **Responsable:** Carlos.
- **Descripción:** Implementados consulta/cierre de acta y rectificaciones autorizadas de notas con trazabilidad e invalidación de finales; queda pendiente la integración productiva de seguridad y auditoría. Véase [detalle RF-24](../funcionalidad/RF-24-actas-rectificaciones.md).
- **Requerimientos:** RF-24, RN-02.
- **Dependencias:** RF-22, RF-23.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas realizadas:** 12 casos RF-24 de integración PostgreSQL dentro de `CalificacionControllerIntegrationTest`; `clean verify` final: 72 pruebas en esa verificación histórica; la integración final ejecutó 295 pruebas con 0 fallos, 0 errores y 0 omitidas.
- **Endpoints:** ver [detalle RF-24](../funcionalidad/RF-24-actas-rectificaciones.md).
- **Paquetes autorizados:** calificaciones/**.
- **Estado de integración:** Contratos productivos conectados en la rama local; ver estado real y pruebas pendientes en `docs/entrega/matriz-trazabilidad.md`.
- **Prioridad:** P0.
- **Día objetivo:** Día 5.

## Issue RF-25 — Certificados académicos

- **Responsable:** Mateo.
- **Descripción:** Implementar el comportamiento de RF-25; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-25, RN-04.
- **Dependencias:** RF-22 a RF-24.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /certificados (propuesta; alinear con convención API).
- **Paquetes autorizados:** certificacion/**.
- **Contratos que debe implementar:** NotasPublicadasContract, MatriculasConfirmadasContract.
- **Prioridad:** P1.
- **Día objetivo:** Día 5.

## Issue RF-26 — Consulta académica completa

- **Responsable:** Carlos.
- **Estado:** Implementacion local con consulta REPEATABLE_READ, DTO y OpenAPI; ConsumidoresApiContract conectado a adaptadores productivos de personas y periodos. La matriz de trazabilidad detalla cobertura pendiente.
- **Descripción:** Exponer consulta académica completa por cédula y código de período, conservar matrículas/componentes sin notas y ocultar valores no publicados.
- **Requerimientos:** RF-26, RN-04.
- **Dependencias:** RF-06, RF-04, RF-22 a RF-24.
- **Criterios de aceptación:** CP-06; RN-04; validación con PostgreSQL.
- **Pruebas realizadas:** `ConsultaAcademicaIntegrationTest` cubre materias completas, valores publicados/no publicados y final ausente.
- **Endpoint:** GET `/api/v1/consultas-academicas/calificacionesícedula=...&periodo=...`.
- **Paquetes autorizados:** api/**, common/contract/**.
- **Contratos que debe implementar:** ConsultaAcademicaCompletaContract, PeriodosConsultaContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 5.

## Issue RF-27 — Respuestas HTTP de la API académica

- **Responsable:** Carlos.
- **Estado:** Implementación local de los códigos y orden de validación; dependen de los adaptadores productivos de identidad y catálogos.
- **Descripción:** Responder los códigos definidos en RF-27 y emitir errores ProblemDetail sin revelar información de notas pendientes.
- **Requerimientos:** RF-27.
- **Dependencias:** RF-26.
- **Criterios de aceptación:** CP-07; autenticación antes de parámetros; autorización antes de búsqueda; 400/401/403/404/200 según caso.
- **Pruebas realizadas:** `ConsultaAcademicaIntegrationTest` verifica autenticación ausente, parámetro omitido, falta de permiso, estudiante/período inexistentes y lista vacía.
- **Endpoint:** GET `/api/v1/consultas-academicas/calificacionesícedula=...&periodo=...`.
- **Paquetes autorizados:** api/**, common/exception/**.
- **Contratos que debe implementar:** ProblemDetail.
- **Prioridad:** P0.
- **Día objetivo:** Día 6.

## Issue RF-28 — Trazabilidad de consultas API

- **Responsable:** Carlos.
- **Estado:** Persistencia local sobre la entidad/tabla V1 con transacción REQUIRES_NEW. La identificación del consumidor se almacena solo si el contrato de seguridad la determina.
- **Descripción:** Persistir fecha, consumidor opcional, ID de solicitud y respuesta HTTP sin credenciales, parámetros o información académica.
- **Requerimientos:** RF-28, RNF-02.
- **Dependencias:** RF-26, RF-27.
- **Criterios de aceptación:** CP-07; persistir respuestas exitosas y rechazadas fuera del rollback de la consulta.
- **Pruebas realizadas:** `ConsultaAcademicaIntegrationTest` comprueba registros 200/400/401/403/404 en PostgreSQL.
- **Endpoints previstos:** /consultas-academicas/calificaciones (propuesta; alinear con convención API).
- **Paquetes autorizados:** api/**.
- **Contratos que consume:** ConsumidoresApiContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 6.

## Issue RF-29 — Movimientos de caja

- **Responsable:** Carlos.
- **Descripción:** Implementación local de RF-29 en `TransaccionCajaService` y `TransaccionCajaController`; documenta el contrato REST en OpenAPI y expone DTO, no entidades JPA. La integración productiva requiere los adaptadores indicados en la documentación funcional.
- **Requerimientos:** RF-29, RN-05.
- **Dependencias:** RF-03.
- **Criterios de aceptacion:** validacion, autenticacion/autorizacion por contrato, operacion atomica con asiento, consulta DTO y errores controlados. Adaptadores productivos conectados; queda pendiente prueba integral de persistencia.
- **Pruebas realizadas:** `TransaccionCajaIntegrationTest` verifica PostgreSQL, validación, autorización de prueba, rollback e idempotencia.
- **Endpoints:** `POST /api/v1/transacciones-caja`, `GET /api/v1/transacciones-caja/{idTransaccion}`.
- **Paquetes autorizados:** contabilidad/**.
- **Contratos que debe implementar:** ComandoCaja, TransaccionesFinancierasContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 4.

## Issue RF-30 — Asiento balanceado e idempotencia

- **Responsable:** Carlos.
- **Descripción:** Implementación local de asiento balanceado e idempotencia UUID; obtiene cuentas desde el mapeo configurado y valida cuentas activas mediante contrato. Integración productiva pendiente.
- **Requerimientos:** RF-30, RN-05.
- **Dependencias:** RF-29, RF-03, RF-21.
- **Criterios de aceptación:** generación automática y atómica, balance, trazabilidad, UUID idempotente y conflicto ante payload incompatible; validar errores controlados.
- **Pruebas realizadas:** `TransaccionCajaIntegrationTest` verifica balance, rollback por mapeo/cuenta, emisión/auditoría fallidas, reintento y concurrencia con PostgreSQL.
- **Endpoints:** `POST /api/v1/transacciones-caja`, `GET /api/v1/transacciones-caja/{idTransaccion}`.
- **Paquetes autorizados:** contabilidad/**.
- **Contratos que debe implementar:** CuentasActivasContract, EmisionComprobanteContract.
- **Prioridad:** P0.
- **Día objetivo:** Día 5.

## Issue RF-31 — Reporte Libro Diario

- **Responsable:** Mateo.
- **Descripción:** Implementar el comportamiento de RF-31; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-31, RNF-08.
- **Dependencias:** RF-29, RF-30.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /reportes/libro-diario (propuesta; alinear con convención API).
- **Paquetes autorizados:** reportes/**.
- **Contratos que debe implementar:** —.
- **Prioridad:** P1.
- **Día objetivo:** Día 6.

## Issue RF-32 — Récord académico

- **Responsable:** Mateo.
- **Descripción:** Implementar el comportamiento de RF-32; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-32, RN-04, RNF-08.
- **Dependencias:** RF-25, RF-26.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /reportes/record-academico (propuesta; alinear con convención API).
- **Paquetes autorizados:** reportes/**.
- **Contratos que debe implementar:** NotasPublicadasContract.
- **Prioridad:** P1.
- **Día objetivo:** Día 6.

## Issue RF-33 — Horario por estudiante, docente o grupo

- **Responsable:** Juan.
- **Descripción:** Implementar el comportamiento de RF-33; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-33, RNF-08.
- **Dependencias:** RF-15, RF-16.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /reportes/horarios (propuesta; alinear con convención API).
- **Paquetes autorizados:** reportes/**, ofertaacademica/**.
- **Contratos que debe implementar:** OfertaAcademicaConsultaContract.
- **Prioridad:** P1.
- **Día objetivo:** Día 7.

## Issue RF-34 — Resumen de comprobantes

- **Responsable:** Mateo.
- **Descripción:** Implementar el comportamiento de RF-34; documentar el contrato REST en OpenAPI y no exponer entidades JPA.
- **Requerimientos:** RF-34, RNF-08.
- **Dependencias:** RF-21, RF-29.
- **Criterios de aceptación:** validar campos y permisos; conservar integridad transaccional; mapear errores previsibles a HTTP; no modificar requisitos ajenos.
- **Pruebas necesarias:** éxito, datos inválidos, duplicidad/conflicto, autorización aplicable y persistencia PostgreSQL para invariantes.
- **Endpoints previstos:** /reportes/comprobantes (propuesta; alinear con convención API).
- **Paquetes autorizados:** reportes/**.
- **Contratos que debe implementar:** TransaccionesFinancierasContract.
- **Prioridad:** P1.
- **Día objetivo:** Día 7.

## Actividades transversales

| ID | Responsable principal | Alcance | Entregable y día objetivo |
|---|---|---|---|
| RNF-01 | Pedro | Autenticación humana, expiración 15 min y autenticación API (integración Carlos) | Política y pruebas de acceso/expiración; Día 6 |
| RNF-02 | Pedro | Auditoría transaccional; cada módulo instrumenta sus cambios | Pruebas de actor/fecha/operación; Día 6 |
| RNF-03 | Juan | Rendimiento de ficha y horario | Medición reproducible para 10.000 estudiantes y 100 usuarios; reportar percentiles; Día 7 |
| RNF-04 | Carlos | Respaldo, restauración, RPO/RTO | Procedimiento y evidencia; plan trimestral; Día 7 |
| RNF-05 | Pedro | TLS y manejo seguro de credenciales; Carlos integra API | Configuración por entorno y revisión; no declarar producción sin evidencia; Día 7 |
| RNF-06 | Pedro | Aislamiento de datos por identidad | Pruebas negativas entre estudiantes y por rol; Día 6 |
| RNF-07 | Pedro | Contrato de errores backend por campo; cada módulo aporta casos | Respuestas 400 estructuradas y pruebas; Día 3 |
| RNF-08 | Mateo | Exportación PDF; Juan apoya horario | Cuatro reportes con fecha/filtros/paginación; Día 7 |
| CP-01 | Juan | Catálogos, identidad dual y períodos | Aceptación de unicidad y fechas; Día 3 |
| CP-02 | Juan | Oferta y horarios | Capacidad, vigencias y superposición; Día 5 |
| CP-03 | Pedro | Matrícula concurrente | Último cupo, atomicidad y rollback; Día 5 |
| CP-04 | Carlos | Evaluación y publicación | Componentes faltantes, pesos y estados; Día 4 |
| CP-05 | Carlos | Actas y rectificaciones | Permisos, motivo, auditoría y republicación; Día 5 |
| CP-06 | Carlos | Estados de nota y completitud de consulta | Ausente, no publicada y publicada cero; conservar asignaturas/componentes; Día 6 |
| CP-07 | Carlos | HTTP, autenticación y traza de consulta | 400/401/403/404/200, lista vacía y registro sin secretos; Día 6 |
| CP-08 | Carlos | Caja, comprobante, asiento | Atomicidad, balance y UUID idempotente/conflictivo; Día 5 |
| CP-09 | Mateo | Reportes y horario | Filtros y exportación PDF; Día 7 |

## Distribución preservada

Pedro: RF-01, RF-02, RF-18, RF-19, RF-20. Carlos: RF-05, RF-22, RF-23, RF-24, RF-26, RF-27, RF-28, RF-29, RF-30. Juan: RF-04, RF-06, RF-07, RF-08, RF-09, RF-10, RF-11, RF-12, RF-13, RF-14, RF-15, RF-16, RF-33. Mateo: RF-03, RF-17, RF-21, RF-25, RF-31, RF-32, RF-34. RF-21 pertenece a Mateo; Carlos coordina la atomicidad financiera. Los cuatro Issues principales son #1 (Pedro), #2 (Carlos), #4 (Juan) y #5 (Mateo); no se crearon Issues adicionales por RF.

**Primer trabajo recomendado:** Pedro inicia RF-01; Carlos RF-05; Juan RF-04; Mateo RF-03 y RF-17.
