# Flujo colaborativo Git/GitHub

Resumen del Manual_Git_GitHub_Grupo11.docx (el documento original se conserva). Rama integrada única `main`; no hay `develop`. Nadie trabaja directamente en `main`; una rama `feature/<responsable>-<tarea>` por Issue, commits cortos y descriptivos, PR hacia main, revisión de otro integrante, CI aprobada y sincronización de ramas con main de acuerdo con el manual. No usar force push ni comandos destructivos; no alterar migraciones ya integradas ni contratos compartidos sin coordinación. Cada persona usa su cuenta para preservar atribución.

El coordinador debe configurar manualmente protección de `main`: exigir PR, aprobación, resolución de conversaciones, checks CI cuando estén disponibles, bloquear force push y borrado de rama. En repositorios donde reglas no estén disponibles, aplicar el protocolo manual. No se configuró GitHub ni se crearon Issues/PR.

El manual indica checkpoints de siete días, actualización diaria de Issues y guía de sincronización. Consultar el DOCX para los comandos operativos exactos antes de realizar cambios.
