# Decisiones arquitectúnicas

# 11. DECISIONES ARQUITECTÓNICAS QUE DEBEN CONSERVARSE

DA-01. Monolito modular por capas, con una única aplicación y transacciones locales.

DA-02. Base de datos relacional con restricciones UNIQUE, CHECK y FK para garantizar integridad.

DA-03. Reserva de cupos mediante actualización condicional dentro de la transacción de matrícula.

DA-04. Generación síncrona del asiento en la misma transacción que confirma el movimiento de caja. UUID de transacción como clave de idempotencia.

DA-05. API REST de solo lectura para consulta académica, mediante DTO versionados y separación de estado y valor de calificación.

DA-06. Estados explícitos de calificaciones, nota final y actas. Rectificaciones centralizadas y auditadas.

DA-07. Autorización centralizada por perfil y módulo. Auditoría de cambios en la misma transacción que ejecuta la operación.

Todas las decisiones deberán quedar documentadas y relacionadas con los requerimientos correspondientes.

Precisiones de preparaci?n: PostgreSQL 16; TIMESTAMPTZ/Instant para registros temporales; configuración evaluativa versionada; extensiones de FK compuestas para matrícula y evaluación. Son decisiones técnicas de preparaci?n y no citas literales de la SDD.
