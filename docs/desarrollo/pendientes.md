# Pendientes y limitaciones reales

- El usuario inicializó manualmente el repositorio Git local. El repositorio oficial es `CarlosMoyanoG/gestion-educativa`; los Issues principales son #1, #2, #4 y #5. Las operaciones de publicación y configuración de GitHub corresponden al equipo; esta intervención no realizó escrituras Git/GitHub.
- Los modelos, tablas, enums y contratos son estructuras compartidas; no implementan los servicios funcionales de los RF.
- Las interfaces Java no tienen implementaciones de negocio ni beans ficticios activos.
- RF-05 tiene implementación parcial en la rama de Carlos. Sus endpoints fallan de forma controlada (503) hasta integrar implementaciones reales de seguridad y auditoría; falta ejecutar integración PostgreSQL.
- Los CP-01 a CP-09 funcionales permanecen pendientes.
- No se midieron RNF-03 (rendimiento), RNF-04 (recuperación), TLS/autenticación productiva ni exportación PDF.
- No se ejecutó CI remota.
- Los PDF originales T02.01/T02.02 no estaban en el workspace. Los DOCX disponibles se conservaron sin cambios.
