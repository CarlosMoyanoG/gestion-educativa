package ec.edu.ups.gestioneducativa.seguridad.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.media.*;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class DocumentacionAcceso implements OpenApiCustomizer {
    private static final String BASE = "/api/v1/";
    private static final String CSRF = "Consultar GET /api/v1/auth/csrf y enviar token en X-CSRF-TOKEN "
            + "con la misma cookie JSESSIONID. Renovar el token tras iniciar sesión.";
    private static final Map<String, Object> USUARIO = Map.of("idUsuario", 7, "idPerfil", 2,
            "nombre", "Ana Pérez", "identificador", "ana", "correo", "ana@example.org", "activo", true);
    private static final Map<String, Boolean> PERMISOS = Map.of("leer", true, "crear", true,
            "editar", false, "aprobar", false);
    private static final Map<String, Object> SELECCION = Map.of("idEstudiante", "EST-01",
            "idPeriodo", 1, "grupos", List.of(12, 15));

    @Override
    public void customise(OpenAPI api) {
        api.getComponents()
                .addSecuritySchemes("Sesion", new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.COOKIE).name("JSESSIONID").description("Cookie automática del navegador"))
                .addSecuritySchemes("Csrf", new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.HEADER).name("X-CSRF-TOKEN").description(CSRF));

        var formulario = new ObjectSchema();
        formulario.addProperty("identificador", new StringSchema().example("ana"));
        formulario.addProperty("contrasena", new StringSchema().format("password").example("clave-ficticia"));
        formulario.setRequired(List.of("identificador", "contrasena"));
        var login = filtro("Iniciar sesión", "Sesión de 15 minutos de inactividad. Usar HTTPS. " + CSRF)
                .requestBody(new RequestBody().required(true).content(new Content()
                        .addMediaType("application/x-www-form-urlencoded", new MediaType().schema(formulario))));
        api.path(BASE + "auth/login", new PathItem().post(login));
        api.path(BASE + "auth/logout", new PathItem().post(filtro("Cerrar sesión",
                "Invalida la sesión y elimina la cookie. " + CSRF)));

        var rutas = api.getPaths();
        ejemplo(rutas.get(BASE + "auth/csrf").getGet(), null, null,
                Map.of("headerName", "X-CSRF-TOKEN", "parameterName", "_csrf", "token", "token-de-ejemplo"));
        ejemplo(rutas.get(BASE + "auth/me").getGet(), "Sesión activa", null,
                Map.of("idUsuario", 7, "identificador", "ana", "perfil", "Registro",
                        "permisos", List.of("matricula:crear")));
        var usuarios = rutas.get(BASE + "usuarios");
        ejemplo(usuarios.getGet(), "seguridad:leer", null, List.of(USUARIO));
        var alta = usuarios.getPost().getResponses();
        if (alta.containsKey("200")) {
            alta.put("201", alta.remove("200").description("Usuario creado"));
        }
        ejemplo(usuarios.getPost(), "seguridad:crear. Vínculos opcionales idEstudiante e idDocente "
                + "por ID explícito. Contraseña de hasta 72 bytes UTF-8",
                Map.of("identificador", "ana", "nombre", "Ana Pérez", "correo", "ana@example.org",
                        "idPerfil", 2, "contrasena", "clave-ficticia", "idEstudiante", "EST-01"), USUARIO);
        ejemplo(rutas.get(BASE + "usuarios/{id}").getGet(), "seguridad:leer", null, USUARIO);
        ejemplo(rutas.get(BASE + "usuarios/{id}/estado").getPatch(), "seguridad:editar",
                Map.of("activo", true), USUARIO);
        ejemplo(rutas.get(BASE + "perfiles").getGet(), "seguridad:leer", null,
                List.of(Map.of("idPerfil", 2, "nombre", "Registro")));
        var permiso = new java.util.LinkedHashMap<String, Object>(PERMISOS);
        permiso.put("idPerfil", 2);
        permiso.put("modulo", "matricula");
        ejemplo(rutas.get(BASE + "permisos/{idPerfil}").getGet(), "seguridad:leer", null, List.of(permiso));
        ejemplo(rutas.get(BASE + "permisos/{idPerfil}/{modulo}").getPut(), "seguridad:editar", PERMISOS, permiso);
        ejemplo(rutas.get(BASE + "matriculas/validaciones").getPost(), "matricula:crear",
                SELECCION, Map.of("valida", true));
        ejemplo(rutas.get(BASE + "matriculas/confirmaciones").getPost(), "matricula:crear",
                SELECCION, Map.of("idMatricula", 42, "numero", "MAT-42", "fecha", "2026-12-19"));
    }

    private Operation filtro(String titulo, String descripcion) {
        return new Operation().summary(titulo).description(descripcion).addTagsItem("Autenticación")
                .addSecurityItem(new SecurityRequirement().addList("Sesion").addList("Csrf"))
                .responses(new ApiResponses()
                        .addApiResponse("204", new ApiResponse().description("Operación completada sin cuerpo"))
                        .addApiResponse("401", new ApiResponse().description("Credenciales inválidas o sesión revocada"))
                        .addApiResponse("403", new ApiResponse().description("Token CSRF ausente o inválido")));
    }

    private void ejemplo(Operation op, String permiso, Object entrada, Object salida) {
        var respuestas = op.getResponses();
        if (permiso != null) {
            var requisitos = new SecurityRequirement().addList("Sesion");
            if (entrada != null) {
                requisitos.addList("Csrf");
                op.getRequestBody().getContent().values().forEach(m -> m.setExample(entrada));
            }
            op.addSecurityItem(requisitos);
            op.setDescription((op.getDescription() == null ? "" : op.getDescription() + "\n")
                    + permiso + ". " + (entrada == null ? "" : CSRF));
            respuestas.putIfAbsent("401", new ApiResponse().description("Sin sesión válida"));
            respuestas.putIfAbsent("403", new ApiResponse().description("Acceso denegado o CSRF inválido"));
            respuestas.putIfAbsent("503", new ApiResponse().description("Catálogo o base de datos no disponible"));
        }
        if (entrada != null || op.getParameters() != null && !op.getParameters().isEmpty()) {
            respuestas.putIfAbsent("400", new ApiResponse().description("Solicitud inválida"));
            respuestas.putIfAbsent("404", new ApiResponse().description("Recurso o referencia inexistente"));
        }
        if (entrada != null) {
            respuestas.putIfAbsent("415", new ApiResponse().description("Se requiere application/json"));
            respuestas.putIfAbsent("409", new ApiResponse().description("Conflicto de unicidad o integridad"));
            respuestas.putIfAbsent("422", new ApiResponse().description("Regla de negocio incumplida"));
        }
        respuestas.forEach((codigo, respuesta) -> {
            if (codigo.startsWith("2") && respuesta.getContent() != null) {
                var contenido = respuesta.getContent();
                if (contenido.containsKey("*/*")) {
                    contenido.put("application/json", contenido.remove("*/*"));
                }
                contenido.values().forEach(m -> m.setExample(salida));
            } else if (codigo.equals("401") || codigo.equals("403")) {
                respuesta.setContent(null);
            } else if (codigo.matches("[45][0-9]{2}")) {
                var problema = new java.util.LinkedHashMap<String, Object>();
                problema.put("status", Integer.parseInt(codigo));
                problema.put("detail", respuesta.getDescription());
                if (codigo.equals("400") && entrada instanceof Map<?, ?> datos) {
                    String campo = datos.keySet().stream().map(Object::toString).sorted().findFirst().orElseThrow();
                    problema.put("fields", Map.of(campo, "Valor inválido"));
                }
                respuesta.setContent(new Content().addMediaType("application/problem+json",
                        new MediaType().example(problema)));
            }
        });
    }
}
