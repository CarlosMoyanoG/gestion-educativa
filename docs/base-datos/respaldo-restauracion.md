# Respaldo y restauración

RNF-04 establece respaldo diario, RPO 24 h y RTO 8 h; no se han ejecutado ni probado respaldos/restauraciones. En desarrollo local, respaldar con `pg_dump -h localhost -p 5433 -U gestion_user -Fc gestion_educativa > gestion_educativa.dump` y restaurar a una base de destino aislada con `pg_restore --clean --if-exists -h localhost -p 5433 -U gestion_user -d BASE_DESTINO gestion_educativa.dump`. Nunca se restaura sobre datos de otro integrante sin autorización.
