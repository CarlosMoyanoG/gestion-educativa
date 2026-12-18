package ec.edu.ups.gestioneducativa.seguridad;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class SeguridadIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    PasswordEncoder passwordEncoder;

    private Integer perfilAdmin;
    private Integer perfilLector;
    private Integer usuarioAdmin;
    private Integer usuarioLector;

    private String admin;
    private String lector;
    private String password;
    private String sufijo;

    record Csrf(String header, String token) {}

    @BeforeEach
    void prepararDatos() {

        sufijo = UUID.randomUUID().toString().substring(0, 8);

        admin = "admin-test-" + sufijo;
        lector = "lector-test-" + sufijo;

        password = UUID.randomUUID().toString();

        perfilAdmin = crearPerfil("ADMIN_TEST_" + sufijo);
        perfilLector = crearPerfil("LECTOR_TEST_" + sufijo);

        usuarioAdmin = crearUsuario(perfilAdmin, admin);
        usuarioLector = crearUsuario(perfilLector, lector);

        jdbc.update("""
                INSERT INTO permiso_perfil
                    (id_perfil, modulo, leer, crear, editar, aprobar)
                VALUES (?, 'seguridad', true, true, true, true)
                """, perfilAdmin);

        jdbc.update("""
                INSERT INTO permiso_perfil
                    (id_perfil, modulo, leer, crear, editar, aprobar)
                VALUES (?, 'seguridad', true, false, false, false)
                """, perfilLector);
    }

    private Integer crearPerfil(String nombre) {

        return jdbc.queryForObject("""
                INSERT INTO perfil(nombre)
                VALUES (?)
                RETURNING id_perfil
                """, Integer.class, nombre);
    }

    private Integer crearUsuario(Integer perfil, String identificador) {

        return jdbc.queryForObject("""
                INSERT INTO usuario(
                    id_perfil,
                    identificador,
                    nombre,
                    correo,
                    hash_contrasena,
                    activo
                )
                VALUES (?, ?, 'Usuario de prueba', ?, ?, true)
                RETURNING id_usuario
                """,
                Integer.class,
                perfil,
                identificador,
                identificador + "@example.invalid",
                passwordEncoder.encode(password));
    }

    @AfterEach
    void limpiarDatos() {

        jdbc.update("""
                DELETE FROM auditoria
                WHERE id_usuario IN (
                    SELECT id_usuario
                    FROM usuario
                    WHERE id_perfil IN (?, ?)
                )
                """, perfilAdmin, perfilLector);

        jdbc.update("""
                DELETE FROM usuario
                WHERE id_perfil IN (?, ?)
                """, perfilAdmin, perfilLector);

        jdbc.update("""
                DELETE FROM permiso_perfil
                WHERE id_perfil IN (?, ?)
                """, perfilAdmin, perfilLector);

        jdbc.update("""
                DELETE FROM perfil
                WHERE id_perfil IN (?, ?)
                """, perfilAdmin, perfilLector);
    }

    private HttpClient cliente() {

        return HttpClient.newBuilder()
                .cookieHandler(new CookieManager(
                        null,
                        CookiePolicy.ACCEPT_ALL))
                .build();
    }

    private URI uri(String ruta) {

        return URI.create(
                "http://127.0.0.1:" + port + ruta);
    }

    private HttpResponse<String> get(
            HttpClient cliente,
            String ruta) throws Exception {

        return cliente.send(
                HttpRequest.newBuilder(uri(ruta))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private Csrf csrf(HttpClient cliente) throws Exception {

        var respuesta = get(cliente, "/api/v1/auth/csrf");

        assertThat(respuesta.statusCode()).isEqualTo(200);

        String header = JsonPath.read(
                respuesta.body(), "$.headerName");

        String token = JsonPath.read(
                respuesta.body(), "$.token");

        return new Csrf(header, token);
    }

    private HttpResponse<String> login(
            HttpClient cliente,
            String identificador) throws Exception {

        Csrf csrf = csrf(cliente);

        String formulario =
                "identificador=" + URLEncoder.encode(
                        identificador, StandardCharsets.UTF_8)
                + "&contrasena=" + URLEncoder.encode(
                        password, StandardCharsets.UTF_8);

        return cliente.send(
                HttpRequest.newBuilder(uri("/api/v1/auth/login"))
                        .header(
                                "Content-Type",
                                "application/x-www-form-urlencoded")
                        .header(csrf.header(), csrf.token())
                        .POST(HttpRequest.BodyPublishers
                                .ofString(formulario))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> enviarJson(
            HttpClient cliente,
            String metodo,
            String ruta,
            String json,
            Csrf csrf) throws Exception {

        var request = HttpRequest.newBuilder(uri(ruta))
                .header("Content-Type", "application/json")
                .method(metodo,
                        HttpRequest.BodyPublishers.ofString(json));

        if (csrf != null) {
            request.header(csrf.header(), csrf.token());
        }

        return cliente.send(
                request.build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private String nuevoUsuarioJson() {

        return """
                {
                    "identificador": "nuevo-test-%s",
                    "nombre": "Nuevo usuario",
                    "correo": "nuevo-test-%s@example.invalid",
                    "idPerfil": %d,
                    "contrasena": "%s"
                }
                """.formatted(
                        sufijo,
                        sufijo,
                        perfilLector,
                        password);
    }

    @Autowired
    ec.edu.ups.gestioneducativa.common.contract.ConsumidoresApiContract consumidores;

    @Test
    @org.springframework.transaction.annotation.Transactional
    void consumidorRequiereClaveEstadoYPermisoExplicito() {
        jdbc.update("""
                INSERT INTO consumidor_api (identificador,nombre,activo,permite_consulta_academica,hash_credencial)
                VALUES (?, 'Prueba', true, true, ?)
                """, admin, passwordEncoder.encode(password));
        String permiso = "consulta_academica";
        assertThat(consumidores.autenticarYAutorizar(admin, password, permiso).resultado().name())
                .isEqualTo("AUTENTICADO_AUTORIZADO");
        assertThat(consumidores.autenticarYAutorizar(admin, "incorrecta", permiso).idConsumidor()).isNull();
        assertThat(consumidores.autenticarYAutorizar(admin, password, "otro").resultado().name())
                .isEqualTo("SIN_PERMISO");
        jdbc.update("UPDATE consumidor_api SET activo=false WHERE identificador=?", admin);
        assertThat(consumidores.autenticarYAutorizar(admin, password, permiso).resultado().name())
                .isEqualTo("INACTIVO");
    }

    @Test
    void protegeValidacionYDocumentaSeleccion() throws Exception {
        var cliente = cliente();
        String ruta = "/api/v1/matriculas/validaciones";
        assertThat(get(cliente, "/v3/api-docs").body()).contains(ruta);
        assertThat(login(cliente, admin).statusCode()).isEqualTo(204);
        assertThat(enviarJson(cliente, "POST", ruta, "{}", csrf(cliente)).statusCode()).isEqualTo(403);
        jdbc.update("INSERT INTO permiso_perfil (id_perfil, modulo, leer, crear, editar, aprobar) VALUES (?, 'matricula', true, true, false, false)", perfilAdmin);
        var respuesta = enviarJson(cliente, "POST", ruta, "{}", csrf(cliente));
        assertThat(respuesta.statusCode()).isEqualTo(400);
        assertThat(respuesta.body()).contains("fields", "idEstudiante", "grupos", "idPeriodo");
    }

    @Test
    void deniegaAccesoSinAutenticacion() throws Exception {

        var respuesta = get(cliente(), "/api/v1/usuarios");

        assertThat(respuesta.statusCode()).isEqualTo(401);
    }

    @Test
    void administradorPuedeCrearUsuariosYAuditar()
            throws Exception {

        HttpClient cliente = cliente();

        assertThat(login(cliente, admin).statusCode())
                .isEqualTo(204);

        var contexto = get(cliente, "/api/v1/auth/me");

        assertThat(contexto.statusCode()).isEqualTo(200);
        assertThat(contexto.body()).contains(admin);

        Csrf token = csrf(cliente);

        var respuesta = enviarJson(
                cliente,
                "POST",
                "/api/v1/usuarios",
                nuevoUsuarioJson(),
                token);

        assertThat(respuesta.statusCode()).isEqualTo(201);

        assertThat(respuesta.body())
                .doesNotContain("hashContrasena", password);

        Integer idUsuario = JsonPath.read(
                respuesta.body(), "$.idUsuario");

        String hash = jdbc.queryForObject("""
                SELECT hash_contrasena
                FROM usuario
                WHERE id_usuario = ?
                """, String.class, idUsuario);

        assertThat(hash).isNotEqualTo(password);

        assertThat(passwordEncoder.matches(password, hash))
                .isTrue();

        Integer auditorias = jdbc.queryForObject("""
                SELECT COUNT(*)
                FROM auditoria
                WHERE id_usuario = ?
                  AND operacion = 'CREAR'
                  AND entidad = 'usuario'
                  AND id_registro = ?
                """,
                Integer.class,
                usuarioAdmin,
                idUsuario.toString());

        assertThat(auditorias).isEqualTo(1);

        var duplicado = enviarJson(
                cliente,
                "POST",
                "/api/v1/usuarios",
                nuevoUsuarioJson(),
                token);

        assertThat(duplicado.statusCode()).isEqualTo(409);

        var desactivado = enviarJson(
                cliente,
                "PATCH",
                "/api/v1/usuarios/" + idUsuario + "/estado",
                "{\"activo\":false}",
                token);

        assertThat(desactivado.statusCode()).isEqualTo(200);

        Boolean activo = jdbc.queryForObject("""
                SELECT activo
                FROM usuario
                WHERE id_usuario = ?
                """, Boolean.class, idUsuario);

        assertThat(activo).isFalse();

        var reactivado = enviarJson(
                cliente,
                "PATCH",
                "/api/v1/usuarios/" + idUsuario + "/estado",
                "{\"activo\":true}",
                token);

        assertThat(reactivado.statusCode()).isEqualTo(200);
    }

    @Test
    void deniegaOperacionesSinPermisos()
            throws Exception {

        HttpClient cliente = cliente();

        assertThat(login(cliente, lector).statusCode())
                .isEqualTo(204);

        assertThat(get(cliente, "/api/v1/usuarios")
                .statusCode()).isEqualTo(200);

        var respuesta = enviarJson(
                cliente,
                "POST",
                "/api/v1/usuarios",
                nuevoUsuarioJson(),
                csrf(cliente));

        assertThat(respuesta.statusCode()).isEqualTo(403);
    }

    @Test
    void usuarioInactivoNoPuedeAutenticarse()
            throws Exception {

        jdbc.update("""
                UPDATE usuario
                SET activo = false
                WHERE id_usuario = ?
                """, usuarioLector);

        assertThat(login(cliente(), lector).statusCode())
                .isEqualTo(401);
    }

    @Test
    void administradorPuedeConfigurarPermisos()
            throws Exception {

        HttpClient cliente = cliente();

        assertThat(login(cliente, admin).statusCode())
                .isEqualTo(204);

        var respuesta = enviarJson(
                cliente,
                "PUT",
                "/api/v1/permisos/" + perfilLector + "/matricula",
                """
                {
                    "leer": true,
                    "crear": true,
                    "editar": false,
                    "aprobar": false
                }
                """,
                csrf(cliente));

        assertThat(respuesta.statusCode()).isEqualTo(200);

        Boolean permisoCrear = jdbc.queryForObject("""
                SELECT crear
                FROM permiso_perfil
                WHERE id_perfil = ?
                  AND modulo = 'matricula'
                """, Boolean.class, perfilLector);

        assertThat(permisoCrear).isTrue();
    }

    @Test
    void escrituraRequiereTokenCsrf()
            throws Exception {

        HttpClient cliente = cliente();

        assertThat(login(cliente, admin).statusCode())
                .isEqualTo(204);

        var respuesta = enviarJson(
                cliente,
                "POST",
                "/api/v1/usuarios",
                nuevoUsuarioJson(),
                null);

        assertThat(respuesta.statusCode()).isEqualTo(403);
    }

    @Test
    void cerrarSesionInvalidaElAcceso() throws Exception {

        HttpClient cliente = cliente();

        assertThat(login(cliente, admin).statusCode())
                .isEqualTo(204);

        var respuesta = enviarJson(
                cliente,
                "POST",
                "/api/v1/auth/logout",
                "{}",
                csrf(cliente));

        assertThat(respuesta.statusCode()).isEqualTo(204);

        assertThat(get(cliente, "/api/v1/auth/me")
                .statusCode()).isEqualTo(401);
    }

    @Test
    void revocarPermisoDuranteSesionActiva() throws Exception {

        HttpClient cliente = cliente();

        assertThat(login(cliente, lector).statusCode())
                .isEqualTo(204);

        assertThat(get(cliente, "/api/v1/usuarios")
                .statusCode()).isEqualTo(200);

        jdbc.update("""
                UPDATE permiso_perfil
                SET leer = false
                WHERE id_perfil = ?
                AND modulo = 'seguridad'
                """, perfilLector);

        assertThat(get(cliente, "/api/v1/usuarios")
                .statusCode()).isEqualTo(403);
    }
}
