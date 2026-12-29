# Declaración de uso de IA — T02.04, Carlos Moyano

- **Herramienta:** Codex (OpenAI); modelo/versión exacta no disponible en la sesión.
- **Fecha:** 2026-12-27.
- **Área/archivos:** pruebas unitarias de calificaciones, cierre de acta y caja.

## Prompt exacto enviado

```text
Perfecto, ahora debemos avanzar a la siguiente fase, en carpeta docs encontrarás la rúbrica de la siguiente fase, el archivo se llama T02_04_GrupoXX(...) y en el archivo plan_y_comandos encontrarás lo que tiene que hacer cada persona.

Quiero que desarrolles la parte de Carlos Moyano, siguiendo el plan de trabajo propuesto en el word para que todo esté ordenado.

Primero deberás revisar el repositorio para tener los cambios más actualizados, y trabajar desde ahí...

Una vez todo esté completado, harás el commit respectivo, crearás las ramas necesarias etc.

Y si necesitas usar docker usaraás el comando para levantarlo.
```

## Respuesta obtenida

Se revisó el plan y el estado actualizado de `main`; se creó la rama local `test/carlos-calificaciones-contabilidad`. Se añadieron pruebas unitarias para cálculo ponderado, nota ausente frente a cero, asignación docente, registro y precisión de calificación, cierre/consulta de acta y validaciones previas de caja. Se amplió la suite de configuración de evaluación. Los contratos de consulta académica y las pruebas de integración de caja existentes ya cubren consultas/autorización y balance, duplicidad, concurrencia y rollback; no se quitaron ni relajaron esas aserciones.

## Fragmento de código

```java
@Test
void trataLaCalificacionCeroComoValorRegistrado() {
    configurarComponentesYNotas(new BigDecimal("0.00"), new BigDecimal("100.00"));

    var resultado = servicio.calcularNotaFinal(20);

    assertThat(resultado.valor()).isEqualByComparingTo("60.00");
    assertThat(resultado.estado()).isEqualTo("registrada_no_publicada");
}
```

Archivo: `src/test/java/ec/edu/ups/gestioneducativa/calificaciones/service/CalificacionServiceTest.java`.

## Revisión crítica

**Borrador de Codex; Carlos debe revisarlo y confirmar o corregirlo. No representa una revisión humana.** Las pruebas comprueban resultados de negocio y excepciones, no solo que los métodos se ejecuten. Los dobles aíslan las reglas de servicio; no sustituyen las pruebas PostgreSQL de balance, duplicidad y rollback ya existentes. Una prueba diferencia explícitamente una calificación cero de un componente ausente. Debe confirmarse que los casos reflejan los criterios acordados por el equipo antes de entregar.

Conteo del borrador: 60 palabras.

## Validaciones ejecutadas

| Comando | Resultado |
|---|---|
| `.\mvnw.cmd --batch-mode --no-transfer-progress '-Dtest=ConfiguracionEvaluacionServiceTest,CalificacionServiceTest,ActaServiceTest,TransaccionCajaServiceTest' test` | BUILD SUCCESS; 27 pruebas, 0 fallos, 0 errores, 0 omitidas. |
| `docker compose --profile test up -d postgres-test` | No inició: Docker Engine no está disponible en esta sesión (pipe de Docker Desktop inexistente). |
| Suite completa `clean verify` | Pendiente: requiere la base PostgreSQL de pruebas. No se afirma resultado de suite completa ni porcentaje JaCoCo. |

## Errores detectados y correcciones

- Error de compilación en el test de acta: se usó un accesor que no existe en `ActaRespuesta`.
- Corrección: la aserción consulta `notasPendientes()`, que es el nombre definido por el DTO; después, la compilación y las 27 pruebas seleccionadas pasaron.
- No se pudo levantar Docker Desktop desde la ruta estándar porque el ejecutable no está instalado allí; no se borró ni modificó ningún dato o volumen.
- Revisor humano: no registrado. La revisión crítica personal de Carlos sigue pendiente.
