package ec.edu.ups.gestioneducativa;

import ec.edu.ups.gestioneducativa.seguridad.model.Perfil;
import ec.edu.ups.gestioneducativa.seguridad.repository.PerfilRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.UUID;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc(addFilters = false)
class GestionEducativaApplicationTests {
    @LocalServerPort int port;
    @Autowired PerfilRepository perfiles;
    @Autowired JdbcTemplate jdbc;
    @Autowired MockMvc mockMvc;

    @Test void contextLoads() { }

    @Test void healthChecksDatabaseOverHttp() throws Exception {
        var response=HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+"/api/v1/health")).GET().build(),HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("\"status\":\"UP\"").contains("\"database\":\"CONNECTED\"").contains("\"group\":\"11\"");
    }

    @Test void swaggerAndOpenApiArePublished() throws Exception {
        HttpClient client=HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
        var swagger=client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+"/swagger-ui.html")).GET().build(),HttpResponse.BodyHandlers.ofString());
        var api=client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+"/v3/api-docs")).GET().build(),HttpResponse.BodyHandlers.ofString());
        assertThat(swagger.statusCode()).isEqualTo(200); assertThat(api.statusCode()).isEqualTo(200); assertThat(api.body()).contains("/api/v1/health");
    }

    @Test void unauthenticatedUnknownRouteAndPostWithoutCsrfAreRejectedBeforeDispatch() throws Exception {
        var client = HttpClient.newHttpClient();
        var missing = client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+"/api/v1/not-a-route")).GET().build(), HttpResponse.BodyHandlers.ofString());
        var wrongMethod = client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+"/api/v1/health")).POST(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
        assertThat(missing.statusCode()).isEqualTo(401);
        assertThat(wrongMethod.statusCode()).isEqualTo(403);
    }

    @Test void dispatcherStillReturnsNotFoundAndMethodNotAllowedAfterSecurity() throws Exception {
        mockMvc.perform(get("/api/v1/not-a-route")).andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/health")).andExpect(status().isMethodNotAllowed());
    }

    @Test @Transactional void profileUniqueConstraintIsEnforced() {
        perfiles.saveAndFlush(new Perfil("PERFIL_TEST_UNICO"));
        assertThatThrownBy(()->perfiles.saveAndFlush(new Perfil("PERFIL_TEST_UNICO"))).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test @Transactional void soloPermiteUnaConfiguracionActivaPorGrupo() {
        var ids = baseEvaluacion();
        jdbc.update("INSERT INTO configuracion_evaluacion(id_grupo,version,escala_min,escala_max,id_usuario,activa) VALUES (?,?,0,10,?,true)", ids.grupo, 1, ids.usuario);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO configuracion_evaluacion(id_grupo,version,escala_min,escala_max,id_usuario,activa) VALUES (?,?,0,10,?,true)", ids.grupo, 2, ids.usuario))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test @Transactional void escalaDeGrupoExigeAmbosLimitesONinguno() {
        var ids = baseEvaluacion();
        assertThatThrownBy(() -> jdbc.update("INSERT INTO grupo(id_asignatura,id_periodo,codigo,modalidad,cupo,cupos_disponibles,escala_min,escala_max) VALUES (?,?,?,'PRESENCIAL',1,1,0,NULL)",
                ids.asignatura, ids.periodo, "G-" + ids.sufijo))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private record DatosEvaluacion(int usuario, int grupo, int asignatura, int periodo, String sufijo) {}

    private DatosEvaluacion baseEvaluacion() {
        String sufijo = UUID.randomUUID().toString().substring(0, 8);
        int perfil = jdbc.queryForObject("INSERT INTO perfil(nombre) VALUES (?) RETURNING id_perfil", Integer.class, "P-" + sufijo);
        int usuario = jdbc.queryForObject("INSERT INTO usuario(id_perfil,identificador,nombre,correo,hash_contrasena) VALUES (?,?,'Test','test-" + sufijo + "@invalid.test','disabled') RETURNING id_usuario", Integer.class, perfil, "U-" + sufijo);
        int periodo = jdbc.queryForObject("INSERT INTO periodo_lectivo(codigo,fecha_inicio,fecha_fin,estado) VALUES (?,DATE '2026-01-01',DATE '2026-12-31','ACTIVO') RETURNING id_periodo", Integer.class, "T-" + sufijo);
        int plan = jdbc.queryForObject("INSERT INTO plan_estudio(codigo,vigencia_inicio,vigencia_fin) VALUES (?,DATE '2026-01-01',DATE '2027-12-31') RETURNING id_plan", Integer.class, "PL-" + sufijo);
        int nivel = jdbc.queryForObject("INSERT INTO nivel(id_plan,numero,nombre) VALUES (?,1,'Nivel prueba') RETURNING id_nivel", Integer.class, plan);
        int asignatura = jdbc.queryForObject("INSERT INTO asignatura(id_nivel,codigo,nombre,carga_horaria) VALUES (?,?, 'Asignatura prueba',1) RETURNING id_asignatura", Integer.class, nivel, "AS-" + sufijo);
        int grupo = jdbc.queryForObject("INSERT INTO grupo(id_asignatura,id_periodo,codigo,modalidad,cupo,cupos_disponibles) VALUES (?,?,?,'PRESENCIAL',1,1) RETURNING id_grupo", Integer.class, asignatura, periodo, "G-" + sufijo);
        return new DatosEvaluacion(usuario, grupo, asignatura, periodo, sufijo);
    }
}
