"""Genera docs/base-datos/diccionario-datos.md desde el PostgreSQL local de test."""
import csv
import subprocess
from collections import defaultdict
from io import StringIO
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
COMPOSE = ["docker", "compose", "exec", "-T", "postgres-test", "psql", "-X", "-q", "-t", "-A", "-F", "\t", "-U", "gestion_test_user", "-d", "gestion_educativa_test"]

columns_sql = """
SELECT table_name, column_name,
 CASE WHEN data_type='character varying' THEN 'varchar('||character_maximum_length||')'
      WHEN data_type='numeric' THEN 'numeric('||numeric_precision||','||numeric_scale||')'
      WHEN data_type='timestamp with time zone' THEN 'timestamptz'
      WHEN data_type='timestamp without time zone' THEN 'timestamp'
      ELSE data_type END,
 is_nullable, COALESCE(column_default,'—')
FROM information_schema.columns WHERE table_schema='public' AND table_name <> 'flyway_schema_history'
ORDER BY table_name, ordinal_position
"""
constraints_sql = """
SELECT c.relname, con.conname, pg_get_constraintdef(con.oid)
FROM pg_constraint con JOIN pg_class c ON c.oid=con.conrelid
JOIN pg_namespace n ON n.oid=c.relnamespace
WHERE n.nspname='public' AND c.relname <> 'flyway_schema_history' ORDER BY c.relname, con.contype, con.conname
"""
indexes_sql = """
SELECT tablename, indexname, indexdef FROM pg_indexes
WHERE schemaname='public' AND tablename <> 'flyway_schema_history'
ORDER BY tablename, indexname
"""

def query(sql):
    return subprocess.run(COMPOSE + ["-c", sql], cwd=ROOT, check=True, capture_output=True, text=True, encoding="utf-8").stdout

columns = defaultdict(list)
for row in csv.reader(StringIO(query(columns_sql)), delimiter="\t"):
    if row:
        columns[row[0]].append(row[1:])
constraints = defaultdict(list)
for row in csv.reader(StringIO(query(constraints_sql)), delimiter="\t"):
    if row:
        constraints[row[0]].append(row[1:])
indexes = defaultdict(list)
for row in csv.reader(StringIO(query(indexes_sql)), delimiter="\t"):
    if row:
        indexes[row[0]].append(row[1:])

owners = {
    "perfil": "Pedro", "usuario": "Pedro", "permiso_perfil": "Pedro", "auditoria": "Pedro",
    "parametro_sistema": "Carlos / Mateo", "estudiante": "Juan", "docente": "Juan",
    "periodo_lectivo": "Juan", "plan_estudio": "Juan", "nivel": "Juan", "asignatura": "Juan",
    "grupo": "Juan / Carlos", "asignacion_docente": "Juan", "espacio": "Juan", "sesion": "Juan",
    "matricula": "Pedro", "detalle_matricula": "Pedro", "matricula_rubro": "Pedro / Mateo",
    "cuenta_contable": "Mateo", "rubro": "Mateo", "configuracion_evaluacion": "Carlos",
    "componente_evaluacion": "Carlos", "calificacion": "Carlos", "nota_final": "Carlos",
    "acta": "Carlos", "rectificacion": "Carlos", "certificado": "Mateo",
    "mapeo_contable": "Carlos", "transaccion_caja": "Carlos", "comprobante": "Mateo",
    "linea_comprobante": "Mateo", "asiento": "Carlos", "linea_asiento": "Carlos",
    "consumidor_api": "Pedro / Carlos", "registro_consulta_api": "Carlos",
}

out = ["# Diccionario de datos", "", "Generado desde el esquema PostgreSQL aplicado por Flyway. Tipos y nulabilidad reflejan la base; `DEFAULT` indica el valor definido por PostgreSQL. `NOT NULL` no equivale a validación de negocio. Propietarios según la distribución del equipo.", ""]
for table, cols in columns.items():
    out += [f"## `{table}` — {owners.get(table, 'Revisar propietario')}", "", "| Columna | Tipo | Nulable | Default |", "|---|---|---:|---|"]
    out += [f"| `{name}` | `{kind}` | {'sí' if nullable == 'YES' else 'no'} | `{default}` |" for name, kind, nullable, default in cols]
    out += ["", "| Restricción | Definición |", "|---|---|"]
    out += [f"| `{name}` | `{definition}` |" for name, definition in constraints.get(table, [])]
    if not constraints.get(table):
        out.append("| — | Sin restricción declarada |")
    out += ["", "| Índice | Definición |", "|---|---|"]
    out += [f"| `{name}` | `{definition}` |" for name, definition in indexes.get(table, [])]
    if not indexes.get(table):
        out.append("| — | Sin índice secundario |")
    out.append("")
out += ["## Reglas entre filas", "", "Los checks locales, claves y FK están detallados por tabla. Sumas de líneas de comprobantes, balance del asiento, pesos de evaluación, reserva concurrente de cupos, fechas de sesiones que se cruzan y autorización pertenecen a los servicios transaccionales; PostgreSQL no las garantiza mediante estos checks.", ""]
(ROOT / "docs/base-datos/diccionario-datos.md").write_text("\n".join(out), encoding="utf-8", newline="\n")
print(f"Diccionario actualizado: {len(columns)} tablas")
