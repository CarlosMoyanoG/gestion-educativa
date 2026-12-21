# Gestión de migraciones

Flyway aplica `src/main/resources/db/migration` al iniciar. La última versión local verificada es V4. No editar migraciones aplicadas; las nuevas deben comenzar en V5, numerarse de forma coordinada y contar con un único responsable. Revisar cambios compartidos y nunca usar `ddl-auto=update`. Para cada PR validar desde una base vacía y Hibernate `validate`.

V2 retira `ix_calificacion_detalle`, duplicado por el índice de `UNIQUE(id_detalle,id_componente)`; se conservó V1 sin alterarla tras su aplicación local.

V3 (`V3__estabilizar_integridad_y_contratos.sql`) es aditiva: añade permiso de consulta al consumidor, enlaza calificaciones/componentes/notas finales/actas con configuración versionada, impone una configuración activa por grupo, exige ambos límites de escala o ninguno, asocia matrícula-rubro al mismo período y relaciona rectificación final con `nota_final`. Hace backfill desde relaciones existentes antes de hacer obligatorios los datos derivados. Se aplicó en las bases locales dev/test; los checksums de V1/V2 no cambiaron. Nuevas migraciones posteriores deben continuar desde V5.

V4 (`V4__recuperar_version_nota_final_univoca.sql`) completa `nota_final.id_configuracion` en filas históricas solo cuando todas las calificaciones del detalle apuntan a una versión única. Filas sin evidencia suficiente permanecen sin atribución. V5 (`V5__detalle_certificado.sql`) crea `detalle_certificado` con la copia de asignatura, grupo y nota incluida al emitir. El esquema vigente comprende V1-V5; V1-V4 conservan validez histórica y no se modificaron.
