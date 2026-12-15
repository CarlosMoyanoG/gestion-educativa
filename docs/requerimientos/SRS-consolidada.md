# Especificación de requisitos de Gestión Educativa

## 1. Propósito y alcance

El sistema administra identidad y permisos, catálogos académicos, oferta, matrículas, evaluación, certificados, consultas académicas, caja, contabilidad y reportes. La implementación base es un monolito modular. Esta especificación conserva los identificadores de la línea base; la existencia de tablas, entidades o interfaces no significa que un requisito esté implementado. RF-05 está implementado parcialmente y pendiente de integraciones y validación PostgreSQL; los demás RF están pendientes.

Los documentos Word del grupo permanecen como fuentes de trabajo. Los PDF originales T02.01 y T02.02 no están disponibles en el espacio de trabajo y no se consideran revisados. Este documento consolida la línea base de requisitos disponible para el equipo.

## 2. Requisitos funcionales

| ID | Requisito |
|---|---|
| RF-01 | Crear, activar y desactivar usuarios con identificador único, nombre, correo y perfil. Rechazar duplicados y denegar acceso a usuarios inactivos. |
| RF-02 | Configurar permisos de lectura, creación, edición y aprobación por perfil y módulo; denegar operaciones no autorizadas. |
| RF-03 | Administrar cuentas contables con código único, nombre y estado. Las cuentas inactivas no se usan en nuevos asientos y conservan su historial. |
| RF-04 | Registrar períodos con código único, fechas de inicio y fin y estado; rechazar rangos invertidos. Puede haber más de un período activo. |
| RF-05 | Versionar por grupo y período escalas, componentes y pesos, con actor y fecha. No cambiar ordinariamente la evaluación de actas cerradas. Registrar también los parámetros de emisión y caja requeridos. |
| RF-06 | Registrar estudiantes con identificador único, nombres, fecha de nacimiento, al menos un medio de contacto y documento principal o alternativo. Evitar duplicados dentro del catálogo. |
| RF-07 | Buscar estudiantes por identificador o apellidos y consultar ficha y estado de inscripción. |
| RF-08 | Registrar docentes con identificador único, nombres, correo, estado, área académica y cédula opcional, sin duplicados en el catálogo docente. |
| RF-09 | Buscar docentes por identificador o apellidos y consultar sus grupos por período. |
| RF-10 | Registrar planes, vigencias, niveles y asignaturas; cada asignatura tiene código único, nombre y carga horaria positiva. |
| RF-11 | Consultar asignaturas por plan y nivel con código, nombre, carga horaria y vigencia. |
| RF-12 | Crear grupos para asignatura y período existentes, con modalidad y cupo positivo; hacer única la combinación asignatura, período y código. |
| RF-13 | Asignar docentes activos a grupos con rol y vigencia dentro del período, sin conflictos horarios. |
| RF-14 | Asignar espacios activos a sesiones presenciales; la capacidad debe cubrir el cupo. Las sesiones no presenciales no requieren espacio. |
| RF-15 | Registrar día, fechas, horas y espacio de cada sesión; impedir superposiciones de docentes y espacios. |
| RF-16 | Consultar oferta por período incluyendo asignatura, grupo, modalidad, docentes, cupos y horarios. |
| RF-17 | Registrar rubros por período, código, concepto, importe no negativo, vigencia y cuenta contable activa. |
| RF-18 | Validar selección de grupos de un estudiante y período: cupo, duplicados y choques con la selección y matrículas existentes; informar sesiones involucradas. |
| RF-19 | Confirmar matrícula con número, estudiante, período, fecha, usuario, grupos y rubros aplicables, reduciendo cupos en una sola transacción. |
| RF-20 | Rechazar matrícula sin cupos, incluso bajo concurrencia, y evitar confirmaciones parciales. |
| RF-21 | Emitir comprobantes de venta por servicios educativos, con líneas y total; cada comprobante se asocia a un ingreso de caja, nunca a un egreso. |
| RF-22 | Permitir al docente asignado registrar calificaciones de estudiantes matriculados dentro de la escala; quedan inicialmente sin publicar. |
| RF-23 | Validar que los pesos sumen 100 %, calcular con `BigDecimal` y dos decimales cuando estén todos los componentes; la nota calculada queda sin publicar hasta autorización. |
| RF-24 | Cerrar actas solo con notas finales publicadas; bloquear cambios ordinarios y permitir rectificación autorizada, justificada y auditada. |
| RF-25 | Emitir certificados con estudiante, período, asignaturas, notas publicadas, fecha y código de verificación único. |
| RF-26 | Exponer consulta API autenticada por cédula y código de período. Devolver todas las matrículas y componentes previstos, estados, valores visibles y fecha/hora de consulta en una lectura consistente. |
| RF-27 | Responder 400 por parámetros omitidos/inválidos, 401 por autenticación inválida, 403 sin permiso, 404 si no existe estudiante o período, y 200 con lista vacía si existen pero no hay matrícula. |
| RF-28 | Registrar cada consulta API con fecha/hora, consumidor conocido, solicitud y estado HTTP; no guardar contraseñas ni tokens. |
| RF-29 | Registrar ingresos y egresos confirmados con UUID, fecha, tipo, importe positivo, concepto, respaldo y usuario. Los ingresos de venta se vinculan a comprobante. |
| RF-30 | Crear asiento balanceado y evitar duplicados por UUID; usar cuentas y mapeos activos. Revertir todo si falla cualquier componente. |
| RF-31 | Generar Libro Diario por fechas con asientos, cuentas, débitos, créditos y referencias. |
| RF-32 | Generar récord académico por estudiante y períodos con asignaturas y únicamente notas publicadas. |
| RF-33 | Generar horario por estudiante, docente o grupo, filtrado por período. |
| RF-34 | Resumir comprobantes por fechas con número, estado, importe y totales por estado. |

Una persona puede existir en los catálogos de estudiante y docente simultáneamente. No se deduce identidad académica por nombre o correo. No se prohíbe cursar grupos distintos de una misma asignatura sin acuerdo explícito de cambio del requisito.

## 3. Reglas de negocio

- **RN-01 Unicidad y coherencia de matrícula:** una matrícula corresponde a un estudiante y período; el detalle debe corresponder al mismo estudiante y período que su cabecera y a un grupo del mismo período. La combinación estudiante-grupo no se repite. No se añade una prohibición para grupos distintos de la misma asignatura.
- **RN-02 Estados y rectificación:** `no_registrada`, `registrada_no_publicada`, `publicada`. Solo coordinación publica. Las rectificaciones requieren autorización, motivo y actor/fecha/valores; una corrección vuelve a estado no publicado y obliga a recalcular la nota final afectada.
- **RN-03 Superposición:** existe cuando `inicioA < finB && inicioB < finA` y coincide una fecha real de sesión dentro de vigencias. Sesiones consecutivas son válidas.
- **RN-04 Ausencia y cero:** ausente o no publicada se expone como `null`; publicada conserva su valor real, incluido cero. Nunca se revela una nota no publicada.
- **RN-05 Atomicidad contable:** toda caja confirmada tiene un asiento balanceado y respaldo. El débito total equivale al crédito total. Mapeo ausente, cuenta inactiva o asiento inválido causa rollback completo.

## 4. Requisitos no funcionales

| ID | Criterio verificable |
|---|---|
| RNF-01 | Autenticar operaciones no públicas y cerrar sesión humana tras 15 minutos de inactividad. |
| RNF-02 | Auditar cambios en matrículas, notas, rubros, comprobantes y asientos con usuario, fecha, operación e identificador. |
| RNF-03 | En carga objetivo de 1.000 consultas, 10.000 estudiantes y 100 usuarios concurrentes, al menos 95 % de consultas de ficha/horario termina en ≤3 s. |
| RNF-04 | Respaldo diario; RPO 24 h, RTO 8 h y prueba trimestral de restauración. |
| RNF-05 | TLS para credenciales/datos personales y hashes seguros con sal para contraseñas; nunca texto claro. |
| RNF-06 | Un estudiante no puede consultar datos personales ni notas de otro. |
| RNF-07 | Errores de validación estructurados por campo y rechazo de operaciones inválidas. |
| RNF-08 | Exportar PDF de Libro Diario, récord, horario y resumen de comprobantes con fecha, filtros y paginación. |

No se declara cumplido rendimiento, seguridad de producción ni recuperación sin evidencia de pruebas. El alcance de esta base no incluye frontend.

## 5. Casos de prueba de aceptación

| ID | Flujo de aceptación |
|---|---|
| CP-01 | Catálogos, identificación dual y períodos; validar unicidad y fechas. |
| CP-02 | Oferta, asignaciones y sesiones; probar capacidad, fechas y conflictos reales. |
| CP-03 | Validación y confirmación concurrente de matrícula, último cupo, rubros y rollback. |
| CP-04 | Registro, cálculo y publicación de notas con escala/pesos y componentes faltantes. |
| CP-05 | Cierre de acta y rectificación autorizada con trazabilidad. |
| CP-06 | La consulta completa conserva matrículas y componentes y diferencia ausente, no publicada y publicada cero. |
| CP-07 | Verificar 400/401/403/404/200; sin matrícula devolver lista vacía y registrar la solicitud sin secretos. |
| CP-08 | Caja, comprobante y asiento atómicos, balanceados e idempotentes. |
| CP-09 | Horarios y reportes con filtros, PDF y notas publicadas. |

## 6. Criterios de aceptación de la línea base

Los 34 RF, los ocho RNF, cinco RN y nueve CP conservan sus identificadores. RF-05 cuenta con una implementación parcial documentada; requiere integrar seguridad/auditoría y completar verificación PostgreSQL. Los otros 33 RF y los RNF/CP funcionales continúan pendientes. Las migraciones, entidades y contratos compartidos son infraestructura de partida, no evidencia de aceptación de un requisito.
