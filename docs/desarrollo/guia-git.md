# Flujo colaborativo Git/GitHub

La rama integrada del equipo es `main`; nadie trabaja directamente sobre ella. Cada integrante trabaja en ramas `feature/<responsable>-<tarea>` asociadas a Issues y abre Pull Requests hacia `main`. Las contribuciones conservan sus autores originales.

Antes de publicar, sincroniza la rama con `main`, revisa `git status`, ejecuta `./mvnw --batch-mode --no-transfer-progress clean verify` (o `.\mvnw.cmd` en PowerShell) y comprueba los resultados de GitHub Actions. Usa commits descriptivos y pequeños. Coordina cambios en contratos y migraciones con el equipo.

No uses force push ni comandos que eliminen datos o ramas compartidas. Cada integrante usa su propia cuenta para conservar la atribución. Las operaciones remotas, la protección de ramas y la publicación son responsabilidad del equipo.