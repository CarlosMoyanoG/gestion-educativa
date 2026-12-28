package ec.edu.ups.gestioneducativa.matricula.service;

import ec.edu.ups.gestioneducativa.seguridad.model.*;
import ec.edu.ups.gestioneducativa.matricula.model.*;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.support.TransactionTemplate;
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
    @MockitoSpyBean OfertaAcademicaConsultaContract oferta;
    @MockitoSpyBean RubrosConsultaContract rubros;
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
        doReturn(aplicables()).when(rubros).buscarRubrosAplicables(eq(periodo), any());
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
    void rubroNegativoImpideConfirmarSinConsumirCupos() throws Exception {
        var invalido = new RubroRef(rubro, periodo, cuenta, "R", "Prueba", new BigDecimal("-0.01"));
        doReturn(List.of(invalido)).when(rubros).buscarRubrosAplicables(eq(periodo), any());
        assertThat(confirmar(uno, primero, ultimo)).isEqualTo(422);
        comprobar(0, 0, 2, 1);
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

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"validaciones", "confirmaciones"})
    void catalogoCaidoDevuelve503SinEscrituras(String operacion) throws Exception {
        when(personas.buscarEstudiante(uno)).thenThrow(new SeleccionService.CatalogoNoDisponible());
        String ruta = "matriculas/" + operacion;
        try (var cliente = clienteAutenticado(codigo)) {
            String json = """
                    {"idEstudiante":"%s","idPeriodo":%d,"grupos":[%d]}
                    """.formatted(uno, periodo, primero);
            var post = conCsrf(cliente, ruta).header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json)).build();
            var respuesta = cliente.send(post, HttpResponse.BodyHandlers.ofString());
            assertThat(respuesta.statusCode()).isEqualTo(503);
            assertThat(JsonPath.parse(respuesta.body()).<String>read("$.path")).isEqualTo("/api/v1/" + ruta);
            comprobar(0, 0, 2, 1);
        }
    }

    @Autowired EntityManager em;
    @Autowired TransactionTemplate transaccion;

    @Test
    void relacionesDeSoloLecturaConservanLasClavesDeLaConfirmacion() throws Exception {
        assertThat(confirmar(uno, primero)).isEqualTo(201);
        int id = valor("select id_matricula from matricula where id_periodo=?", periodo);
        int detalle = valor("select id_detalle from detalle_matricula where id_periodo=?", periodo);
        var claveRubro = new MatriculaRubro.Key(id, rubro);
        transaccion.executeWithoutResult(tx -> {
            tx.setRollbackOnly();
            var sesion = em.unwrap(org.hibernate.Session.class);
            var cabecera = new Matricula();
            cabecera.setIdMatricula(id);
            var linea = new DetalleMatricula();
            linea.setIdDetalle(detalle);
            var m = sesion.getReference(cabecera);
            var d = sesion.getReference(linea);
            var r = em.find(MatriculaRubro.class, claveRubro);
            m.setEstudiante(null);
            m.setPeriodoLectivo(null);
            m.setUsuario(null);
            d.setMatricula(null);
            d.setGrupo(null);
            r.setMatricula(null);
            r.setRubro(null);
            em.flush();
            em.clear();

            m = em.find(Matricula.class, id);
            d = em.find(DetalleMatricula.class, detalle);
            r = em.find(MatriculaRubro.class, claveRubro);
            assertThat(m.getIdMatricula()).isEqualTo(id);
            assertThat(m.getNumero()).isEqualTo("MAT-" + id);
            assertThat(m.getFecha()).isEqualTo(db.queryForObject(
                    "select fecha from matricula where id_matricula=?", LocalDate.class, id));
            assertThat(m.getIdEstudiante()).isEqualTo(uno);
            assertThat(m.getEstudiante().getIdEstudiante()).isEqualTo(uno);
            assertThat(m.getIdPeriodo()).isEqualTo(periodo);
            assertThat(m.getPeriodoLectivo().getIdPeriodo()).isEqualTo(periodo);
            assertThat(m.getIdUsuario()).isEqualTo(usuario);
            assertThat(m.getUsuario().getIdUsuario()).isEqualTo(usuario);
            assertThat(d.getIdMatricula()).isEqualTo(id);
            assertThat(d.getIdPeriodo()).isEqualTo(periodo);
            assertThat(d.getMatricula().getNumero()).isEqualTo(m.getNumero());
            assertThat(d.getGrupo().getIdGrupo()).isEqualTo(primero);
            assertThat(r.getIdMatricula()).isEqualTo(id);
            assertThat(r.getIdPeriodo()).isEqualTo(periodo);
            assertThat(r.getIdRubro()).isEqualTo(rubro);
            assertThat(r.getImporteAplicado()).isEqualByComparingTo("12.35");
            assertThat(r.getMatricula().getNumero()).isEqualTo(m.getNumero());
            assertThat(r.getRubro().getIdRubro()).isEqualTo(rubro);
        });
    }

    @Test
    void persisteDetalleYRubroPorClavesEscalaresSinCargarCatalogos() throws Exception {
        assertThat(confirmar(uno, primero)).isEqualTo(201);
        int id = valor("select id_matricula from matricula where id_periodo=?", periodo);
        transaccion.executeWithoutResult(tx -> {
            tx.setRollbackOnly();
            db.update("delete from matricula_rubro where id_matricula=?", id);
            var d = new DetalleMatricula();
            d.setIdMatricula(id);
            d.setIdEstudiante(uno);
            d.setIdPeriodo(periodo);
            d.setIdGrupo(ultimo);
            em.persist(d);
            var r = new MatriculaRubro();
            r.setIdMatricula(id);
            r.setIdPeriodo(periodo);
            r.setIdRubro(rubro);
            r.setImporteAplicado(new BigDecimal("12.35"));
            em.persist(r);
            em.flush();
            em.clear();
            assertThat(em.find(DetalleMatricula.class, d.getIdDetalle()).getMatricula().getIdEstudiante())
                    .isEqualTo(uno);
            var aplicado = em.find(MatriculaRubro.class, new MatriculaRubro.Key(id, rubro));
            assertThat(aplicado.getImporteAplicado()).isEqualByComparingTo("12.35");
            assertThat(aplicado.getRubro().getIdPeriodo()).isEqualTo(periodo);
        });
        comprobar(1, 1, 1, 1);
    }

    @Test
    void auditoriaConservaActorYPerfilAunqueSeDesvinculenLasAsociaciones() throws Exception {
        var inicio = java.time.Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        assertThat(confirmar(uno, primero)).isEqualTo(201);
        int id = valor("select id_matricula from matricula where id_periodo=?", periodo);
        long evento = db.queryForObject("""
                select id_auditoria from auditoria where id_usuario=? and entidad='matricula'
                """, Long.class, usuario);
        transaccion.executeWithoutResult(tx -> {
            tx.setRollbackOnly();
            var sesion = em.unwrap(org.hibernate.Session.class);
            var referencia = new Auditoria();
            referencia.setIdAuditoria(evento);
            var actor = new Usuario();
            actor.setIdUsuario(usuario);
            var rol = new Perfil();
            rol.setIdPerfil(perfil);
            var clave = new PermisoPerfil.Key(perfil, "matricula");
            sesion.getReference(referencia).setUsuario(null);
            sesion.getReference(actor).setPerfil(null);
            sesion.getReference(rol).setNombre("nuevo-" + codigo);
            em.find(PermisoPerfil.class, clave).setPerfil(null);
            em.flush();
            em.clear();

            var a = em.find(Auditoria.class, evento);
            assertThat(a.getIdAuditoria()).isEqualTo(evento);
            assertThat(a.getOperacion()).isEqualTo("CONFIRMAR");
            assertThat(a.getEntidad()).isEqualTo("matricula");
            assertThat(a.getIdRegistro()).isEqualTo(Integer.toString(id));
            assertThat(a.getFecha().toInstant()).isBetween(inicio, java.time.Instant.now());
            assertThat(a.getIdUsuario()).isEqualTo(usuario);
            assertThat(a.getUsuario().getIdentificador()).isEqualTo(codigo);
            var asignado = a.getUsuario().getPerfil();
            assertThat(asignado.getIdPerfil()).isEqualTo(perfil);
            assertThat(asignado.getNombre()).isEqualTo("nuevo-" + codigo);
            assertThat(em.find(PermisoPerfil.class, clave).getPerfil().getIdPerfil()).isEqualTo(perfil);
        });
        assertThat(db.queryForObject("select nombre from perfil where id_perfil=?", String.class, perfil))
                .isEqualTo(codigo);
    }

    @Test
    void claveDeRubroDistingueAmbasPartesDeLaIdentidad() {
        var clave = new MatriculaRubro.Key(400, 500);
        var importes = Map.of(clave, new BigDecimal("12.35"),
                new MatriculaRubro.Key(401, 500), BigDecimal.ZERO);
        assertThat(importes.get(new MatriculaRubro.Key(401, 500))).isEqualByComparingTo("0");
        assertThat(importes.get(new MatriculaRubro.Key(400, 500))).isEqualByComparingTo("12.35");
        assertThat(clave).isNotEqualTo(new MatriculaRubro.Key(401, 500))
                .isNotEqualTo(new MatriculaRubro.Key(400, 501));
    }
}
