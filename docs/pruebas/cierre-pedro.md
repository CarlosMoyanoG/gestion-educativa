# Seguridad y Matrículas · revisión del sábado 19 de diciembre de 2026

Pedro José González · T02.03 · feature/pedro · base 0b0682d

**Dictamen.** Las pruebas de Pedro pasan en PostgreSQL. Falta comprobar la integración con los proveedores y acordar el tratamiento HTTP de rutas desconocidas. El Issue #1 sigue pendiente de contraste directo. Tanto el conector como la API de GitHub devolvieron 404 y el navegador local no estaba disponible. Esto no demuestra que el Issue no exista.

Se contrastaron el encargo de Pedro, README, plan de desarrollo del Grupo 11, SRS consolidada, backlog, matrices de aceptación y RNF, contratos, convenciones HTTP, estrategia transaccional, esquema y código. Las referencias remotas se comprobaron con consultas de lectura el día de la revisión.

## Cumplimiento y límites

| Criterio | Evidencia y estado |
|---|---|
| RF-01 | Alta, consulta, activación, desactivación, rechazo de duplicados e inactivos. Se añadieron vínculos opcionales explícitos idEstudiante e idDocente. Se admiten ambos, nunca se deducen por correo. Si se pide un vínculo sin proveedor se devuelve 503. Las referencias inexistentes dan 404 y las colisiones de unicidad dan 409. La prueba del vínculo doble usa Personas simulado y claves foráneas reales. |
| RF-02 | Permisos leer, crear, editar y aprobar por módulo y perfil. Se comprueban de nuevo durante la sesión. Se excluyen los permisos de administración de seguridad para cuentas vinculadas a estudiantes, incluso con perfil privilegiado. Esta decisión conservadora también afecta a cuentas duales. Revisar con Pedro el caso de personal administrativo que también estudia. |
| RF-18, RN-01 y RN-03 | Valida período activo, grupo del período, cupo, duplicados y sesiones con fecha real coincidente, tanto internas como previas. Se identifican grupo y sesión. Se admiten horarios consecutivos y grupos distintos de una asignatura. Validar no reserva. Pendiente ejecutar con catálogos reales. |
| RF-19 | Se bloquea al estudiante, se revalida, se consultan rubros y se reservan grupos en orden ascendente. Cabecera, detalles, importes y auditoría comparten transacción. El SRS exige número y fecha sin fijar prefijo. Se conserva MAT- seguido del ID de secuencia, con posibles saltos por rollback, y fecha local de America/Guayaquil en formato YYYY-MM-DD. Se comprobó la fecha persistida. |
| RF-20 y CP-03 | Aprobadas las dos variantes del último cupo con 201 y 409, la carrera del mismo alumno y la reversión tras auditar. El UPDATE condicional se ejecutó en PostgreSQL. La variante con reserva previa verifica que no quede consumo parcial. |
| RNF-01 | Login con formulario y CSRF, logout, usuario inactivo, revocación de permisos y de sesiones. Se verificó el intervalo real de 900 segundos y se acortó a un segundo solo la sesión de prueba para observar el 401. La desactivación marca las sesiones tras confirmar la transacción. Se invalidan al siguiente acceso aunque se reactive la cuenta. Registro local por instancia. |
| RNF-02 | Auditoría obligatoria dentro de la transacción con actor activo, fecha UTC, operación, entidad e ID. Una operación sin actor falla. El ensayo de rollback usa un espía que ejecuta la auditoría real y luego lanza una excepción deliberada. Otros módulos deben aportar su propio ensayo. |
| RNF-05 | BCrypt con coste 12, sales distintas verificadas, límite de 72 bytes UTF-8 en alta y validación de consumidor. TLS pendiente de despliegue. |
| RNF-06 | Se verificó selección propia y ajena, rechazo de confirmación ajena y bloqueo del listado de usuarios para estudiante vinculado. Pendiente comprobar notas, fichas, certificados y reportes integrados. Las cuentas de estudiante deben provisionarse con vínculo explícito. No asignar permisos de operador a una cuenta sin identificar. |
| RNF-07 | DTO inválido devuelve 400 con fields sin contraseña ni alta. Los errores de filtros 401 y 403 pueden ir sin cuerpo. El manejador compartido solo construye fields para MethodArgumentNotValidException. Coordinar cobertura de restricciones de parámetros y rutas con el equipo. |

## Integración pendiente

Git remoto confirmó Carlos 1314520 y Mateo 89b0cbf. Sus archivos de contratos no presentan diferencias con la base de Pedro. No se encontró rama de Juan entre las referencias publicadas. No se incorporó código de otras ramas.

| Contrato | Responsable y verificación |
|---|---|
| PersonasConsultaContract | Juan. Falta proveedor en esta rama para alumnos y docentes. |
| PeriodosConsultaContract | Juan. Falta proveedor de períodos. |
| OfertaAcademicaConsultaContract | Juan. Falta proveedor de grupos y sesiones. |
| RubrosConsultaContract | Mateo. RubroService en su rama usa período, límites inclusivos y cuenta activa. Ausente en Pedro. Revisión estática. |
| ReservaCuposContract | Pedro. ConfirmacionRepository exige transacción. Probado con contención real. |
| MatriculasConfirmadasContract | Pedro. SeleccionService lee detalles persistidos y resuelve grupos mediante Oferta. Falta Oferta real. |
| ConsumidoresApiContract | Pedro. ConsumidoresApiService probado con registros reales, contraseña incorrecta, permiso y estado. Se admite también el nombre exacto permite_consulta_academica que usa Carlos para consulta_academica. No se otorgan otros permisos. |
| SeguridadContract | Pedro. SeguridadService resuelve actor activo, identidades y permisos efectivos. Pruebas con HTTP y PostgreSQL. |
| AuditoriaContract | Pedro. AuditoriaService exige transacción y actor. Pruebas con persistencia y rollback. |

### Reglas propuestas para coordinar antes de habilitar rutas

SecurityConfig conserva la denegación por defecto. Actualmente bloquearía las nuevas rutas de Carlos, Mateo y Juan. La coincidencia de las interfaces no garantiza autorización. Las siguientes propuestas no se activaron.

- Carlos debe acordar las acciones de SeguridadContract. Sus servicios piden consultar, consultar_acta, consultar_rectificaciones, registrar, configurar, calcular, cerrar_acta, publicar y rectificar. RF-02 solo almacena cuatro banderas. Proponer leer para consultas, crear para altas, editar para cambios y aprobar para publicar o cerrar. Separar actas, rectificaciones y configuración en módulos específicos cuando requieran permisos distintos. Verificar coordinación para publicación, asignación docente y propiedad del detalle antes de entregar notas.
- Aplicar reglas por método y ruta a grupos y actas, matrículas/detalles, parámetros y transacciones de caja. Mantener CSRF para escrituras humanas. El GET exacto /api/v1/consultas-academicas/calificaciones debe validar al consumidor con el contrato y coordinar con Carlos un único punto de autenticación y el registro de consultas fallidas. No abrir el prefijo ni aceptar una sesión humana como credencial de API.
- Mateo debe acordar permisos independientes de tesorería, certificación y reportes. GET requiere leer, POST crear y PUT editar. Comprobar titularidad en cada consulta personal y su PDF. Restringir Libro Diario a perfiles financieros. Acordar el alcance de verificación de certificados.
- Juan debe publicar los tres proveedores y sus rutas. Definir permisos por catálogo y acción y validar identidad en ficha y horario.
- Tras integrar los responsables sus ramas en un entorno coordinado, comprobar un único bean real por contrato. Ejecutar casos sin Mockito con personas, período, sesiones, rubros de frontera y cuentas inactivas. Repetir CP-03, consulta de confirmadas, API con credenciales válidas e inválidas, privacidad entre dos alumnos y rollback. Repetir solo las clases actuales seguiría sustituyendo los catálogos.

## Seguridad de despliegue

En local se probó HTTP en loopback. Para producción terminar HTTPS en el servidor con certificado válido o en un proxy de confianza. Bloquear acceso directo externo al backend y rechazar solicitudes HTTP con credenciales antes de procesarlas. Configurar por entorno SERVER_SERVLET_SESSION_COOKIE_SECURE=true, SERVER_SERVLET_SESSION_COOKIE_HTTP_ONLY=true y SERVER_SERVLET_SESSION_COOKIE_SAME_SITE=lax para el uso en el mismo sitio. Aceptar cabeceras reenviadas solo del proxy controlado. Excluir credenciales, cookies, tokens y datos personales de los registros. Si hay réplicas, coordinar revocación distribuida de sesiones antes de escalar.

Comprobar cadena y nombre del certificado, rechazo de HTTP, atributos de Set-Cookie, renovación del CSRF tras login, expiración, logout y revocación entre instancias. No se verificó ningún despliegue TLS.

## Evidencia local

Maven 3.10.3 en modo offline, Java 21, PostgreSQL 16.16 en localhost:5434/gestion_educativa_test, perfil test y Tomcat en puerto aleatorio. Las ejecuciones no se suman.

| Ejecución | Total | Aprobadas | Fallidas | Errores | Omitidas |
|---|---:|---:|---:|---:|---:|
| Específicas | 28 | 28 | 0 | 0 | 0 |
| General | 47 | 46 | 1 | 0 | 0 |

- SeguridadIntegrationTest, 16 casos con servidor y PostgreSQL. SeleccionServiceTest, 5 con dobles. ConfirmacionIntegrationTest, 7 con HTTP, seguridad, transacciones, base de datos y reservas reales, cuatro contratos sustituidos mediante Mockito y un espía de auditoría. El 500 inducido en la prueba de rollback es el resultado previsto.
- Reproducción con Maven local usando `mvn -o "-Dtest=SeguridadIntegrationTest,SeleccionServiceTest,ConfirmacionIntegrationTest" test` y `mvn -o test`. Evidencia local temporal en target/pedro-especificas.log, target/pedro.log, target/surefire-reports y target/pedro-api.json.
- Swagger UI devolvió 200 al seguir /swagger-ui.html hasta /swagger-ui/index.html. GET /v3/api-docs devolvió 200. Se revisaron 13 operaciones propias, además de health. Se separaron los esquemas ValidacionMatricula y ConfirmacionMatricula. Los servidores de prueba finalizaron al salir Maven.
- Para usar Swagger en el mismo origen, obtener GET /api/v1/auth/csrf, conservar la cookie del navegador y usar el valor token como X-CSRF-TOKEN. Enviar el login por formulario con identificador y contrasena, renovar CSRF tras el 204 y usar el nuevo valor para escrituras y logout.

### Único fallo general

GestionEducativaApplicationTests.unknownRouteAndUnsupportedMethodKeepClientHttpStatuses falla en la primera aserción. Se reprodujeron por separado las dos respuestas con un cliente anónimo.

| Solicitud | Esperado | Observado | Motivo |
|---|---:|---:|---|
| GET /api/v1/not-a-route | 404 | 401 | La denegación por defecto activa el punto de entrada para anónimos antes de que MVC resuelva la ruta. |
| POST /api/v1/health sin token | 405 | 403 | El filtro CSRF rechaza la solicitud antes de resolver el método. Solo GET health está autorizado públicamente. |

Propuesta para Pedro y Carlos. Separar pruebas del contrato MVC 404/405 de pruebas HTTP con la cadena completa 401/403. Si se requiere conservar 404/405 anónimos en producción, acordar respuestas terminales antes del despacho solo para rutas realmente inexistentes y métodos no admitidos de recursos públicos. Deben basarse en los mappings reales, sin delegar ninguna operación ni relajar autenticación o CSRF. Evitar excepciones específicas para la URL del test. No se cambió la prueba ni esta política.

## Inventario

Rutas relativas al paquete ec.edu.ups.gestioneducativa.

- Nuevo en producción, seguridad/config/DocumentacionAcceso.java. Nuevo informe en docs/pruebas/cierre-pedro.md.
- Modificados en seguridad, config/SecurityConfig.java, controller/AutenticacionController.java, controller/UsuarioController.java, dto/CrearUsuarioRequest.java, service/AuditoriaService.java, service/ConsumidoresApiService.java, service/SeguridadService.java y service/UsuarioService.java.
- Modificados en matrícula, controller/SeleccionController.java y service/ConfirmacionService.java, únicamente para distinguir los esquemas OpenAPI.
- Modificadas las pruebas propias seguridad/SeguridadIntegrationTest.java y matricula/service/ConfirmacionIntegrationTest.java.

Sin cambios en main, migraciones, código de compañeros, configuraciones ni pruebas compartidas. No se ejecutaron add, commit, push, merge, rebase ni pull. No se redactaron registros de IA.
