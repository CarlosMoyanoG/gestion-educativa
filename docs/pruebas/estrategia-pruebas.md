# Estrategia de pruebas

Unitarias: servicios con Mockito, importes mediante BigDecimal, errores y validación. Integración: PostgreSQL 16 aislado del desarrollo, Flyway habilitado, Hibernate `validate`, contexto real y endpoint health. Migraciones: base efímera limpia en CI; restricciones en integración. No ejecutar tests que muten la base local de desarrollo. RNF-03 requiere prueba de carga reproducible con conjunto sintútico; RNF-04 restauración documentada y evidencia real; no declarar resultado sin ejecución. Casos CP-01-CP-09 están asignados en la matriz.
