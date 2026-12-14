-- Backfill histórico conservador: solo asigna versión si todas las notas de
-- detalle apuntan a una única configuración. Las filas sin evidencia unívoca
-- permanecen NULL; no se atribuye una versión por conjetura.
UPDATE nota_final nf
SET id_configuracion = origen.id_configuracion
FROM (
    SELECT id_detalle, MIN(id_configuracion) AS id_configuracion
    FROM calificacion
    GROUP BY id_detalle
    HAVING COUNT(DISTINCT id_configuracion) = 1
) origen
WHERE nf.id_detalle = origen.id_detalle
  AND nf.id_configuracion IS NULL;
