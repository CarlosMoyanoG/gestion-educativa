# Modelo relacional

Diagrama conceptual resumido:

```mermaid
erDiagram
 PERFIL ||--o{ USUARIO : asigna
 ESTUDIANTE ||--o{ MATRICULA : realiza
 PERIODO_LECTIVO ||--o{ GRUPO : oferta
 ASIGNATURA ||--o{ GRUPO : integra
 MATRICULA ||--|{ DETALLE_MATRICULA : contiene
 GRUPO ||--o{ DETALLE_MATRICULA : recibe
 GRUPO ||--o{ SESION : programa
 GRUPO ||--o{ CONFIGURACION_EVALUACION : versiona
 DETALLE_MATRICULA ||--o{ CALIFICACION : recibe
 TRANSACCION_CAJA ||--o| COMPROBANTE : documenta
 TRANSACCION_CAJA ||--|| ASIENTO : contabiliza
 ASIENTO ||--|{ LINEA_ASIENTO : contiene
```

El esquema completo y restricciones ejecutables están en `src/main/resources/db/migration/V1__esquema_inicial.sql`. Las sumas de líneas, balance, pesos al 100%, conflictos horarios y otras invariantes entre filas son responsabilidad transaccional de los servicios, no de CHECK locales.
