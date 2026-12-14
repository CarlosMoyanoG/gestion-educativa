-- Datos sintéticos opcionales. Ejecutar explícitamente solo en una base local
-- o de pruebas aislada. No es una migración y no contiene datos de acceso.
-- Repetible: usa identificadores y claves naturales reservadas para DEMO.
DO $$
DECLARE
  v_perfil integer; v_usuario integer; v_periodo integer; v_plan integer;
  v_nivel integer; v_asignatura integer; v_grupo integer; v_espacio integer;
  v_cuenta_caja integer; v_cuenta_ingreso integer; v_rubro integer;
  v_config integer; v_componente_a integer; v_componente_b integer;
  v_matricula integer; v_detalle integer; v_comprobante integer; v_asiento integer;
BEGIN
  INSERT INTO perfil(nombre) VALUES ('DEMO_ESTUDIANTE') ON CONFLICT(nombre) DO NOTHING;
  SELECT id_perfil INTO v_perfil FROM perfil WHERE nombre='DEMO_ESTUDIANTE';
  INSERT INTO estudiante(id_estudiante,nombres,apellidos,fecha_nacimiento,correo,cedula)
  VALUES ('DEMO-EST-001','Ada','Ejemplo',DATE '2004-04-12','ada@example.invalid','9999999999')
  ON CONFLICT(id_estudiante) DO NOTHING;
  INSERT INTO docente(id_docente,nombres,apellidos,correo,estado,area_academica,cedula)
  VALUES ('DEMO-DOC-001','Alex','Docente','alex@example.invalid','ACTIVO','Ciencias','8888888888')
  ON CONFLICT(id_docente) DO NOTHING;
  INSERT INTO usuario(id_perfil,id_estudiante,identificador,nombre,correo,activo,hash_contrasena)
  VALUES (v_perfil,'DEMO-EST-001','demo-estudiante','Usuario demo inactivo','demo@example.invalid',false,'DISABLED-NO-CREDENTIAL')
  ON CONFLICT(identificador) DO NOTHING;
  SELECT id_usuario INTO v_usuario FROM usuario WHERE identificador='demo-estudiante';

  INSERT INTO periodo_lectivo(codigo,fecha_inicio,fecha_fin,estado)
  VALUES ('DEMO-2026',DATE '2026-01-01',DATE '2026-12-31','ACTIVO') ON CONFLICT(codigo) DO NOTHING;
  SELECT id_periodo INTO v_periodo FROM periodo_lectivo WHERE codigo='DEMO-2026';
  INSERT INTO plan_estudio(codigo,vigencia_inicio,vigencia_fin)
  VALUES ('DEMO-PLAN',DATE '2026-01-01',DATE '2027-12-31') ON CONFLICT(codigo) DO NOTHING;
  SELECT id_plan INTO v_plan FROM plan_estudio WHERE codigo='DEMO-PLAN';
  INSERT INTO nivel(id_plan,numero,nombre) VALUES(v_plan,1,'Nivel demostrativo')
  ON CONFLICT(id_plan,numero) DO NOTHING;
  SELECT id_nivel INTO v_nivel FROM nivel WHERE id_plan=v_plan AND numero=1;
  INSERT INTO asignatura(id_nivel,codigo,nombre,carga_horaria)
  VALUES(v_nivel,'DEMO-101','Fundamentos de ejemplo',64) ON CONFLICT(codigo) DO NOTHING;
  SELECT id_asignatura INTO v_asignatura FROM asignatura WHERE codigo='DEMO-101';
  INSERT INTO espacio(codigo,capacidad,activo) VALUES('DEMO-AULA',30,true) ON CONFLICT(codigo) DO NOTHING;
  SELECT id_espacio INTO v_espacio FROM espacio WHERE codigo='DEMO-AULA';
  INSERT INTO grupo(id_asignatura,id_periodo,codigo,modalidad,cupo,cupos_disponibles)
  VALUES(v_asignatura,v_periodo,'DEMO-A','PRESENCIAL',30,29)
  ON CONFLICT(id_asignatura,id_periodo,codigo) DO NOTHING;
  SELECT id_grupo INTO v_grupo FROM grupo WHERE id_asignatura=v_asignatura AND id_periodo=v_periodo AND codigo='DEMO-A';
  INSERT INTO asignacion_docente(id_grupo,id_docente,rol,vigencia_inicio,vigencia_fin)
  SELECT v_grupo,'DEMO-DOC-001','TITULAR',DATE '2026-01-01',DATE '2026-12-31'
  WHERE NOT EXISTS(SELECT 1 FROM asignacion_docente WHERE id_grupo=v_grupo AND id_docente='DEMO-DOC-001');
  INSERT INTO sesion(id_grupo,id_espacio,dia_semana,fecha_inicio,fecha_fin,hora_inicio,hora_fin,presencial)
  SELECT v_grupo,v_espacio,1,DATE '2026-01-05',DATE '2026-12-28',TIME '08:00',TIME '10:00',true
  WHERE NOT EXISTS(SELECT 1 FROM sesion WHERE id_grupo=v_grupo AND id_espacio=v_espacio);

  INSERT INTO cuenta_contable(codigo,nombre,activa) VALUES('DEMO-CAJA','Caja de ejemplo',true) ON CONFLICT(codigo) DO NOTHING;
  INSERT INTO cuenta_contable(codigo,nombre,activa) VALUES('DEMO-ING','Ingreso académico de ejemplo',true) ON CONFLICT(codigo) DO NOTHING;
  SELECT id_cuenta INTO v_cuenta_caja FROM cuenta_contable WHERE codigo='DEMO-CAJA';
  SELECT id_cuenta INTO v_cuenta_ingreso FROM cuenta_contable WHERE codigo='DEMO-ING';
  INSERT INTO rubro(id_periodo,id_cuenta,codigo,concepto,importe,vigencia_inicio,vigencia_fin)
  VALUES(v_periodo,v_cuenta_ingreso,'DEMO-MAT','Arancel demostrativo',25.00,DATE '2026-01-01',DATE '2026-12-31')
  ON CONFLICT(id_periodo,codigo) DO NOTHING;
  SELECT id_rubro INTO v_rubro FROM rubro WHERE id_periodo=v_periodo AND codigo='DEMO-MAT';

  INSERT INTO configuracion_evaluacion(id_grupo,version,escala_min,escala_max,id_usuario,activa)
  VALUES(v_grupo,1,0,10,v_usuario,true) ON CONFLICT(id_grupo,version) DO NOTHING;
  SELECT id_configuracion INTO v_config FROM configuracion_evaluacion WHERE id_grupo=v_grupo AND version=1;
  INSERT INTO componente_evaluacion(id_configuracion,id_grupo,nombre,peso)
  SELECT v_config,v_grupo,'Práctica',40 WHERE NOT EXISTS(SELECT 1 FROM componente_evaluacion WHERE id_configuracion=v_config AND nombre='Práctica');
  INSERT INTO componente_evaluacion(id_configuracion,id_grupo,nombre,peso)
  SELECT v_config,v_grupo,'Examen',60 WHERE NOT EXISTS(SELECT 1 FROM componente_evaluacion WHERE id_configuracion=v_config AND nombre='Examen');
  SELECT id_componente INTO v_componente_a FROM componente_evaluacion WHERE id_configuracion=v_config AND nombre='Práctica';
  SELECT id_componente INTO v_componente_b FROM componente_evaluacion WHERE id_configuracion=v_config AND nombre='Examen';

  INSERT INTO matricula(numero,id_estudiante,id_periodo,id_usuario,fecha)
  VALUES('DEMO-MAT-001','DEMO-EST-001',v_periodo,v_usuario,DATE '2026-01-05') ON CONFLICT(numero) DO NOTHING;
  SELECT id_matricula INTO v_matricula FROM matricula WHERE numero='DEMO-MAT-001';
  INSERT INTO detalle_matricula(id_matricula,id_estudiante,id_periodo,id_grupo)
  VALUES(v_matricula,'DEMO-EST-001',v_periodo,v_grupo) ON CONFLICT(id_estudiante,id_grupo) DO NOTHING;
  SELECT id_detalle INTO v_detalle FROM detalle_matricula WHERE id_matricula=v_matricula AND id_grupo=v_grupo;
  INSERT INTO matricula_rubro(id_matricula,id_rubro,id_periodo,importe_aplicado)
  VALUES(v_matricula,v_rubro,v_periodo,25.00) ON CONFLICT(id_matricula,id_rubro) DO NOTHING;
  INSERT INTO calificacion(id_detalle,id_grupo,id_componente,id_configuracion,valor,estado)
  VALUES(v_detalle,v_grupo,v_componente_a,v_config,7.50,'registrada_no_publicada')
  ON CONFLICT(id_detalle,id_componente) DO NOTHING;
  INSERT INTO calificacion(id_detalle,id_grupo,id_componente,id_configuracion,valor,estado)
  VALUES(v_detalle,v_grupo,v_componente_b,v_config,0.00,'publicada')
  ON CONFLICT(id_detalle,id_componente) DO NOTHING;
  INSERT INTO nota_final(id_detalle,id_grupo,id_configuracion,valor,estado,fecha_calculo)
  VALUES(v_detalle,v_grupo,v_config,NULL,'no_registrada',NULL) ON CONFLICT(id_detalle) DO NOTHING;
  INSERT INTO acta(id_grupo,id_configuracion,estado) VALUES(v_grupo,v_config,'ABIERTA')
  ON CONFLICT(id_grupo) DO NOTHING;

  INSERT INTO mapeo_contable(tipo,concepto,id_cuenta_debito,id_cuenta_credito)
  VALUES('INGRESO','DEMO-MATRICULA',v_cuenta_caja,v_cuenta_ingreso)
  ON CONFLICT(tipo,concepto) DO NOTHING;
  INSERT INTO transaccion_caja(id_transaccion,id_usuario,tipo,importe,concepto,respaldo)
  VALUES('00000000-0000-4000-8000-000000000001',v_usuario,'INGRESO',25.00,'Cobro de demostración','DEMO-RESPALDO')
  ON CONFLICT(id_transaccion) DO NOTHING;
  INSERT INTO comprobante(numero,id_transaccion,id_estudiante,adquirente,total,estado)
  VALUES('DEMO-CMP-001','00000000-0000-4000-8000-000000000001','DEMO-EST-001','Adquirente de demostración',25.00,'EMITIDO')
  ON CONFLICT(numero) DO NOTHING;
  SELECT id_comprobante INTO v_comprobante FROM comprobante WHERE numero='DEMO-CMP-001';
  INSERT INTO linea_comprobante(id_comprobante,id_rubro,concepto,valor)
  SELECT v_comprobante,v_rubro,'Arancel demostrativo',25.00
  WHERE NOT EXISTS(SELECT 1 FROM linea_comprobante WHERE id_comprobante=v_comprobante);
  INSERT INTO asiento(numero,id_transaccion,referencia)
  VALUES('DEMO-AS-001','00000000-0000-4000-8000-000000000001','Transacción demostrativa')
  ON CONFLICT(numero) DO NOTHING;
  SELECT id_asiento INTO v_asiento FROM asiento WHERE numero='DEMO-AS-001';
  INSERT INTO linea_asiento(id_asiento,id_cuenta,debito,credito)
  SELECT v_asiento,v_cuenta_caja,25.00,0 WHERE NOT EXISTS(SELECT 1 FROM linea_asiento WHERE id_asiento=v_asiento);
  INSERT INTO linea_asiento(id_asiento,id_cuenta,debito,credito)
  SELECT v_asiento,v_cuenta_ingreso,0,25.00 WHERE (SELECT count(*) FROM linea_asiento WHERE id_asiento=v_asiento)=1;
END $$;
