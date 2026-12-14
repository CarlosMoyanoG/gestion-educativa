-- V1 fue aplicada localmente; retirar sin reescribir una migración existente el índice redundante.
-- UNIQUE(id_detalle, id_componente) ya crea un índice utilizable por búsquedas de id_detalle.
DROP INDEX IF EXISTS ix_calificacion_detalle;
