# Precisiones respecto al modelo consolidado

Las siguientes decisiones de preparacion son precisiones tecnicas; no se presentan como citas literales de la SDD original.

- Cada usuario puede tener un vinculo opcional unico a estudiante o docente; los perfiles administrativos no requieren catalogo academico y no se deduce identidad por correo.
- `detalle_matricula` incorpora estudiante y periodo en claves foraneas compuestas para asegurar coherencia con cabecera y grupo.
- La evaluacion se versiona de manera inmutable; componentes conservan grupo y version historica.
- Rectificaciones distinguen nota de componente o final mediante dos FK opcionales con CHECK exclusivo, sin referencia polimorfica.
- Un acta cerrada permanece cerrada; una rectificacion deja nota final pendiente de recalculo y republicacion, sin reapertura ordinaria.
- Consumidor API tiene hash de credencial; el registro de consulta acepta consumidor nulo ante fallo de autenticacion y conserva ID de solicitud y estado HTTP, nunca tokens.
- Comprobante y asiento se vinculan de forma unica a transaccion de caja; el servicio financiero coordina operacion, comprobante, asiento y auditoria en una transaccion local.
- Registros temporales usan TIMESTAMPTZ; fechas DATE y horas TIME.
- El esquema V1/V2 expresa integridad declarativa; reglas entre filas (pesos, balance, capacidad y conflictos) quedan en servicios transaccionales y pruebas.
