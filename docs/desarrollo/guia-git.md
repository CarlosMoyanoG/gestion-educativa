# Flujo colaborativo Git/GitHub

La rama integrada es `main`. Nadie trabaja directamente en ella. Se utiliza una rama `feature/<responsable>-<tarea>` por Issue, con commits cortos y descriptivos, PR hacia main, revisión de otro integrante, CI aprobada y sincronización con main. No usar force push ni comandos destructivos. No alterar migraciones ya integradas ni contratos compartidos sin coordinación. Cada persona usa su cuenta para preservar atribución.

El coordinador debe configurar manualmente protección de `main`: exigir PR, aprobación, resolución de conversaciones, checks CI cuando estén disponibles, bloquear force push y borrado de rama. En repositorios donde reglas no estén disponibles, aplicar el protocolo manual. No se configuró GitHub ni se crearon Issues/PR.

El equipo actualiza los Issues diariamente y revisa la sincronización de su rama antes de solicitar revisión.
