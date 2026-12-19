package ec.edu.ups.gestioneducativa.matricula.service;

import com.jayway.jsonpath.JsonPath;
import ec.edu.ups.gestioneducativa.common.contract.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;
import java.net.*;
import java.net.http.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ConfirmacionIntegrationTest {
    @LocalServerPort int port;
    @Autowired JdbcTemplate db;
    @Autowired PasswordEncoder encoder;
    @MockitoBean PersonasConsultaContract personas;
    @MockitoBean PeriodosConsultaContract periodos;
    @MockitoBean OfertaAcademicaConsultaContract oferta;
    @MockitoBean RubrosConsultaContract rubros;
    @MockitoSpyBean AuditoriaContract auditoria;

    final String clave = UUID.randomUUID().toString();
    final String codigo = clave.substring(0, 8);
    final String uno = "A" + codigo, dos = "B" + codigo;
    int perfil, usuario, periodo, plan, nivel, materia, primero, ultimo, cuenta, rubro;

    int valor(String sql, Object... args) {
        return db.queryForObject(sql, Integer.class, args);
    }

    int grupo(String nombre, int cupos) {
        return valor("""
                insert into grupo(id_asignatura,id_periodo,codigo,modalidad,cupo,cupos_disponibles)
                values (?,?,?,'VIRTUAL',?,?) returning id_grupo
                """, materia, periodo, nombre, cupos, cupos);
    }

    @BeforeEach
    void preparar() {
        perfil = valor("insert into perfil(nombre) values (?) returning id_perfil", codigo);
        db.update("insert into permiso_perfil values (?, 'matricula', true, true, false, false)", perfil);
        usuario = valor("""
                insert into usuario(id_perfil,identificador,nombre,correo,hash_contrasena)
                values (?,?,'Prueba',?,?) returning id_usuario
                """, perfil, codigo, codigo + "@example.invalid", encoder.encode(clave));
        for (String id : List.of(uno, dos)) {
            db.update("""
                    insert into estudiante(id_estudiante,nombres,apellidos,fecha_nacimiento,telefono,tipo_documento,numero_documento)
                    values (?,'Estudiante','Prueba','2000-01-01','123','PASAPORTE',?)
                    """, id, id);
            when(personas.buscarEstudiante(id)).thenReturn(Optional.of(new EstudianteRef(id, null, "A", "B")));
        }
        periodo = valor("""
                insert into periodo_lectivo(codigo,fecha_inicio,fecha_fin,estado)
                values (?,current_date-30,current_date+30,'ACTIVO') returning id_periodo
                """, codigo);
        var hoy = LocalDate.now();
        when(periodos.buscarPeriodo(periodo)).thenReturn(Optional.of(
                new PeriodoRef(periodo, codigo, hoy.minusDays(30), hoy.plusDays(30), true)));
        plan = valor("insert into plan_estudio(codigo,vigencia_inicio,vigencia_fin) values (?,current_date,current_date+30) returning id_plan", codigo);
        nivel = valor("insert into nivel(id_plan,numero,nombre) values (?,1,'I') returning id_nivel", plan);
        materia = valor("insert into asignatura(id_nivel,codigo,nombre,carga_horaria) values (?,?,'A',1) returning id_asignatura", nivel, codigo);
        primero = grupo("A", 2);
        ultimo = grupo("B", 1);
        when(oferta.buscarGrupo(anyInt())).thenAnswer(inv -> {
            int id = inv.getArgument(0);
            return Optional.of(new GrupoRef(materia, codigo, "A", id, "G", periodo, codigo, disponibles(id), List.of()));
        });
        cuenta = valor("insert into cuenta_contable(codigo,nombre) values (?,'C') returning id_cuenta", codigo);
        rubro = valor("""
                insert into rubro(id_periodo,id_cuenta,codigo,concepto,importe,vigencia_inicio,vigencia_fin)
                values (?,?,'R','Prueba',12.35,current_date-30,current_date+30) returning id_rubro
                """, periodo, cuenta);
        when(rubros.buscarRubrosAplicables(eq(periodo), any())).thenReturn(aplicables());
    }

    List<RubroRef> aplicables() {
        return List.of(new RubroRef(rubro, periodo, cuenta, "R", "Prueba", new BigDecimal("12.35")));
    }

    @AfterEach
    void limpiar() {
        db.update("delete from auditoria where id_usuario=?", usuario);
        db.update("delete from matricula_rubro where id_rubro=?", rubro);
        db.update("delete from detalle_matricula where id_periodo=?", periodo);
        db.update("delete from matricula where id_usuario=?", usuario);
        db.update("delete from rubro where id_rubro=?", rubro);
        db.update("delete from cuenta_contable where id_cuenta=?", cuenta);
        db.update("delete from grupo where id_periodo=?", periodo);
        db.update("delete from asignatura where id_asignatura=?", materia);
        db.update("delete from nivel where id_nivel=?", nivel);
        db.update("delete from plan_estudio where id_plan=?", plan);
        db.update("delete from periodo_lectivo where id_periodo=?", periodo);
        db.update("delete from usuario where id_usuario=?", usuario);
        db.update("delete from permiso_perfil where id_perfil=?", perfil);
        db.update("delete from perfil where id_perfil=?", perfil);
        db.update("delete from estudiante where id_estudiante in (?,?)", uno, dos);
    }

    URI uri(String ruta) {
        return URI.create("http://127.0.0.1:" + port + "/api/v1/" + ruta);
    }

    HttpRequest.Builder conCsrf(HttpClient cliente, String ruta) throws Exception {
        String body = cliente.send(HttpRequest.newBuilder(uri("auth/csrf")).build(),
                HttpResponse.BodyHandlers.ofString()).body();
        return HttpRequest.newBuilder(uri(ruta)).header(JsonPath.read(body, "$.headerName"), JsonPath.read(body, "$.token"));
    }

    int confirmar(String estudiante, Integer... grupos) throws Exception {
        try (var cliente = clienteAutenticado(codigo)) {
            String json = """
                    {"idEstudiante":"%s","idPeriodo":%d,"grupos":%s}
                    """.formatted(estudiante, periodo, Arrays.toString(grupos));
            var post = conCsrf(cliente, "matriculas/confirmaciones").header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json)).build();
            return cliente.send(post, HttpResponse.BodyHandlers.discarding()).statusCode();
        }
    }

    int disponibles(int grupo) {
        return valor("select cupos_disponibles from grupo where id_grupo=?", grupo);
    }

    void comprobar(int cantidad, int detalles, int a, int b) {
        assertThat(disponibles(primero)).isEqualTo(a);
        assertThat(disponibles(ultimo)).isEqualTo(b);
        assertThat(valor("select count(*) from matricula where id_periodo=?", periodo)).isEqualTo(cantidad);
        assertThat(valor("select count(*) from detalle_matricula where id_periodo=?", periodo)).isEqualTo(detalles);
        assertThat(valor("select count(*) from matricula_rubro where id_periodo=?", periodo)).isEqualTo(cantidad);
        assertThat(valor("select count(*) from auditoria where id_usuario=? and entidad='matricula'", usuario)).isEqualTo(cantidad);
        assertThat(valor("""
                select count(*) from matricula m join matricula_rubro r using(id_matricula)
                join auditoria a on a.id_registro=m.id_matricula::text and a.id_usuario=m.id_usuario
                where m.id_usuario=? and a.operacion='CONFIRMAR' and a.entidad='matricula'
                and m.fecha=(current_timestamp at time zone 'America/Guayaquil')::date
                and r.id_rubro=? and r.importe_aplicado=12.35 and m.numero='MAT-'||m.id_matricula
                """, usuario, rubro)).isEqualTo(cantidad);
    }

    @Test
    void confirmaYRechazaDuplicadoYSinCupo() throws Exception {
        assertThat(confirmar(uno, ultimo, primero)).isEqualTo(201);
        assertThat(confirmar(uno, primero)).isEqualTo(409);
        assertThat(confirmar(dos, ultimo)).isEqualTo(409);
        comprobar(1, 2, 1, 0);
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(booleans = {false, true})
    void cp03UltimoCupo(boolean incluirReservaPrevia) throws Exception {
        var barrera = new CyclicBarrier(2);
        doAnswer(inv -> {
            // Ambas solicitudes ya pasaron RF-18 antes de la primera escritura.
            barrera.await(10, TimeUnit.SECONDS);
            return aplicables();
        }).when(rubros).buscarRubrosAplicables(eq(periodo), any());
        Integer[] grupos = incluirReservaPrevia ? new Integer[]{ultimo, primero} : new Integer[]{ultimo};
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(() -> confirmar(uno, grupos));
            var b = pool.submit(() -> confirmar(dos, grupos));
            assertThat(List.of(a.get(20, TimeUnit.SECONDS), b.get(20, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(201, 409);
        }
        comprobar(1, grupos.length, incluirReservaPrevia ? 1 : 2, 0);
    }

    @Test
    void mismoEstudianteNoConsumeDosCupos() throws Exception {
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(() -> confirmar(uno, primero));
            var b = pool.submit(() -> confirmar(uno, primero));
            assertThat(List.of(a.get(20, TimeUnit.SECONDS), b.get(20, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(201, 409);
        }
        comprobar(1, 1, 1, 1);
    }

    @Test
    void rollbackDespuesDeAuditar() throws Exception {
        AuditoriaContract destino = org.springframework.test.util.AopTestUtils.getUltimateTargetObject(auditoria);
        var escriturasVerificadas = new java.util.concurrent.atomic.AtomicBoolean();
        doAnswer(inv -> {
            inv.callRealMethod();
            comprobar(1, 2, 1, 0);
            escriturasVerificadas.set(true);
            throw new IllegalStateException("Fallo de prueba después de auditar");
        }).when(destino).registrar(eq("CONFIRMAR"), eq("matricula"), anyString());
        assertThat(confirmar(uno, primero, ultimo)).isEqualTo(500);
        verify(destino).registrar(eq("CONFIRMAR"), eq("matricula"), anyString());
        assertThat(escriturasVerificadas.get()).isTrue();
        comprobar(0, 0, 2, 1);
    }

    @Test
    void impideMatricularAOtroEstudiante() throws Exception {
        db.update("update usuario set id_estudiante=? where id_usuario=?", uno, usuario);
        assertThat(confirmar(dos, primero)).isEqualTo(403);
        comprobar(0, 0, 2, 1);
    }

    @Test
    void vinculoDobleRestringeAccesoInclusoConPermisosAdministrativos() throws Exception {
        db.update("insert into permiso_perfil values (?, 'seguridad', true, true, true, true)", perfil);
        db.update("""
                insert into docente(id_docente,nombres,apellidos,correo,estado,area_academica)
                values (?,'Docente','Prueba',?,'ACTIVO','Arte')
                """, uno, uno + "@example.invalid");
        when(personas.buscarDocente(uno)).thenReturn(Optional.of(new DocenteRef(uno, "Prueba", true)));
        String nuevo = "dual" + codigo;
        try (var admin = clienteAutenticado(codigo)) {
            String json = """
                    {"identificador":"%s","nombre":"Dual","correo":"%s@example.invalid",
                     "idPerfil":%d,"contrasena":"%s","idEstudiante":"%s","idDocente":"%s"}
                    """.formatted(nuevo, nuevo, perfil, clave, uno, uno);
            var alta = conCsrf(admin, "usuarios").header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json)).build();
            assertThat(admin.send(alta, HttpResponse.BodyHandlers.discarding()).statusCode()).isEqualTo(201);
            try (var c = clienteAutenticado(nuevo)) {
                var me = c.send(HttpRequest.newBuilder(uri("auth/me")).build(), HttpResponse.BodyHandlers.ofString());
                assertThat((String) JsonPath.read(me.body(), "$.idEstudiante")).isEqualTo(uno);
                assertThat((String) JsonPath.read(me.body(), "$.idDocente")).isEqualTo(uno);
                assertThat(c.send(HttpRequest.newBuilder(uri("usuarios")).build(),
                        HttpResponse.BodyHandlers.discarding()).statusCode()).isEqualTo(403);
                for (String id : List.of(uno, dos)) {
                    String datos = """
                            {"idEstudiante":"%s","idPeriodo":%d,"grupos":[%d]}
                            """.formatted(id, periodo, primero);
                    var validar = conCsrf(c, "matriculas/validaciones").header("Content-Type","application/json")
                            .POST(HttpRequest.BodyPublishers.ofString(datos)).build();
                    assertThat(c.send(validar, HttpResponse.BodyHandlers.discarding()).statusCode())
                            .isEqualTo(id.equals(uno) ? 200 : 403);
                }
                assertThat(disponibles(primero)).isEqualTo(2);
            }
        } finally {
            db.update("delete from usuario where identificador=? and id_perfil=?", nuevo, perfil);
            db.update("delete from docente where id_docente=?", uno);
        }
    }

    HttpClient clienteAutenticado(String nombre) throws Exception {
        var cliente = HttpClient.newBuilder().cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL)).build();
        var login = conCsrf(cliente, "auth/login").header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("identificador=" + nombre + "&contrasena=" + clave)).build();
        assertThat(cliente.send(login, HttpResponse.BodyHandlers.discarding()).statusCode()).isEqualTo(204);
        return cliente;
    }
}
