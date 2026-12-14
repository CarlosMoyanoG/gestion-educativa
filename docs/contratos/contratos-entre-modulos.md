# Contratos entre módulos

Los contratos están en `ec.edu.ups.gestioneducativa.common.contract`. Son interfaces y DTO sin beans simulados en runtime. Las lecturas devuelven `Optional` o colecciones; las reglas de escritura declaran explícitamente su participación en la transacción llamadora.

| Contrato | Propietario | Consumidores | Responsabilidad y reglas |
|---|---|---|---|
| PersonasConsultaContract | Juan | Pedro, Carlos, Mateo | Consulta de estudiantes/docentes; no deducir identidad por correo. |
| PeriodosConsultaContract | Juan | Todos | Búsqueda por ID/código y lista de períodos activos; no presupone activo único. |
| OfertaAcademicaConsultaContract | Juan | Pedro, Carlos, Mateo | Grupos, asignaturas, períodos y sesiones con identificadores estables. |
| ReservaCuposContract | Pedro | Matrícula | Decremento condicional dentro de la transacción; `false` indica sin cupo. |
| MatriculasConfirmadasContract | Pedro | Carlos y Mateo | Lectura de matrículas confirmadas; separada de validación y confirmación. |
| RubrosConsultaContract | Mateo | Pedro y Carlos | Aplicables por período y fecha inclusiva de vigencia; excluir cuenta inactiva. |
| CuentasActivasContract | Mateo | Carlos | Solo cuentas activas son válidas para nuevos asientos. |
| SeguridadContract / UsuarioContexto | Pedro | Todos | Usuario, identidad opcional estudiante/docente y permisos explícitos por módulo/acción. |
| ConsumidoresApiContract | Pedro | Carlos | Estado y permiso de consumidor externo; jamás retornar hash/credencial. |
| AuditoriaContract | Pedro | Todos | Persistir en la misma transacción de la operación auditada. |
| NotasPublicadasContract | Carlos | Mateo | Solo notas publicadas para certificados/reportes; cero es un valor real. |
| ConsultaAcademicaCompletaContract | Carlos | API académica | Todas las matrículas y todos los componentes, aun sin calificación; no revelar valores no publicados. |
| TransaccionesFinancierasContract | Carlos | API/tesorería | Coordinación de UUID, movimiento, asiento, comprobante opcional, idempotencia y rollback. |
| EmisionComprobanteContract | Mateo | Carlos | `emitir(UUID idTransaccion, ComandoComprobante)` participa en la transacción de Carlos; no crea/confirmar una propia. |

## Forma de la consulta académica completa

`ConsultaAcademicaCompletaRef` lleva id de solicitud y hora, estudiante, período y asignaturas. Cada asignatura conserva sus componentes aunque no haya fila en `calificacion`; cada componente lleva ID, nombre, estado y valor visible. `no_registrada` y `registrada_no_publicada` muestran `null`; `publicada` puede mostrar cero. La nota final aplica la misma regla. El servicio debe consultar por LEFT JOIN desde matrícula/configuración para no perder ausencias.

## Flujo financiero

Carlos genera/reutiliza el UUID idempotente y coordina en una transacción local el movimiento de caja, la emisión interna de Mateo para ingreso de venta, líneas, asiento balanceado y auditoría. El comprobante recibe el UUID y no confirma cambios de manera independiente. La venta solo corresponde a ingreso. UUID repetido con datos iguales devuelve resultado existente; con datos distintos produce conflicto. Cualquier fallo revierte todos los registros.

## Identidad externa

El resultado de autenticación diferencia `NO_AUTENTICADO`, `INACTIVO`, `SIN_PERMISO` y `AUTENTICADO_AUTORIZADO`. El hash no sale del módulo de seguridad. Esta interfaz no implementa por sí sola autenticación definitiva y no se registra como bean ficticio.
