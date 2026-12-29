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
        String permisoAlternativo = "permite_consulta_academica";
        String permisoDesconocido = "otro";
        String claveIncorrecta = UUID.randomUUID().toString();
        String permiso = "consulta_academica";
        assertThat(consumidores.autenticarYAutorizar(admin, password, permisoAlternativo)
                .resultado().name()).isEqualTo("AUTENTICADO_AUTORIZADO");
        assertThat(consumidores.autenticarYAutorizar(admin, password, permiso).resultado().name())
                .isEqualTo("AUTENTICADO_AUTORIZADO");
        assertThat(consumidores.autenticarYAutorizar(admin, claveIncorrecta, permiso).idConsumidor()).isNull();
        assertThat(consumidores.autenticarYAutorizar(admin, password, permisoDesconocido).resultado().name())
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
        assertThat(jdbc.queryForObject("""
                select count(*) from auditoria where id_usuario=? and operacion='CONFIGURAR'
                and entidad='permiso_perfil' and id_registro=?
                """, Integer.class, usuarioAdmin, perfilLector + ":matricula")).isEqualTo(1);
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

    @Test
    void reactivarNoRestauraLaSesion() throws Exception {
        var operador = cliente();
        var sesion = cliente();
        assertThat(login(operador, admin).statusCode()).isEqualTo(204);
        assertThat(login(sesion, lector).statusCode()).isEqualTo(204);
        for (boolean activo : new boolean[]{false, true}) {
            assertThat(enviarJson(operador, "PATCH", "/api/v1/usuarios/" + usuarioLector + "/estado",
                    "{\"activo\":" + activo + "}", csrf(operador)).statusCode()).isEqualTo(200);
        }
        assertThat(get(sesion, "/api/v1/auth/me").statusCode()).isEqualTo(401);
        assertThat(login(cliente(), lector).statusCode()).isEqualTo(204);
    }

    private void comprobarAltaRechazada(String json, int estado, String motivo, String secreto) throws Exception {
        var c = cliente();
        assertThat(login(c, admin).statusCode()).isEqualTo(204);
        var respuesta = enviarJson(c, "POST", "/api/v1/usuarios", json, csrf(c));
        assertThat(respuesta.statusCode()).isEqualTo(estado);
        assertThat(respuesta.body()).contains(motivo).doesNotContain(secreto);
        assertThat(jdbc.queryForObject("select count(*) from usuario where identificador=?",
                Integer.class, "nuevo-test-" + sufijo)).isZero();
        assertThat(jdbc.queryForObject("""
                select count(*) from auditoria where id_usuario=? and entidad='usuario' and operacion='CREAR'
                """, Integer.class, usuarioAdmin)).isZero();
    }

    @Test
    void rechazaCorreoDuplicadoAunqueCambienMayusculas() throws Exception {
        String json = nuevoUsuarioJson().replace("nuevo-test-" + sufijo + "@example.invalid",
                lector + "@EXAMPLE.INVALID");
        comprobarAltaRechazada(json, 409, "correo", password);
    }

    @Test
    void limitaContrasenaPorBytesUtf8() throws Exception {
        String larga = "ñ".repeat(37);
        comprobarAltaRechazada(nuevoUsuarioJson().replace(password, larga), 422, "longitud", larga);
    }

    @Test
    void vinculoInvalidoNoPersiste() throws Exception {
        var c = cliente();
        assertThat(login(c, admin).statusCode()).isEqualTo(204);
        String json = nuevoUsuarioJson().replace("{", "{\"idEstudiante\":\" \",");
        var respuesta = enviarJson(c, "POST", "/api/v1/usuarios", json, csrf(c));
        assertThat(respuesta.statusCode()).isEqualTo(400);
        assertThat(respuesta.body()).contains("fields", "idEstudiante").doesNotContain(password);
        assertThat(jdbc.queryForObject("select count(*) from usuario where identificador=?",
                Integer.class, "nuevo-test-" + sufijo)).isZero();
    }

    @Test
    void swaggerPublicaOperacionesYEsquemas() throws Exception {
        var c = cliente();
        var docs = get(c, "/v3/api-docs");
        assertThat(docs.statusCode()).isEqualTo(200);
        assertThat(docs.body()).contains("/api/v1/auth/login", "/api/v1/auth/logout",
                "X-CSRF-TOKEN", "JSESSIONID", "/api/v1/matriculas/confirmaciones");
        assertThat(docs.body()).contains("#/components/schemas/ConfirmacionMatricula",
                "#/components/schemas/ValidacionMatricula");
        var ui = get(c, "/swagger-ui/index.html");
        assertThat(ui.statusCode()).isEqualTo(200);
        assertThat(ui.body()).contains("Swagger UI");
    }

    @org.springframework.boot.test.context.TestConfiguration
    static class Observacion {
        @org.springframework.context.annotation.Bean
        SesionesPrueba sesionesPrueba() {
            return new SesionesPrueba();
        }
    }

    static class SesionesPrueba implements jakarta.servlet.http.HttpSessionListener {
        volatile jakarta.servlet.http.HttpSession ultima;

        @Override
        public void sessionCreated(jakarta.servlet.http.HttpSessionEvent evento) {
            ultima = evento.getSession();
        }
    }

    @Autowired SesionesPrueba sesiones;
    @Autowired ec.edu.ups.gestioneducativa.common.contract.AuditoriaContract auditoria;
    @Autowired org.springframework.transaction.support.TransactionTemplate transaccion;

    @Test
    void expiraPorInactividad() throws Exception {
        var c = cliente();
        assertThat(login(c, admin).statusCode()).isEqualTo(204);
        assertThat(get(c, "/api/v1/auth/me").statusCode()).isEqualTo(200);
        assertThat(sesiones.ultima.getMaxInactiveInterval()).isEqualTo(900);
        // Acelerar solo la sesión de esta prueba en el contenedor real.
        sesiones.ultima.setMaxInactiveInterval(1);
        Thread.sleep(1500);
        assertThat(get(c, "/api/v1/auth/me").statusCode()).isEqualTo(401);
    }

    @Test
    void auditoriaExigeActorYTransaccion() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> auditoria.registrar("TEST", "usuario", "0"))
                .isInstanceOf(org.springframework.transaction.IllegalTransactionStateException.class);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> transaccion.executeWithoutResult(
                estado -> auditoria.registrar("TEST", "usuario", "0")))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void bcryptUsaSalesDiferentes() {
        var hashes = jdbc.queryForList("select hash_contrasena from usuario where id_usuario in (?,?)",
                String.class, usuarioAdmin, usuarioLector);
        assertThat(hashes).hasSize(2).doesNotHaveDuplicates()
                .allMatch(hash -> passwordEncoder.matches(password, hash));
    }

    @Test
    void identificadorDesconocidoNoAbreSesion() throws Exception {
        try (var c = cliente()) {
            var rechazo = login(c, "ausente-" + sufijo);
            assertThat(rechazo.statusCode()).isEqualTo(401);
            assertThat(rechazo.body()).isEmpty();
            assertThat(get(c, "/api/v1/auth/me").statusCode()).isEqualTo(401);
        }
    }

    @Test
    void lectorConsultaSuPerfilYPermisosSinExponerCredenciales() throws Exception {
        try (var c = cliente()) {
            assertThat(login(c, lector).statusCode()).isEqualTo(204);
            var usuario = get(c, "/api/v1/usuarios/" + usuarioLector);
            assertThat(usuario.statusCode()).isEqualTo(200);
            var datos = JsonPath.parse(usuario.body());
            assertThat(datos.<String>read("$.identificador")).isEqualTo(lector);
            assertThat(datos.<Integer>read("$.idPerfil")).isEqualTo(perfilLector);
            assertThat(usuario.body()).doesNotContain(password, "hashContrasena", "$2a$");

            var perfiles = get(c, "/api/v1/perfiles");
            assertThat(perfiles.statusCode()).isEqualTo(200);
            String filtro = "$[?(@.idPerfil == " + perfilLector + ")].nombre";
            assertThat(JsonPath.parse(perfiles.body()).<java.util.List<String>>read(filtro))
                    .containsExactly("LECTOR_TEST_" + sufijo);

            var permisos = get(c, "/api/v1/permisos/" + perfilLector);
            assertThat(permisos.statusCode()).isEqualTo(200);
            var lista = JsonPath.parse(permisos.body());
            assertThat(lista.<java.util.List<String>>read("$[*].modulo")).containsExactly("seguridad");
            assertThat(lista.<Boolean>read("$[0].leer")).isTrue();
            assertThat(lista.<Boolean>read("$[0].crear")).isFalse();
        }
    }

    @Test
    void recursosAusentesNoSeConfundenConListasVacias() throws Exception {
        try (var c = cliente()) {
            assertThat(login(c, admin).statusCode()).isEqualTo(204);
            assertThat(get(c, "/api/v1/usuarios/2147483647").statusCode()).isEqualTo(404);
            assertThat(get(c, "/api/v1/permisos/2147483647").statusCode()).isEqualTo(404);
        }
    }
}
