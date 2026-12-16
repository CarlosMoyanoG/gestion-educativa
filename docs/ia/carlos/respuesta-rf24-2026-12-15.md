# Respuesta obtenida — intervención RF-24

RF-24 quedó implementado parcialmente para consulta/cierre de actas académicas y rectificación de notas. El cierre exige que el grupo tenga matrículas y que cada estudiante cuente con una nota final publicada, calculada con la configuración activa y coincidente con sus componentes actuales. Las escrituras se serializan por el bloqueo del grupo.

Las rectificaciones requieren permiso, justificación y valor dentro de escala. Se registra el usuario autenticado, fecha UTC, valores anterior y nuevo, motivo, y se invoca auditoría dentro de la transacción. Corregir una calificación deja el componente sin publicar e invalida la final afectada. El acta no se reabre; la publicación posterior solo se habilita para la calificación rectificada, y la nota final debe recalcularse y publicarse.

La SRS disponible no describe aprobador separado del autor. La implementación usa el actor autenticado con permiso como autor y autorizador. La integración de los adaptadores productivos de seguridad y auditoría sigue pendiente del módulo de Pedro. No se modificaron entidades JPA, dependencias ni migraciones V1–V4.

La suite dirigida de integración ejecutó 33 pruebas con PostgreSQL: 0 fallos, 0 errores y 0 omitidas. La suite completa clean verify ejecutó 72 pruebas con el mismo resultado y BUILD SUCCESS. La revisión crítica personal de Carlos permanece pendiente.
