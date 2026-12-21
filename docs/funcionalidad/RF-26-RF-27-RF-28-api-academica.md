# RF-26, RF-27 y RF-28: consulta académica externa

**Estado local:** implementación del endpoint, consulta de solo lectura y persistencia de trazas. La integración productiva de `ConsumidoresApiContract` (Pedro) y los catálogos `PersonasConsultaContract`/`PeriodosConsultaContract` (Juan) sigue pendiente; sin esos adaptadores se responde `503`. Las pruebas usan sustitutos solo para esos contratos. Esquema actual: V4; no se agregaron migraciones.

## Endpoint

`GET /api/v1/consultas-academicas/calificaciones?cedula={cedula}&periodo={codigo}`

El transporte entrega identificador y credencial del consumidor mediante `Authorization: Basic`. La credencial decodificada se pasa directamente a `ConsumidoresApiContract.autenticarYAutorizar` con el permiso `permite_consulta_academica`; nunca se registra ni se devuelve. La interfaz de seguridad sigue siendo la autoridad para verificar identidad, estado y permiso. Si falta el adaptador, la API responde `503` de forma controlada.

Esquema de respuesta `200` (los marcadores representan valores de datos reales):

```json
{
  "idSolicitud": "<uuid-generado-por-servidor>",
  "consultadoEn": "<timestamp-UTC>",
  "idEstudiante": "<identificador-del-estudiante>",
  "idPeriodo": 0,
  "asignaturas": [{
    "idAsignatura": 0,
    "codigoAsignatura": "<código>",
    "nombreAsignatura": "<nombre>",
    "idGrupo": 0,
    "grupo": "<código-de-grupo>",
    "componentes": [{
      "idComponente": 0,
      "nombre": "<componente>",
      "estado": "registrada_no_publicada",
      "valor": null
    }],
    "notaFinal": null,
    "estadoNotaFinal": "no_registrada"
  }]
}
```

`no_registrada` y `registrada_no_publicada` siempre serializan valor `null`; solo `publicada` expone un valor, incluido cero. El `LEFT JOIN` conserva grupos matriculados y componentes configurados aunque falte su fila de calificación. La lectura usa una transacción `REPEATABLE_READ`. La invalidez de una nota final se representa con el estado persistido por el flujo de rectificación; la consulta no cambia estados.

## Orden y respuestas

1. Autenticación y autorización por el contrato de consumidores.
2. Validación de `cedula` y `periodo`.
3. Búsqueda de estudiante por cédula y período por código.
4. Consulta académica completa.

| HTTP | Condición |
|---:|---|
| 200 | Consulta válida; `asignaturas` puede ser una lista vacía. |
| 400 | Cédula o período omitido/vacío. |
| 401 | Credencial ausente, inválida o consumidor inactivo. |
| 403 | Consumidor autenticado sin `permite_consulta_academica`. |
| 404 | Estudiante o período inexistente. |
| 503 | Contrato/adaptador requerido aún no disponible. |

Las solicitudes a esta ruta reciben `X-Request-ID`. `registro_consulta_api` conserva fecha UTC, identificador de consumidor cuando se determinó, solicitud y código HTTP. La inserción usa `REQUIRES_NEW` para sobrevivir al rollback de la consulta. No persiste parámetros, cuerpo, credenciales ni datos académicos.

## Validación

`ConsultaAcademicaIntegrationTest` comprueba contra PostgreSQL estados ausentes, pendientes y publicados (incluido cero), conservación de materias, final invalidada/ausente, validaciones HTTP y registros persistentes. La suite también conserva las pruebas previas de RF-05, RF-22, RF-23 y RF-24.

La cobertura productiva de autenticación y resolución de catálogos queda pendiente hasta integrar los adaptadores de Pedro y Juan. No se define un verificador ficticio ni se acepta identidad suministrada por el cliente fuera de los contratos compartidos.
