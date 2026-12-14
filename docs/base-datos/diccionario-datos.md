# Diccionario de datos

Generado desde el esquema PostgreSQL aplicado por Flyway. Tipos y nulabilidad reflejan la base; `DEFAULT` indica el valor definido por PostgreSQL. `NOT NULL` no equivale a validación de negocio. Propietarios según la distribución del equipo.

## `acta` — Carlos

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_acta` | `integer` | no | `—` |
| `id_grupo` | `integer` | no | `—` |
| `estado` | `varchar(10)` | no | `—` |
| `fecha_cierre` | `timestamptz` | sí | `—` |
| `id_configuracion` | `integer` | sí | `—` |

| Restricción | Definición |
|---|---|
| `acta_estado_check` | `CHECK (((estado)::text = ANY ((ARRAY['ABIERTA'::character varying, 'CERRADA'::character varying])::text[])))` |
| `acta_id_grupo_fkey` | `FOREIGN KEY (id_grupo) REFERENCES grupo(id_grupo)` |
| `fk_acta_configuracion_grupo` | `FOREIGN KEY (id_configuracion, id_grupo) REFERENCES configuracion_evaluacion(id_configuracion, id_grupo)` |
| `acta_pkey` | `PRIMARY KEY (id_acta)` |
| `acta_id_grupo_key` | `UNIQUE (id_grupo)` |

| Índice | Definición |
|---|---|
| `acta_id_grupo_key` | `CREATE UNIQUE INDEX acta_id_grupo_key ON public.acta USING btree (id_grupo)` |
| `acta_pkey` | `CREATE UNIQUE INDEX acta_pkey ON public.acta USING btree (id_acta)` |

## `asiento` — Carlos

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_asiento` | `integer` | no | `—` |
| `numero` | `varchar(20)` | no | `—` |
| `id_transaccion` | `uuid` | no | `—` |
| `fecha` | `timestamptz` | no | `now()` |
| `referencia` | `varchar(120)` | no | `—` |

| Restricción | Definición |
|---|---|
| `asiento_id_transaccion_fkey` | `FOREIGN KEY (id_transaccion) REFERENCES transaccion_caja(id_transaccion)` |
| `asiento_pkey` | `PRIMARY KEY (id_asiento)` |
| `asiento_id_transaccion_key` | `UNIQUE (id_transaccion)` |
| `asiento_numero_key` | `UNIQUE (numero)` |

| Índice | Definición |
|---|---|
| `asiento_id_transaccion_key` | `CREATE UNIQUE INDEX asiento_id_transaccion_key ON public.asiento USING btree (id_transaccion)` |
| `asiento_numero_key` | `CREATE UNIQUE INDEX asiento_numero_key ON public.asiento USING btree (numero)` |
| `asiento_pkey` | `CREATE UNIQUE INDEX asiento_pkey ON public.asiento USING btree (id_asiento)` |

## `asignacion_docente` — Juan

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_asignacion` | `integer` | no | `—` |
| `id_grupo` | `integer` | no | `—` |
| `id_docente` | `varchar(20)` | no | `—` |
| `rol` | `varchar(40)` | no | `—` |
| `vigencia_inicio` | `date` | no | `—` |
| `vigencia_fin` | `date` | no | `—` |

| Restricción | Definición |
|---|---|
| `asignacion_docente_check` | `CHECK ((vigencia_fin >= vigencia_inicio))` |
| `asignacion_docente_id_docente_fkey` | `FOREIGN KEY (id_docente) REFERENCES docente(id_docente)` |
| `asignacion_docente_id_grupo_fkey` | `FOREIGN KEY (id_grupo) REFERENCES grupo(id_grupo)` |
| `asignacion_docente_pkey` | `PRIMARY KEY (id_asignacion)` |
| `asignacion_docente_id_grupo_id_docente_vigencia_inicio_key` | `UNIQUE (id_grupo, id_docente, vigencia_inicio)` |

| Índice | Definición |
|---|---|
| `asignacion_docente_id_grupo_id_docente_vigencia_inicio_key` | `CREATE UNIQUE INDEX asignacion_docente_id_grupo_id_docente_vigencia_inicio_key ON public.asignacion_docente USING btree (id_grupo, id_docente, vigencia_inicio)` |
| `asignacion_docente_pkey` | `CREATE UNIQUE INDEX asignacion_docente_pkey ON public.asignacion_docente USING btree (id_asignacion)` |
| `ix_asignacion_docente_docente` | `CREATE INDEX ix_asignacion_docente_docente ON public.asignacion_docente USING btree (id_docente)` |

## `asignatura` — Juan

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_asignatura` | `integer` | no | `—` |
| `id_nivel` | `integer` | no | `—` |
| `codigo` | `varchar(15)` | no | `—` |
| `nombre` | `varchar(100)` | no | `—` |
| `carga_horaria` | `integer` | no | `—` |

| Restricción | Definición |
|---|---|
| `asignatura_carga_horaria_check` | `CHECK ((carga_horaria > 0))` |
| `asignatura_id_nivel_fkey` | `FOREIGN KEY (id_nivel) REFERENCES nivel(id_nivel)` |
| `asignatura_pkey` | `PRIMARY KEY (id_asignatura)` |
| `asignatura_codigo_key` | `UNIQUE (codigo)` |

| Índice | Definición |
|---|---|
| `asignatura_codigo_key` | `CREATE UNIQUE INDEX asignatura_codigo_key ON public.asignatura USING btree (codigo)` |
| `asignatura_pkey` | `CREATE UNIQUE INDEX asignatura_pkey ON public.asignatura USING btree (id_asignatura)` |

## `auditoria` — Pedro

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_auditoria` | `bigint` | no | `—` |
| `id_usuario` | `integer` | sí | `—` |
| `fecha` | `timestamptz` | no | `now()` |
| `operacion` | `varchar(30)` | no | `—` |
| `entidad` | `varchar(60)` | no | `—` |
| `id_registro` | `varchar(80)` | no | `—` |

| Restricción | Definición |
|---|---|
| `auditoria_id_usuario_fkey` | `FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)` |
| `auditoria_pkey` | `PRIMARY KEY (id_auditoria)` |

| Índice | Definición |
|---|---|
| `auditoria_pkey` | `CREATE UNIQUE INDEX auditoria_pkey ON public.auditoria USING btree (id_auditoria)` |
| `ix_auditoria_entidad_registro` | `CREATE INDEX ix_auditoria_entidad_registro ON public.auditoria USING btree (entidad, id_registro)` |

## `calificacion` — Carlos

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_calificacion` | `integer` | no | `—` |
| `id_detalle` | `integer` | no | `—` |
| `id_grupo` | `integer` | no | `—` |
| `id_componente` | `integer` | no | `—` |
| `valor` | `numeric(5,2)` | sí | `—` |
| `estado` | `varchar(30)` | no | `—` |
| `id_configuracion` | `integer` | no | `—` |

| Restricción | Definición |
|---|---|
| `calificacion_check` | `CHECK (((((estado)::text = 'no_registrada'::text) AND (valor IS NULL)) OR (((estado)::text = ANY ((ARRAY['registrada_no_publicada'::character varying, 'publicada'::character varying])::text[])) AND (valor IS NOT NULL))))` |
| `calificacion_estado_check` | `CHECK (((estado)::text = ANY ((ARRAY['no_registrada'::character varying, 'registrada_no_publicada'::character varying, 'publicada'::character varying])::text[])))` |
| `calificacion_id_componente_id_grupo_fkey` | `FOREIGN KEY (id_componente, id_grupo) REFERENCES componente_evaluacion(id_componente, id_grupo)` |
| `calificacion_id_detalle_id_grupo_fkey` | `FOREIGN KEY (id_detalle, id_grupo) REFERENCES detalle_matricula(id_detalle, id_grupo)` |
| `fk_calificacion_componente_configuracion` | `FOREIGN KEY (id_componente, id_grupo, id_configuracion) REFERENCES componente_evaluacion(id_componente, id_grupo, id_configuracion)` |
| `fk_calificacion_configuracion_grupo` | `FOREIGN KEY (id_configuracion, id_grupo) REFERENCES configuracion_evaluacion(id_configuracion, id_grupo)` |
| `calificacion_pkey` | `PRIMARY KEY (id_calificacion)` |
| `calificacion_id_detalle_id_componente_key` | `UNIQUE (id_detalle, id_componente)` |

| Índice | Definición |
|---|---|
| `calificacion_id_detalle_id_componente_key` | `CREATE UNIQUE INDEX calificacion_id_detalle_id_componente_key ON public.calificacion USING btree (id_detalle, id_componente)` |
| `calificacion_pkey` | `CREATE UNIQUE INDEX calificacion_pkey ON public.calificacion USING btree (id_calificacion)` |

## `certificado` — Mateo

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_certificado` | `integer` | no | `—` |
| `id_estudiante` | `varchar(20)` | no | `—` |
| `id_periodo` | `integer` | no | `—` |
| `codigo_verificacion` | `varchar(40)` | no | `—` |
| `fecha_emision` | `timestamptz` | no | `now()` |

| Restricción | Definición |
|---|---|
| `certificado_id_estudiante_fkey` | `FOREIGN KEY (id_estudiante) REFERENCES estudiante(id_estudiante)` |
| `certificado_id_periodo_fkey` | `FOREIGN KEY (id_periodo) REFERENCES periodo_lectivo(id_periodo)` |
| `certificado_pkey` | `PRIMARY KEY (id_certificado)` |
| `certificado_codigo_verificacion_key` | `UNIQUE (codigo_verificacion)` |

| Índice | Definición |
|---|---|
| `certificado_codigo_verificacion_key` | `CREATE UNIQUE INDEX certificado_codigo_verificacion_key ON public.certificado USING btree (codigo_verificacion)` |
| `certificado_pkey` | `CREATE UNIQUE INDEX certificado_pkey ON public.certificado USING btree (id_certificado)` |

## `componente_evaluacion` — Carlos

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_componente` | `integer` | no | `—` |
| `id_configuracion` | `integer` | no | `—` |
| `id_grupo` | `integer` | no | `—` |
| `nombre` | `varchar(60)` | no | `—` |
| `peso` | `numeric(5,2)` | no | `—` |

| Restricción | Definición |
|---|---|
| `componente_evaluacion_peso_check` | `CHECK (((peso >= (0)::numeric) AND (peso <= (100)::numeric)))` |
| `componente_evaluacion_id_configuracion_fkey` | `FOREIGN KEY (id_configuracion) REFERENCES configuracion_evaluacion(id_configuracion)` |
| `componente_evaluacion_id_configuracion_id_grupo_fkey` | `FOREIGN KEY (id_configuracion, id_grupo) REFERENCES configuracion_evaluacion(id_configuracion, id_grupo)` |
| `componente_evaluacion_id_grupo_fkey` | `FOREIGN KEY (id_grupo) REFERENCES grupo(id_grupo)` |
| `componente_evaluacion_pkey` | `PRIMARY KEY (id_componente)` |
| `componente_evaluacion_id_componente_id_grupo_key` | `UNIQUE (id_componente, id_grupo)` |
| `uq_componente_grupo_config` | `UNIQUE (id_componente, id_grupo, id_configuracion)` |

| Índice | Definición |
|---|---|
| `componente_evaluacion_id_componente_id_grupo_key` | `CREATE UNIQUE INDEX componente_evaluacion_id_componente_id_grupo_key ON public.componente_evaluacion USING btree (id_componente, id_grupo)` |
| `componente_evaluacion_pkey` | `CREATE UNIQUE INDEX componente_evaluacion_pkey ON public.componente_evaluacion USING btree (id_componente)` |
| `uq_componente_grupo_config` | `CREATE UNIQUE INDEX uq_componente_grupo_config ON public.componente_evaluacion USING btree (id_componente, id_grupo, id_configuracion)` |

## `comprobante` — Mateo

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_comprobante` | `integer` | no | `—` |
| `numero` | `varchar(20)` | no | `—` |
| `id_transaccion` | `uuid` | no | `—` |
| `id_estudiante` | `varchar(20)` | sí | `—` |
| `adquirente` | `varchar(120)` | no | `—` |
| `fecha` | `timestamptz` | no | `now()` |
| `total` | `numeric(10,2)` | no | `—` |
| `estado` | `varchar(10)` | no | `—` |

| Restricción | Definición |
|---|---|
| `comprobante_estado_check` | `CHECK (((estado)::text = ANY ((ARRAY['EMITIDO'::character varying, 'ANULADO'::character varying])::text[])))` |
| `comprobante_total_check` | `CHECK ((total >= (0)::numeric))` |
| `comprobante_id_estudiante_fkey` | `FOREIGN KEY (id_estudiante) REFERENCES estudiante(id_estudiante)` |
| `comprobante_id_transaccion_fkey` | `FOREIGN KEY (id_transaccion) REFERENCES transaccion_caja(id_transaccion)` |
| `comprobante_pkey` | `PRIMARY KEY (id_comprobante)` |
| `comprobante_id_transaccion_key` | `UNIQUE (id_transaccion)` |
| `comprobante_numero_key` | `UNIQUE (numero)` |

| Índice | Definición |
|---|---|
| `comprobante_id_transaccion_key` | `CREATE UNIQUE INDEX comprobante_id_transaccion_key ON public.comprobante USING btree (id_transaccion)` |
| `comprobante_numero_key` | `CREATE UNIQUE INDEX comprobante_numero_key ON public.comprobante USING btree (numero)` |
| `comprobante_pkey` | `CREATE UNIQUE INDEX comprobante_pkey ON public.comprobante USING btree (id_comprobante)` |

## `configuracion_evaluacion` — Carlos

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_configuracion` | `integer` | no | `—` |
| `id_grupo` | `integer` | no | `—` |
| `version` | `integer` | no | `—` |
| `escala_min` | `numeric(5,2)` | no | `—` |
| `escala_max` | `numeric(5,2)` | no | `—` |
| `id_usuario` | `integer` | no | `—` |
| `creada_en` | `timestamptz` | no | `now()` |
| `activa` | `boolean` | no | `—` |

| Restricción | Definición |
|---|---|
| `configuracion_evaluacion_check` | `CHECK ((escala_min < escala_max))` |
| `configuracion_evaluacion_version_check` | `CHECK ((version > 0))` |
| `configuracion_evaluacion_id_grupo_fkey` | `FOREIGN KEY (id_grupo) REFERENCES grupo(id_grupo)` |
| `configuracion_evaluacion_id_usuario_fkey` | `FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)` |
| `configuracion_evaluacion_pkey` | `PRIMARY KEY (id_configuracion)` |
| `configuracion_evaluacion_id_configuracion_id_grupo_key` | `UNIQUE (id_configuracion, id_grupo)` |
| `configuracion_evaluacion_id_grupo_version_key` | `UNIQUE (id_grupo, version)` |

| Índice | Definición |
|---|---|
| `configuracion_evaluacion_id_configuracion_id_grupo_key` | `CREATE UNIQUE INDEX configuracion_evaluacion_id_configuracion_id_grupo_key ON public.configuracion_evaluacion USING btree (id_configuracion, id_grupo)` |
| `configuracion_evaluacion_id_grupo_version_key` | `CREATE UNIQUE INDEX configuracion_evaluacion_id_grupo_version_key ON public.configuracion_evaluacion USING btree (id_grupo, version)` |
| `configuracion_evaluacion_pkey` | `CREATE UNIQUE INDEX configuracion_evaluacion_pkey ON public.configuracion_evaluacion USING btree (id_configuracion)` |
| `uq_configuracion_evaluacion_activa_grupo` | `CREATE UNIQUE INDEX uq_configuracion_evaluacion_activa_grupo ON public.configuracion_evaluacion USING btree (id_grupo) WHERE activa` |

## `consumidor_api` — Pedro / Carlos

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_consumidor` | `integer` | no | `—` |
| `identificador` | `varchar(40)` | no | `—` |
| `nombre` | `varchar(100)` | no | `—` |
| `activo` | `boolean` | no | `true` |
| `hash_credencial` | `varchar(255)` | no | `—` |
| `permite_consulta_academica` | `boolean` | no | `false` |

| Restricción | Definición |
|---|---|
| `consumidor_api_pkey` | `PRIMARY KEY (id_consumidor)` |
| `consumidor_api_identificador_key` | `UNIQUE (identificador)` |

| Índice | Definición |
|---|---|
| `consumidor_api_identificador_key` | `CREATE UNIQUE INDEX consumidor_api_identificador_key ON public.consumidor_api USING btree (identificador)` |
| `consumidor_api_pkey` | `CREATE UNIQUE INDEX consumidor_api_pkey ON public.consumidor_api USING btree (id_consumidor)` |

## `cuenta_contable` — Mateo

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_cuenta` | `integer` | no | `—` |
| `codigo` | `varchar(20)` | no | `—` |
| `nombre` | `varchar(100)` | no | `—` |
| `activa` | `boolean` | no | `true` |

| Restricción | Definición |
|---|---|
| `cuenta_contable_pkey` | `PRIMARY KEY (id_cuenta)` |
| `cuenta_contable_codigo_key` | `UNIQUE (codigo)` |

| Índice | Definición |
|---|---|
| `cuenta_contable_codigo_key` | `CREATE UNIQUE INDEX cuenta_contable_codigo_key ON public.cuenta_contable USING btree (codigo)` |
| `cuenta_contable_pkey` | `CREATE UNIQUE INDEX cuenta_contable_pkey ON public.cuenta_contable USING btree (id_cuenta)` |

## `detalle_matricula` — Pedro

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_detalle` | `integer` | no | `—` |
| `id_matricula` | `integer` | no | `—` |
| `id_estudiante` | `varchar(20)` | no | `—` |
| `id_periodo` | `integer` | no | `—` |
| `id_grupo` | `integer` | no | `—` |

| Restricción | Definición |
|---|---|
| `detalle_matricula_id_grupo_id_periodo_fkey` | `FOREIGN KEY (id_grupo, id_periodo) REFERENCES grupo(id_grupo, id_periodo)` |
| `detalle_matricula_id_matricula_id_estudiante_id_periodo_fkey` | `FOREIGN KEY (id_matricula, id_estudiante, id_periodo) REFERENCES matricula(id_matricula, id_estudiante, id_periodo)` |
| `detalle_matricula_pkey` | `PRIMARY KEY (id_detalle)` |
| `detalle_matricula_id_detalle_id_grupo_key` | `UNIQUE (id_detalle, id_grupo)` |
| `detalle_matricula_id_estudiante_id_grupo_key` | `UNIQUE (id_estudiante, id_grupo)` |

| Índice | Definición |
|---|---|
| `detalle_matricula_id_detalle_id_grupo_key` | `CREATE UNIQUE INDEX detalle_matricula_id_detalle_id_grupo_key ON public.detalle_matricula USING btree (id_detalle, id_grupo)` |
| `detalle_matricula_id_estudiante_id_grupo_key` | `CREATE UNIQUE INDEX detalle_matricula_id_estudiante_id_grupo_key ON public.detalle_matricula USING btree (id_estudiante, id_grupo)` |
| `detalle_matricula_pkey` | `CREATE UNIQUE INDEX detalle_matricula_pkey ON public.detalle_matricula USING btree (id_detalle)` |
| `ix_detalle_matricula` | `CREATE INDEX ix_detalle_matricula ON public.detalle_matricula USING btree (id_matricula)` |

## `docente` — Juan

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_docente` | `varchar(20)` | no | `—` |
| `nombres` | `varchar(80)` | no | `—` |
| `apellidos` | `varchar(80)` | no | `—` |
| `correo` | `varchar(120)` | no | `—` |
| `estado` | `varchar(10)` | no | `—` |
| `area_academica` | `varchar(80)` | no | `—` |
| `cedula` | `varchar(10)` | sí | `—` |

| Restricción | Definición |
|---|---|
| `docente_estado_check` | `CHECK (((estado)::text = ANY ((ARRAY['ACTIVO'::character varying, 'INACTIVO'::character varying])::text[])))` |
| `docente_pkey` | `PRIMARY KEY (id_docente)` |
| `docente_cedula_key` | `UNIQUE (cedula)` |

| Índice | Definición |
|---|---|
| `docente_cedula_key` | `CREATE UNIQUE INDEX docente_cedula_key ON public.docente USING btree (cedula)` |
| `docente_pkey` | `CREATE UNIQUE INDEX docente_pkey ON public.docente USING btree (id_docente)` |

## `espacio` — Juan

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_espacio` | `integer` | no | `—` |
| `codigo` | `varchar(15)` | no | `—` |
| `capacidad` | `integer` | no | `—` |
| `activo` | `boolean` | no | `true` |

| Restricción | Definición |
|---|---|
| `espacio_capacidad_check` | `CHECK ((capacidad > 0))` |
| `espacio_pkey` | `PRIMARY KEY (id_espacio)` |
| `espacio_codigo_key` | `UNIQUE (codigo)` |

| Índice | Definición |
|---|---|
| `espacio_codigo_key` | `CREATE UNIQUE INDEX espacio_codigo_key ON public.espacio USING btree (codigo)` |
| `espacio_pkey` | `CREATE UNIQUE INDEX espacio_pkey ON public.espacio USING btree (id_espacio)` |

## `estudiante` — Juan

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_estudiante` | `varchar(20)` | no | `—` |
| `nombres` | `varchar(80)` | no | `—` |
| `apellidos` | `varchar(80)` | no | `—` |
| `fecha_nacimiento` | `date` | no | `—` |
| `correo` | `varchar(120)` | sí | `—` |
| `telefono` | `varchar(20)` | sí | `—` |
| `cedula` | `varchar(10)` | sí | `—` |
| `tipo_documento` | `varchar(15)` | sí | `—` |
| `numero_documento` | `varchar(30)` | sí | `—` |

| Restricción | Definición |
|---|---|
| `estudiante_check` | `CHECK ((((correo IS NOT NULL) AND (btrim((correo)::text) <> ''::text)) OR ((telefono IS NOT NULL) AND (btrim((telefono)::text) <> ''::text))))` |
| `estudiante_check1` | `CHECK (((cedula IS NOT NULL) OR ((tipo_documento IS NOT NULL) AND (numero_documento IS NOT NULL))))` |
| `estudiante_pkey` | `PRIMARY KEY (id_estudiante)` |
| `estudiante_cedula_key` | `UNIQUE (cedula)` |
| `estudiante_tipo_documento_numero_documento_key` | `UNIQUE (tipo_documento, numero_documento)` |

| Índice | Definición |
|---|---|
| `estudiante_cedula_key` | `CREATE UNIQUE INDEX estudiante_cedula_key ON public.estudiante USING btree (cedula)` |
| `estudiante_pkey` | `CREATE UNIQUE INDEX estudiante_pkey ON public.estudiante USING btree (id_estudiante)` |
| `estudiante_tipo_documento_numero_documento_key` | `CREATE UNIQUE INDEX estudiante_tipo_documento_numero_documento_key ON public.estudiante USING btree (tipo_documento, numero_documento)` |

## `grupo` — Juan / Carlos

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_grupo` | `integer` | no | `—` |
| `id_asignatura` | `integer` | no | `—` |
| `id_periodo` | `integer` | no | `—` |
| `codigo` | `varchar(10)` | no | `—` |
| `modalidad` | `varchar(12)` | no | `—` |
| `cupo` | `integer` | no | `—` |
| `cupos_disponibles` | `integer` | no | `—` |
| `escala_min` | `numeric(5,2)` | sí | `—` |
| `escala_max` | `numeric(5,2)` | sí | `—` |
| `version_evaluacion` | `integer` | no | `0` |

| Restricción | Definición |
|---|---|
| `ck_grupo_escala_pareja` | `CHECK ((((escala_min IS NULL) AND (escala_max IS NULL)) OR ((escala_min IS NOT NULL) AND (escala_max IS NOT NULL) AND (escala_min < escala_max))))` |
| `grupo_check` | `CHECK (((cupos_disponibles >= 0) AND (cupos_disponibles <= cupo)))` |
| `grupo_cupo_check` | `CHECK ((cupo > 0))` |
| `grupo_modalidad_check` | `CHECK (((modalidad)::text = ANY ((ARRAY['PRESENCIAL'::character varying, 'VIRTUAL'::character varying, 'HIBRIDA'::character varying])::text[])))` |
| `grupo_version_evaluacion_check` | `CHECK ((version_evaluacion >= 0))` |
| `grupo_id_asignatura_fkey` | `FOREIGN KEY (id_asignatura) REFERENCES asignatura(id_asignatura)` |
| `grupo_id_periodo_fkey` | `FOREIGN KEY (id_periodo) REFERENCES periodo_lectivo(id_periodo)` |
| `grupo_pkey` | `PRIMARY KEY (id_grupo)` |
| `grupo_id_asignatura_id_periodo_codigo_key` | `UNIQUE (id_asignatura, id_periodo, codigo)` |
| `grupo_id_grupo_id_periodo_key` | `UNIQUE (id_grupo, id_periodo)` |

| Índice | Definición |
|---|---|
| `grupo_id_asignatura_id_periodo_codigo_key` | `CREATE UNIQUE INDEX grupo_id_asignatura_id_periodo_codigo_key ON public.grupo USING btree (id_asignatura, id_periodo, codigo)` |
| `grupo_id_grupo_id_periodo_key` | `CREATE UNIQUE INDEX grupo_id_grupo_id_periodo_key ON public.grupo USING btree (id_grupo, id_periodo)` |
| `grupo_pkey` | `CREATE UNIQUE INDEX grupo_pkey ON public.grupo USING btree (id_grupo)` |
| `ix_grupo_periodo` | `CREATE INDEX ix_grupo_periodo ON public.grupo USING btree (id_periodo)` |

## `linea_asiento` — Carlos

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_linea` | `integer` | no | `—` |
| `id_asiento` | `integer` | no | `—` |
| `id_cuenta` | `integer` | no | `—` |
| `debito` | `numeric(10,2)` | no | `0` |
| `credito` | `numeric(10,2)` | no | `0` |

| Restricción | Definición |
|---|---|
| `linea_asiento_check` | `CHECK ((((debito > (0)::numeric) AND (credito = (0)::numeric)) OR ((credito > (0)::numeric) AND (debito = (0)::numeric))))` |
| `linea_asiento_credito_check` | `CHECK ((credito >= (0)::numeric))` |
| `linea_asiento_debito_check` | `CHECK ((debito >= (0)::numeric))` |
| `linea_asiento_id_asiento_fkey` | `FOREIGN KEY (id_asiento) REFERENCES asiento(id_asiento)` |
| `linea_asiento_id_cuenta_fkey` | `FOREIGN KEY (id_cuenta) REFERENCES cuenta_contable(id_cuenta)` |
| `linea_asiento_pkey` | `PRIMARY KEY (id_linea)` |

| Índice | Definición |
|---|---|
| `linea_asiento_pkey` | `CREATE UNIQUE INDEX linea_asiento_pkey ON public.linea_asiento USING btree (id_linea)` |

## `linea_comprobante` — Mateo

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_linea` | `integer` | no | `—` |
| `id_comprobante` | `integer` | no | `—` |
| `id_rubro` | `integer` | sí | `—` |
| `concepto` | `varchar(120)` | no | `—` |
| `valor` | `numeric(10,2)` | no | `—` |

| Restricción | Definición |
|---|---|
| `linea_comprobante_valor_check` | `CHECK ((valor >= (0)::numeric))` |
| `linea_comprobante_id_comprobante_fkey` | `FOREIGN KEY (id_comprobante) REFERENCES comprobante(id_comprobante)` |
| `linea_comprobante_id_rubro_fkey` | `FOREIGN KEY (id_rubro) REFERENCES rubro(id_rubro)` |
| `linea_comprobante_pkey` | `PRIMARY KEY (id_linea)` |

| Índice | Definición |
|---|---|
| `linea_comprobante_pkey` | `CREATE UNIQUE INDEX linea_comprobante_pkey ON public.linea_comprobante USING btree (id_linea)` |

## `mapeo_contable` — Carlos

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_mapeo` | `integer` | no | `—` |
| `tipo` | `varchar(20)` | no | `—` |
| `concepto` | `varchar(60)` | no | `—` |
| `id_cuenta_debito` | `integer` | no | `—` |
| `id_cuenta_credito` | `integer` | no | `—` |

| Restricción | Definición |
|---|---|
| `mapeo_contable_id_cuenta_credito_fkey` | `FOREIGN KEY (id_cuenta_credito) REFERENCES cuenta_contable(id_cuenta)` |
| `mapeo_contable_id_cuenta_debito_fkey` | `FOREIGN KEY (id_cuenta_debito) REFERENCES cuenta_contable(id_cuenta)` |
| `mapeo_contable_pkey` | `PRIMARY KEY (id_mapeo)` |
| `mapeo_contable_tipo_concepto_key` | `UNIQUE (tipo, concepto)` |

| Índice | Definición |
|---|---|
| `mapeo_contable_pkey` | `CREATE UNIQUE INDEX mapeo_contable_pkey ON public.mapeo_contable USING btree (id_mapeo)` |
| `mapeo_contable_tipo_concepto_key` | `CREATE UNIQUE INDEX mapeo_contable_tipo_concepto_key ON public.mapeo_contable USING btree (tipo, concepto)` |

## `matricula` — Pedro

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_matricula` | `integer` | no | `—` |
| `numero` | `varchar(20)` | no | `—` |
| `id_estudiante` | `varchar(20)` | no | `—` |
| `id_periodo` | `integer` | no | `—` |
| `id_usuario` | `integer` | no | `—` |
| `fecha` | `date` | no | `—` |

| Restricción | Definición |
|---|---|
| `matricula_id_estudiante_fkey` | `FOREIGN KEY (id_estudiante) REFERENCES estudiante(id_estudiante)` |
| `matricula_id_periodo_fkey` | `FOREIGN KEY (id_periodo) REFERENCES periodo_lectivo(id_periodo)` |
| `matricula_id_usuario_fkey` | `FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)` |
| `matricula_pkey` | `PRIMARY KEY (id_matricula)` |
| `matricula_id_matricula_id_estudiante_id_periodo_key` | `UNIQUE (id_matricula, id_estudiante, id_periodo)` |
| `matricula_numero_key` | `UNIQUE (numero)` |
| `uq_matricula_periodo` | `UNIQUE (id_matricula, id_periodo)` |

| Índice | Definición |
|---|---|
| `matricula_id_matricula_id_estudiante_id_periodo_key` | `CREATE UNIQUE INDEX matricula_id_matricula_id_estudiante_id_periodo_key ON public.matricula USING btree (id_matricula, id_estudiante, id_periodo)` |
| `matricula_numero_key` | `CREATE UNIQUE INDEX matricula_numero_key ON public.matricula USING btree (numero)` |
| `matricula_pkey` | `CREATE UNIQUE INDEX matricula_pkey ON public.matricula USING btree (id_matricula)` |
| `uq_matricula_periodo` | `CREATE UNIQUE INDEX uq_matricula_periodo ON public.matricula USING btree (id_matricula, id_periodo)` |

## `matricula_rubro` — Pedro / Mateo

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_matricula` | `integer` | no | `—` |
| `id_rubro` | `integer` | no | `—` |
| `importe_aplicado` | `numeric(10,2)` | no | `—` |
| `id_periodo` | `integer` | no | `—` |

| Restricción | Definición |
|---|---|
| `matricula_rubro_importe_aplicado_check` | `CHECK ((importe_aplicado >= (0)::numeric))` |
| `fk_matricula_rubro_matricula_periodo` | `FOREIGN KEY (id_matricula, id_periodo) REFERENCES matricula(id_matricula, id_periodo)` |
| `fk_matricula_rubro_rubro_periodo` | `FOREIGN KEY (id_rubro, id_periodo) REFERENCES rubro(id_rubro, id_periodo)` |
| `matricula_rubro_id_matricula_fkey` | `FOREIGN KEY (id_matricula) REFERENCES matricula(id_matricula)` |
| `matricula_rubro_id_rubro_fkey` | `FOREIGN KEY (id_rubro) REFERENCES rubro(id_rubro)` |
| `matricula_rubro_pkey` | `PRIMARY KEY (id_matricula, id_rubro)` |

| Índice | Definición |
|---|---|
| `matricula_rubro_pkey` | `CREATE UNIQUE INDEX matricula_rubro_pkey ON public.matricula_rubro USING btree (id_matricula, id_rubro)` |

## `nivel` — Juan

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_nivel` | `integer` | no | `—` |
| `id_plan` | `integer` | no | `—` |
| `numero` | `smallint` | no | `—` |
| `nombre` | `varchar(40)` | no | `—` |

| Restricción | Definición |
|---|---|
| `nivel_numero_check` | `CHECK ((numero > 0))` |
| `nivel_id_plan_fkey` | `FOREIGN KEY (id_plan) REFERENCES plan_estudio(id_plan)` |
| `nivel_pkey` | `PRIMARY KEY (id_nivel)` |
| `nivel_id_nivel_id_plan_key` | `UNIQUE (id_nivel, id_plan)` |
| `nivel_id_plan_numero_key` | `UNIQUE (id_plan, numero)` |

| Índice | Definición |
|---|---|
| `nivel_id_nivel_id_plan_key` | `CREATE UNIQUE INDEX nivel_id_nivel_id_plan_key ON public.nivel USING btree (id_nivel, id_plan)` |
| `nivel_id_plan_numero_key` | `CREATE UNIQUE INDEX nivel_id_plan_numero_key ON public.nivel USING btree (id_plan, numero)` |
| `nivel_pkey` | `CREATE UNIQUE INDEX nivel_pkey ON public.nivel USING btree (id_nivel)` |

## `nota_final` — Carlos

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_detalle` | `integer` | no | `—` |
| `valor` | `numeric(5,2)` | sí | `—` |
| `estado` | `varchar(30)` | no | `—` |
| `fecha_calculo` | `timestamptz` | sí | `—` |
| `id_grupo` | `integer` | no | `—` |
| `id_configuracion` | `integer` | sí | `—` |

| Restricción | Definición |
|---|---|
| `nota_final_check` | `CHECK (((((estado)::text = 'no_registrada'::text) AND (valor IS NULL)) OR (((estado)::text = ANY ((ARRAY['registrada_no_publicada'::character varying, 'publicada'::character varying])::text[])) AND (valor IS NOT NULL))))` |
| `nota_final_estado_check` | `CHECK (((estado)::text = ANY ((ARRAY['no_registrada'::character varying, 'registrada_no_publicada'::character varying, 'publicada'::character varying])::text[])))` |
| `fk_nota_final_configuracion_grupo` | `FOREIGN KEY (id_configuracion, id_grupo) REFERENCES configuracion_evaluacion(id_configuracion, id_grupo)` |
| `fk_nota_final_detalle_grupo` | `FOREIGN KEY (id_detalle, id_grupo) REFERENCES detalle_matricula(id_detalle, id_grupo)` |
| `nota_final_id_detalle_fkey` | `FOREIGN KEY (id_detalle) REFERENCES detalle_matricula(id_detalle)` |
| `nota_final_pkey` | `PRIMARY KEY (id_detalle)` |

| Índice | Definición |
|---|---|
| `nota_final_pkey` | `CREATE UNIQUE INDEX nota_final_pkey ON public.nota_final USING btree (id_detalle)` |

## `parametro_sistema` — Carlos / Mateo

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_parametro` | `integer` | no | `—` |
| `id_usuario` | `integer` | no | `—` |
| `ambito` | `varchar(40)` | no | `—` |
| `clave` | `varchar(60)` | no | `—` |
| `valor` | `text` | no | `—` |
| `version` | `integer` | no | `—` |
| `fecha` | `timestamptz` | no | `now()` |

| Restricción | Definición |
|---|---|
| `parametro_sistema_version_check` | `CHECK ((version > 0))` |
| `parametro_sistema_id_usuario_fkey` | `FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)` |
| `parametro_sistema_pkey` | `PRIMARY KEY (id_parametro)` |
| `parametro_sistema_ambito_clave_version_key` | `UNIQUE (ambito, clave, version)` |

| Índice | Definición |
|---|---|
| `parametro_sistema_ambito_clave_version_key` | `CREATE UNIQUE INDEX parametro_sistema_ambito_clave_version_key ON public.parametro_sistema USING btree (ambito, clave, version)` |
| `parametro_sistema_pkey` | `CREATE UNIQUE INDEX parametro_sistema_pkey ON public.parametro_sistema USING btree (id_parametro)` |

## `perfil` — Pedro

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_perfil` | `integer` | no | `—` |
| `nombre` | `varchar(40)` | no | `—` |

| Restricción | Definición |
|---|---|
| `perfil_pkey` | `PRIMARY KEY (id_perfil)` |
| `perfil_nombre_key` | `UNIQUE (nombre)` |

| Índice | Definición |
|---|---|
| `perfil_nombre_key` | `CREATE UNIQUE INDEX perfil_nombre_key ON public.perfil USING btree (nombre)` |
| `perfil_pkey` | `CREATE UNIQUE INDEX perfil_pkey ON public.perfil USING btree (id_perfil)` |

## `periodo_lectivo` — Juan

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_periodo` | `integer` | no | `—` |
| `codigo` | `varchar(15)` | no | `—` |
| `fecha_inicio` | `date` | no | `—` |
| `fecha_fin` | `date` | no | `—` |
| `estado` | `varchar(10)` | no | `—` |

| Restricción | Definición |
|---|---|
| `periodo_lectivo_check` | `CHECK ((fecha_fin >= fecha_inicio))` |
| `periodo_lectivo_estado_check` | `CHECK (((estado)::text = ANY ((ARRAY['ACTIVO'::character varying, 'INACTIVO'::character varying])::text[])))` |
| `periodo_lectivo_pkey` | `PRIMARY KEY (id_periodo)` |
| `periodo_lectivo_codigo_key` | `UNIQUE (codigo)` |

| Índice | Definición |
|---|---|
| `periodo_lectivo_codigo_key` | `CREATE UNIQUE INDEX periodo_lectivo_codigo_key ON public.periodo_lectivo USING btree (codigo)` |
| `periodo_lectivo_pkey` | `CREATE UNIQUE INDEX periodo_lectivo_pkey ON public.periodo_lectivo USING btree (id_periodo)` |

## `permiso_perfil` — Pedro

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_perfil` | `integer` | no | `—` |
| `modulo` | `varchar(50)` | no | `—` |
| `leer` | `boolean` | no | `false` |
| `crear` | `boolean` | no | `false` |
| `editar` | `boolean` | no | `false` |
| `aprobar` | `boolean` | no | `false` |

| Restricción | Definición |
|---|---|
| `permiso_perfil_id_perfil_fkey` | `FOREIGN KEY (id_perfil) REFERENCES perfil(id_perfil)` |
| `permiso_perfil_pkey` | `PRIMARY KEY (id_perfil, modulo)` |

| Índice | Definición |
|---|---|
| `permiso_perfil_pkey` | `CREATE UNIQUE INDEX permiso_perfil_pkey ON public.permiso_perfil USING btree (id_perfil, modulo)` |

## `plan_estudio` — Juan

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_plan` | `integer` | no | `—` |
| `codigo` | `varchar(15)` | no | `—` |
| `vigencia_inicio` | `date` | no | `—` |
| `vigencia_fin` | `date` | no | `—` |

| Restricción | Definición |
|---|---|
| `plan_estudio_check` | `CHECK ((vigencia_fin >= vigencia_inicio))` |
| `plan_estudio_pkey` | `PRIMARY KEY (id_plan)` |
| `plan_estudio_codigo_key` | `UNIQUE (codigo)` |

| Índice | Definición |
|---|---|
| `plan_estudio_codigo_key` | `CREATE UNIQUE INDEX plan_estudio_codigo_key ON public.plan_estudio USING btree (codigo)` |
| `plan_estudio_pkey` | `CREATE UNIQUE INDEX plan_estudio_pkey ON public.plan_estudio USING btree (id_plan)` |

## `rectificacion` — Carlos

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_rectificacion` | `integer` | no | `—` |
| `id_calificacion` | `integer` | sí | `—` |
| `id_detalle` | `integer` | sí | `—` |
| `valor_anterior` | `numeric(5,2)` | sí | `—` |
| `valor_nuevo` | `numeric(5,2)` | sí | `—` |
| `id_autor` | `integer` | no | `—` |
| `id_autorizador` | `integer` | no | `—` |
| `fecha` | `timestamptz` | no | `now()` |
| `motivo` | `varchar(500)` | no | `—` |

| Restricción | Definición |
|---|---|
| `rectificacion_check` | `CHECK ((((id_calificacion IS NOT NULL) AND (id_detalle IS NULL)) OR ((id_calificacion IS NULL) AND (id_detalle IS NOT NULL))))` |
| `fk_rectificacion_nota_final` | `FOREIGN KEY (id_detalle) REFERENCES nota_final(id_detalle)` |
| `rectificacion_id_autor_fkey` | `FOREIGN KEY (id_autor) REFERENCES usuario(id_usuario)` |
| `rectificacion_id_autorizador_fkey` | `FOREIGN KEY (id_autorizador) REFERENCES usuario(id_usuario)` |
| `rectificacion_id_calificacion_fkey` | `FOREIGN KEY (id_calificacion) REFERENCES calificacion(id_calificacion)` |
| `rectificacion_id_detalle_fkey` | `FOREIGN KEY (id_detalle) REFERENCES detalle_matricula(id_detalle)` |
| `rectificacion_pkey` | `PRIMARY KEY (id_rectificacion)` |

| Índice | Definición |
|---|---|
| `rectificacion_pkey` | `CREATE UNIQUE INDEX rectificacion_pkey ON public.rectificacion USING btree (id_rectificacion)` |

## `registro_consulta_api` — Carlos

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_consulta` | `bigint` | no | `—` |
| `id_consumidor` | `integer` | sí | `—` |
| `id_solicitud` | `varchar(40)` | no | `—` |
| `fecha_hora` | `timestamptz` | no | `now()` |
| `codigo_respuesta` | `smallint` | no | `—` |

| Restricción | Definición |
|---|---|
| `registro_consulta_api_codigo_respuesta_check` | `CHECK (((codigo_respuesta >= 100) AND (codigo_respuesta <= 599)))` |
| `registro_consulta_api_id_consumidor_fkey` | `FOREIGN KEY (id_consumidor) REFERENCES consumidor_api(id_consumidor)` |
| `registro_consulta_api_pkey` | `PRIMARY KEY (id_consulta)` |
| `registro_consulta_api_id_solicitud_key` | `UNIQUE (id_solicitud)` |

| Índice | Definición |
|---|---|
| `registro_consulta_api_id_solicitud_key` | `CREATE UNIQUE INDEX registro_consulta_api_id_solicitud_key ON public.registro_consulta_api USING btree (id_solicitud)` |
| `registro_consulta_api_pkey` | `CREATE UNIQUE INDEX registro_consulta_api_pkey ON public.registro_consulta_api USING btree (id_consulta)` |

## `rubro` — Mateo

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_rubro` | `integer` | no | `—` |
| `id_periodo` | `integer` | no | `—` |
| `id_cuenta` | `integer` | no | `—` |
| `codigo` | `varchar(15)` | no | `—` |
| `concepto` | `varchar(100)` | no | `—` |
| `importe` | `numeric(10,2)` | no | `—` |
| `vigencia_inicio` | `date` | no | `—` |
| `vigencia_fin` | `date` | no | `—` |

| Restricción | Definición |
|---|---|
| `rubro_check` | `CHECK ((vigencia_fin >= vigencia_inicio))` |
| `rubro_importe_check` | `CHECK ((importe >= (0)::numeric))` |
| `rubro_id_cuenta_fkey` | `FOREIGN KEY (id_cuenta) REFERENCES cuenta_contable(id_cuenta)` |
| `rubro_id_periodo_fkey` | `FOREIGN KEY (id_periodo) REFERENCES periodo_lectivo(id_periodo)` |
| `rubro_pkey` | `PRIMARY KEY (id_rubro)` |
| `rubro_id_periodo_codigo_key` | `UNIQUE (id_periodo, codigo)` |
| `uq_rubro_periodo` | `UNIQUE (id_rubro, id_periodo)` |

| Índice | Definición |
|---|---|
| `rubro_id_periodo_codigo_key` | `CREATE UNIQUE INDEX rubro_id_periodo_codigo_key ON public.rubro USING btree (id_periodo, codigo)` |
| `rubro_pkey` | `CREATE UNIQUE INDEX rubro_pkey ON public.rubro USING btree (id_rubro)` |
| `uq_rubro_periodo` | `CREATE UNIQUE INDEX uq_rubro_periodo ON public.rubro USING btree (id_rubro, id_periodo)` |

## `sesion` — Juan

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_sesion` | `integer` | no | `—` |
| `id_grupo` | `integer` | no | `—` |
| `id_espacio` | `integer` | sí | `—` |
| `dia_semana` | `smallint` | no | `—` |
| `fecha_inicio` | `date` | no | `—` |
| `fecha_fin` | `date` | no | `—` |
| `hora_inicio` | `time without time zone` | no | `—` |
| `hora_fin` | `time without time zone` | no | `—` |
| `presencial` | `boolean` | no | `—` |

| Restricción | Definición |
|---|---|
| `sesion_check` | `CHECK ((fecha_fin >= fecha_inicio))` |
| `sesion_check1` | `CHECK ((hora_fin > hora_inicio))` |
| `sesion_check2` | `CHECK (((NOT presencial) OR (id_espacio IS NOT NULL)))` |
| `sesion_dia_semana_check` | `CHECK (((dia_semana >= 1) AND (dia_semana <= 7)))` |
| `sesion_id_espacio_fkey` | `FOREIGN KEY (id_espacio) REFERENCES espacio(id_espacio)` |
| `sesion_id_grupo_fkey` | `FOREIGN KEY (id_grupo) REFERENCES grupo(id_grupo)` |
| `sesion_pkey` | `PRIMARY KEY (id_sesion)` |

| Índice | Definición |
|---|---|
| `ix_sesion_grupo_fecha` | `CREATE INDEX ix_sesion_grupo_fecha ON public.sesion USING btree (id_grupo, fecha_inicio, fecha_fin)` |
| `sesion_pkey` | `CREATE UNIQUE INDEX sesion_pkey ON public.sesion USING btree (id_sesion)` |

## `transaccion_caja` — Carlos

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_transaccion` | `uuid` | no | `—` |
| `id_usuario` | `integer` | no | `—` |
| `fecha` | `timestamptz` | no | `now()` |
| `tipo` | `varchar(10)` | no | `—` |
| `importe` | `numeric(10,2)` | no | `—` |
| `concepto` | `varchar(120)` | no | `—` |
| `respaldo` | `varchar(255)` | no | `—` |

| Restricción | Definición |
|---|---|
| `transaccion_caja_importe_check` | `CHECK ((importe > (0)::numeric))` |
| `transaccion_caja_tipo_check` | `CHECK (((tipo)::text = ANY ((ARRAY['INGRESO'::character varying, 'EGRESO'::character varying])::text[])))` |
| `transaccion_caja_id_usuario_fkey` | `FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)` |
| `transaccion_caja_pkey` | `PRIMARY KEY (id_transaccion)` |

| Índice | Definición |
|---|---|
| `ix_transaccion_fecha` | `CREATE INDEX ix_transaccion_fecha ON public.transaccion_caja USING btree (fecha)` |
| `transaccion_caja_pkey` | `CREATE UNIQUE INDEX transaccion_caja_pkey ON public.transaccion_caja USING btree (id_transaccion)` |

## `usuario` — Pedro

| Columna | Tipo | Nulable | Default |
|---|---|---:|---|
| `id_usuario` | `integer` | no | `—` |
| `id_perfil` | `integer` | no | `—` |
| `identificador` | `varchar(40)` | no | `—` |
| `nombre` | `varchar(120)` | no | `—` |
| `correo` | `varchar(120)` | no | `—` |
| `activo` | `boolean` | no | `true` |
| `hash_contrasena` | `varchar(255)` | no | `—` |
| `id_estudiante` | `varchar(20)` | sí | `—` |
| `id_docente` | `varchar(20)` | sí | `—` |

| Restricción | Definición |
|---|---|
| `usuario_id_docente_fkey` | `FOREIGN KEY (id_docente) REFERENCES docente(id_docente)` |
| `usuario_id_estudiante_fkey` | `FOREIGN KEY (id_estudiante) REFERENCES estudiante(id_estudiante)` |
| `usuario_id_perfil_fkey` | `FOREIGN KEY (id_perfil) REFERENCES perfil(id_perfil)` |
| `usuario_pkey` | `PRIMARY KEY (id_usuario)` |
| `usuario_correo_key` | `UNIQUE (correo)` |
| `usuario_id_docente_key` | `UNIQUE (id_docente)` |
| `usuario_id_estudiante_key` | `UNIQUE (id_estudiante)` |
| `usuario_identificador_key` | `UNIQUE (identificador)` |

| Índice | Definición |
|---|---|
| `usuario_correo_key` | `CREATE UNIQUE INDEX usuario_correo_key ON public.usuario USING btree (correo)` |
| `usuario_id_docente_key` | `CREATE UNIQUE INDEX usuario_id_docente_key ON public.usuario USING btree (id_docente)` |
| `usuario_id_estudiante_key` | `CREATE UNIQUE INDEX usuario_id_estudiante_key ON public.usuario USING btree (id_estudiante)` |
| `usuario_identificador_key` | `CREATE UNIQUE INDEX usuario_identificador_key ON public.usuario USING btree (identificador)` |
| `usuario_pkey` | `CREATE UNIQUE INDEX usuario_pkey ON public.usuario USING btree (id_usuario)` |

## Reglas entre filas

Los checks locales, claves y FK están detallados por tabla. Sumas de líneas de comprobantes, balance del asiento, pesos de evaluación, reserva concurrente de cupos, fechas de sesiones que se cruzan y autorización pertenecen a los servicios transaccionales; PostgreSQL no las garantiza mediante estos checks.
