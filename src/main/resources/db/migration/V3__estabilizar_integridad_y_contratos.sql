-- Extensiones aditivas para contratos, periodos y versionamiento.
ALTER TABLE consumidor_api
    ADD COLUMN permite_consulta_academica boolean NOT NULL DEFAULT false;

-- Conserva la procedencia de cada nota. El componente señala la configuración
-- original; este FK explícito permite consultar esa versión directamente.
ALTER TABLE calificacion ADD COLUMN id_configuracion integer;
UPDATE calificacion c
SET id_configuracion = ce.id_configuracion
FROM componente_evaluacion ce
WHERE ce.id_componente = c.id_componente AND ce.id_grupo = c.id_grupo;
ALTER TABLE calificacion ALTER COLUMN id_configuracion SET NOT NULL;
ALTER TABLE calificacion
    ADD CONSTRAINT fk_calificacion_configuracion_grupo
    FOREIGN KEY (id_configuracion, id_grupo)
    REFERENCES configuracion_evaluacion (id_configuracion, id_grupo);
ALTER TABLE componente_evaluacion
    ADD CONSTRAINT uq_componente_grupo_config UNIQUE (id_componente, id_grupo, id_configuracion);
ALTER TABLE calificacion
    ADD CONSTRAINT fk_calificacion_componente_configuracion
    FOREIGN KEY (id_componente, id_grupo, id_configuracion)
    REFERENCES componente_evaluacion (id_componente, id_grupo, id_configuracion);

ALTER TABLE nota_final ADD COLUMN id_grupo integer;
ALTER TABLE nota_final ADD COLUMN id_configuracion integer;
UPDATE nota_final nf SET id_grupo = dm.id_grupo
FROM detalle_matricula dm WHERE dm.id_detalle = nf.id_detalle;
ALTER TABLE nota_final ALTER COLUMN id_grupo SET NOT NULL;
ALTER TABLE nota_final
    ADD CONSTRAINT fk_nota_final_detalle_grupo FOREIGN KEY (id_detalle, id_grupo)
        REFERENCES detalle_matricula(id_detalle, id_grupo),
    ADD CONSTRAINT fk_nota_final_configuracion_grupo FOREIGN KEY (id_configuracion, id_grupo)
        REFERENCES configuracion_evaluacion(id_configuracion, id_grupo);

ALTER TABLE acta ADD COLUMN id_configuracion integer;
ALTER TABLE acta
    ADD CONSTRAINT fk_acta_configuracion_grupo FOREIGN KEY (id_configuracion, id_grupo)
        REFERENCES configuracion_evaluacion(id_configuracion, id_grupo);

ALTER TABLE rectificacion
    ADD CONSTRAINT fk_rectificacion_nota_final
    FOREIGN KEY (id_detalle) REFERENCES nota_final(id_detalle);

-- Impide asignar a una matrícula un rubro de otro período.
ALTER TABLE matricula ADD CONSTRAINT uq_matricula_periodo UNIQUE (id_matricula, id_periodo);
ALTER TABLE rubro ADD CONSTRAINT uq_rubro_periodo UNIQUE (id_rubro, id_periodo);
ALTER TABLE matricula_rubro ADD COLUMN id_periodo integer;
UPDATE matricula_rubro mr SET id_periodo = m.id_periodo
FROM matricula m WHERE m.id_matricula = mr.id_matricula;
ALTER TABLE matricula_rubro ALTER COLUMN id_periodo SET NOT NULL;
ALTER TABLE matricula_rubro
    ADD CONSTRAINT fk_matricula_rubro_matricula_periodo
    FOREIGN KEY (id_matricula, id_periodo) REFERENCES matricula(id_matricula, id_periodo),
    ADD CONSTRAINT fk_matricula_rubro_rubro_periodo
    FOREIGN KEY (id_rubro, id_periodo) REFERENCES rubro(id_rubro, id_periodo);

-- Fuente de verdad: configuracion_evaluacion; historial por versión inmutable.
CREATE UNIQUE INDEX uq_configuracion_evaluacion_activa_grupo
    ON configuracion_evaluacion(id_grupo) WHERE activa;

-- Reemplaza la CHECK permisiva que aceptaba un solo límite NULL (UNKNOWN).
DO $$
DECLARE restriccion record;
BEGIN
  FOR restriccion IN
    SELECT conname FROM pg_constraint
    WHERE conrelid = 'grupo'::regclass AND contype = 'c'
      AND pg_get_constraintdef(oid) ILIKE '%escala_min%'
  LOOP
    EXECUTE format('ALTER TABLE grupo DROP CONSTRAINT %I', restriccion.conname);
  END LOOP;
END $$;
ALTER TABLE grupo ADD CONSTRAINT ck_grupo_escala_pareja
    CHECK ((escala_min IS NULL AND escala_max IS NULL)
        OR (escala_min IS NOT NULL AND escala_max IS NOT NULL AND escala_min < escala_max));
