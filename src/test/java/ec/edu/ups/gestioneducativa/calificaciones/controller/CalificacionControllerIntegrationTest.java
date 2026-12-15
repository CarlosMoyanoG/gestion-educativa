package ec.edu.ups.gestioneducativa.calificaciones.controller;

import ec.edu.ups.gestioneducativa.common.contract.AuditoriaContract;
import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.common.contract.UsuarioContexto;
import ec.edu.ups.gestioneducativa.common.exception.GlobalExceptionHandler;
import ec.edu.ups.gestioneducativa.calificaciones.service.CalificacionService;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@SpringBootTest
@Import(CalificacionControllerIntegrationTest.AdaptadoresDePrueba.class)
@Transactional
class CalificacionControllerIntegrationTest {
    @Autowired JdbcTemplate jdbc;
    @PersistenceContext EntityManager entityManager;
    @Autowired SeguridadContract seguridad;
    @Autowired AuditoriaContract auditoria;
    @Autowired CalificacionController controller;
    MockMvc mvc;

    private final Set<String> permisos = new HashSet<>();
    private Datos datos;

    @BeforeEach void prepararDatosPostgres() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
        reset(seguridad, auditoria);
        permisos.clear();
        permisos.addAll(Set.of("calificaciones:consultar", "calificaciones:registrar",
                "calificaciones:calcular", "calificaciones:publicar"));
        String sufijo = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String idEstudiante = "E" + sufijo;
        String idDocente = "D" + sufijo;
        int perfil = insertar("INSERT INTO perfil(nombre) VALUES (?) RETURNING id_perfil", Integer.class, "P-" + sufijo);
        jdbc.update("INSERT INTO docente(id_docente,nombres,apellidos,correo,estado,area_academica) VALUES (?, 'Docente', 'Prueba', ?, 'ACTIVO', 'Pruebas')",
                idDocente, "doc-" + sufijo + "@test.invalid");
        int usuario = insertar("INSERT INTO usuario(id_perfil,identificador,nombre,correo,hash_contrasena,id_docente) VALUES (?,?,?, ?, 'test', ?) RETURNING id_usuario",
                Integer.class, perfil, "U-" + sufijo, "Usuario prueba", "user-" + sufijo + "@test.invalid", idDocente);
        jdbc.update("INSERT INTO estudiante(id_estudiante,nombres,apellidos,fecha_nacimiento,correo,cedula) VALUES (?, 'Estudiante', 'Prueba', DATE '2005-01-01', ?, ?)",
                idEstudiante, "est-" + sufijo + "@test.invalid", sufijo + "01");
        int periodo = insertar("INSERT INTO periodo_lectivo(codigo,fecha_inicio,fecha_fin,estado) VALUES (?, DATE '2020-01-01', DATE '2099-12-31', 'ACTIVO') RETURNING id_periodo",
                Integer.class, "T-" + sufijo);
        int plan = insertar("INSERT INTO plan_estudio(codigo,vigencia_inicio,vigencia_fin) VALUES (?, DATE '2020-01-01', DATE '2099-12-31') RETURNING id_plan",
                Integer.class, "PL-" + sufijo);
        int nivel = insertar("INSERT INTO nivel(id_plan,numero,nombre) VALUES (?,1,'Prueba') RETURNING id_nivel", Integer.class, plan);
        int asignatura = insertar("INSERT INTO asignatura(id_nivel,codigo,nombre,carga_horaria) VALUES (?,?, 'Prueba',1) RETURNING id_asignatura",
                Integer.class, nivel, "AS-" + sufijo);
        int grupo = insertar("INSERT INTO grupo(id_asignatura,id_periodo,codigo,modalidad,cupo,cupos_disponibles) VALUES (?,?,?,'PRESENCIAL',10,10) RETURNING id_grupo",
                Integer.class, asignatura, periodo, "G-" + sufijo);
        jdbc.update("INSERT INTO asignacion_docente(id_grupo,id_docente,rol,vigencia_inicio,vigencia_fin) VALUES (?,?, 'TITULAR', DATE '2020-01-01', DATE '2099-12-31')",
                grupo, idDocente);
        int matricula = insertar("INSERT INTO matricula(numero,id_estudiante,id_periodo,id_usuario,fecha) VALUES (?,?,?, ?, ?) RETURNING id_matricula",
                Integer.class, "M-" + sufijo, idEstudiante, periodo, usuario, LocalDate.now());
        int detalle = insertar("INSERT INTO detalle_matricula(id_matricula,id_estudiante,id_periodo,id_grupo) VALUES (?,?,?,?) RETURNING id_detalle",
                Integer.class, matricula, idEstudiante, periodo, grupo);
        int config = insertar("INSERT INTO configuracion_evaluacion(id_grupo,version,escala_min,escala_max,id_usuario,activa) VALUES (?,1,0,10,?,true) RETURNING id_configuracion",
                Integer.class, grupo, usuario);
        int parcial = insertar("INSERT INTO componente_evaluacion(id_configuracion,id_grupo,nombre,peso) VALUES (?,?, 'Parcial',40) RETURNING id_componente",
                Integer.class, config, grupo);
        int finalId = insertar("INSERT INTO componente_evaluacion(id_configuracion,id_grupo,nombre,peso) VALUES (?,?, 'Final',60) RETURNING id_componente",
                Integer.class, config, grupo);
        datos = new Datos(detalle, grupo, config, parcial, finalId, usuario, idEstudiante, idDocente);
        when(seguridad.usuarioActual()).thenReturn(Optional.of(new UsuarioContexto(usuario, "test-actor", null,
                idDocente, "DOCENTE", Set.copyOf(permisos))));
        when(seguridad.autorizado(anyString(), anyString())).thenAnswer(inv -> permisos.contains(inv.getArgument(0) + ":" + inv.getArgument(1)));
        doNothing().when(auditoria).registrar(anyString(), anyString(), anyString());
    }

    @Test void registraNotaCeroEnPostgresConEstadoInicialNoPublicado() throws Exception {
        putNota(datos.componenteParcial(), "0").andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value(0.00))
                .andExpect(jsonPath("$.estado").value("registrada_no_publicada"));
        assertThat(scalar("SELECT count(*) FROM calificacion WHERE id_detalle=? AND id_componente=? AND valor=0 AND estado='registrada_no_publicada'",
                datos.detalle(), datos.componenteParcial())).isEqualTo(1);
    }

    @Test void rechazaCalificacionFueraDeEscalaSinPersistir() throws Exception {
        putNota(datos.componenteParcial(), "10.01").andExpect(status().isUnprocessableEntity());
        assertThat(scalar("SELECT count(*) FROM calificacion WHERE id_detalle=?", datos.detalle())).isZero();
    }

    @Test void rechazaComponenteInexistente() throws Exception {
        putNota(999999, "8").andExpect(status().isNotFound());
    }

    @Test void docenteSinAsignacionVigenteNoPuedeRegistrar() throws Exception {
        jdbc.update("DELETE FROM asignacion_docente WHERE id_grupo=?", datos.grupo());
        putNota(datos.componenteParcial(), "8").andExpect(status().isForbidden());
        assertThat(scalar("SELECT count(*) FROM calificacion WHERE id_detalle=?", datos.detalle())).isZero();
    }

    @Test void escrituraSinPermisoEsDenegada() throws Exception {
        permisos.remove("calificaciones:registrar");
        putNota(datos.componenteParcial(), "8").andExpect(status().isForbidden());
        assertThat(scalar("SELECT count(*) FROM calificacion WHERE id_detalle=?", datos.detalle())).isZero();
    }

    @Test void identidadAusenteEsDenegada() throws Exception {
        when(seguridad.usuarioActual()).thenReturn(Optional.empty());
        putNota(datos.componenteParcial(), "8").andExpect(status().isUnauthorized());
    }

    @Test void actaCerradaBloqueaRegistroOrdinario() throws Exception {
        jdbc.update("INSERT INTO acta(id_grupo,estado) VALUES (?,'CERRADA')", datos.grupo());
        putNota(datos.componenteParcial(), "8").andExpect(status().isConflict());
    }

    @Test void consultaIncluyeComponentesAusentesComoNoRegistrados() throws Exception {
        mvc.perform(get(ruta("/calificaciones")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.componentes.length()").value(2))
                .andExpect(jsonPath("$.componentes[0].estado").value("no_registrada"))
                .andExpect(jsonPath("$.componentes[0].valor").doesNotExist());
    }

    @Test void estudianteSoloVeValorPublicado() throws Exception {
        putNota(datos.componenteParcial(), "8").andExpect(status().isOk());
        when(seguridad.usuarioActual()).thenReturn(Optional.of(new UsuarioContexto(datos.usuario(), "student", datos.estudiante(),
                null, "ESTUDIANTE", Set.copyOf(permisos))));
        mvc.perform(get(ruta("/calificaciones"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.componentes[0].estado").value("registrada_no_publicada"))
                .andExpect(jsonPath("$.componentes[0].valor").doesNotExist());
    }

    @Test void estudianteNoConsultaDetalleAjeno() throws Exception {
        when(seguridad.usuarioActual()).thenReturn(Optional.of(new UsuarioContexto(datos.usuario(), "student", "OTRO", null,
                "ESTUDIANTE", Set.copyOf(permisos))));
        mvc.perform(get(ruta("/calificaciones"))).andExpect(status().isForbidden());
    }

    @Test void calculaNotaFinalEsperadaConBigDecimal() throws Exception {
        putNota(datos.componenteParcial(), "8").andExpect(status().isOk());
        putNota(datos.componenteFinal(), "9").andExpect(status().isOk());
        mvc.perform(post(ruta("/nota-final/calcular"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value(8.60))
                .andExpect(jsonPath("$.estado").value("registrada_no_publicada"));
        assertThat(jdbc.queryForObject("SELECT valor FROM nota_final WHERE id_detalle=?", java.math.BigDecimal.class, datos.detalle()))
                .isEqualByComparingTo("8.60");
    }

    @Test void notaFinalContinuaNulaSiFaltaUnComponente() throws Exception {
        putNota(datos.componenteParcial(), "8").andExpect(status().isOk());
        mvc.perform(post(ruta("/nota-final/calcular"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").doesNotExist())
                .andExpect(jsonPath("$.estado").value("no_registrada"));
        assertThat(scalar("SELECT valor FROM nota_final WHERE id_detalle=?", datos.detalle())).isNull();
    }

    @Test void ceroParticipaEnElCalculo() throws Exception {
        putNota(datos.componenteParcial(), "0").andExpect(status().isOk());
        putNota(datos.componenteFinal(), "9").andExpect(status().isOk());
        mvc.perform(post(ruta("/nota-final/calcular"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value(5.40));
    }

    @Test void rechazaCalculoSiLosPesosNoSumanCien() throws Exception {
        jdbc.update("UPDATE componente_evaluacion SET peso=50 WHERE id_componente=?", datos.componenteFinal());
        putNota(datos.componenteParcial(), "8").andExpect(status().isOk());
        putNota(datos.componenteFinal(), "9").andExpect(status().isOk());
        mvc.perform(post(ruta("/nota-final/calcular"))).andExpect(status().isUnprocessableEntity());
        assertThat(scalar("SELECT count(*) FROM nota_final WHERE id_detalle=?", datos.detalle())).isZero();
    }

    @Test void modificarCalificacionInvalidaNotaFinalAnterior() throws Exception {
        registrarDosYCalcular();
        putNota(datos.componenteParcial(), "7").andExpect(status().isOk());
        mvc.perform(get(ruta("/nota-final"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").doesNotExist())
                .andExpect(jsonPath("$.estado").value("no_registrada"));
    }

    @Test void publicarCalificacionRequierePermisoDeCoordinacion() throws Exception {
        putNota(datos.componenteParcial(), "8").andExpect(status().isOk());
        permisos.remove("calificaciones:publicar");
        mvc.perform(post(ruta("/calificaciones/" + datos.componenteParcial() + "/publicar")))
                .andExpect(status().isForbidden());
        assertThat(jdbc.queryForObject("SELECT estado FROM calificacion WHERE id_detalle=? AND id_componente=?",
                String.class, datos.detalle(), datos.componenteParcial())).isEqualTo("registrada_no_publicada");
    }

    @Test void soloCoordinacionPublicaYNotaPublicadaNoSeEdita() throws Exception {
        putNota(datos.componenteParcial(), "8").andExpect(status().isOk());
        mvc.perform(post(ruta("/calificaciones/" + datos.componenteParcial() + "/publicar")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("publicada"));
        putNota(datos.componenteParcial(), "7").andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("SELECT valor FROM calificacion WHERE id_detalle=? AND id_componente=?",
                java.math.BigDecimal.class, datos.detalle(), datos.componenteParcial())).isEqualByComparingTo("8.00");
    }

    @Test void finalCalculadaNoSePublicaAutomaticamente() throws Exception {
        registrarDosYCalcular();
        assertThat(jdbc.queryForObject("SELECT estado FROM nota_final WHERE id_detalle=?", String.class, datos.detalle()))
                .isEqualTo("registrada_no_publicada");
    }

    @Test void finalPublicadaValidaActualidadYQuedaDisponibleAlEstudiante() throws Exception {
        registrarDosYCalcular();
        mvc.perform(post(ruta("/nota-final/publicar"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("publicada"));
        when(seguridad.usuarioActual()).thenReturn(Optional.of(new UsuarioContexto(datos.usuario(), "student", datos.estudiante(),
                null, "ESTUDIANTE", Set.copyOf(permisos))));
        mvc.perform(get(ruta("/nota-final"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value(8.60)).andExpect(jsonPath("$.estado").value("publicada"));
    }

    @Test void finalDesactualizadaNoPuedePublicarse() throws Exception {
        registrarDosYCalcular();
        jdbc.update("UPDATE calificacion SET valor=7 WHERE id_detalle=? AND id_componente=?", datos.detalle(), datos.componenteParcial());
        entityManager.clear();
        mvc.perform(post(ruta("/nota-final/publicar"))).andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("SELECT estado FROM nota_final WHERE id_detalle=?", String.class, datos.detalle()))
                .isEqualTo("registrada_no_publicada");
    }

    @Test void versionesDeCalificacionNoSeCombinan() throws Exception {
        int versionAnterior = insertar("INSERT INTO configuracion_evaluacion(id_grupo,version,escala_min,escala_max,id_usuario,activa) VALUES (?,2,0,10,?,false) RETURNING id_configuracion",
                Integer.class, datos.grupo(), datos.usuario());
        int componenteAnterior = insertar("INSERT INTO componente_evaluacion(id_configuracion,id_grupo,nombre,peso) VALUES (?,?, 'Histórico',100) RETURNING id_componente",
                Integer.class, versionAnterior, datos.grupo());
        jdbc.update("INSERT INTO calificacion(id_detalle,id_grupo,id_componente,id_configuracion,valor,estado) VALUES (?,?,?,?,8,'registrada_no_publicada')",
                datos.detalle(), datos.grupo(), componenteAnterior, versionAnterior);
        mvc.perform(post(ruta("/nota-final/calcular"))).andExpect(status().isConflict());
    }

    private void registrarDosYCalcular() throws Exception {
        putNota(datos.componenteParcial(), "8").andExpect(status().isOk());
        putNota(datos.componenteFinal(), "9").andExpect(status().isOk());
        mvc.perform(post(ruta("/nota-final/calcular"))).andExpect(status().isOk());
    }

    private org.springframework.test.web.servlet.ResultActions putNota(Integer idComponente, String valor) throws Exception {
        return mvc.perform(put(ruta("/calificaciones/" + idComponente)).contentType(APPLICATION_JSON)
                .content("{\"valor\":" + valor + "}"));
    }

    private String ruta(String sufijo) { return "/api/v1/matriculas/detalles/" + datos.detalle() + sufijo; }

    private <T> T insertar(String sql, Class<T> tipo, Object... args) {
        return jdbc.queryForObject(sql, tipo, args);
    }

    private Integer scalar(String sql, Object... args) { return jdbc.queryForObject(sql, Integer.class, args); }

    private record Datos(Integer detalle, Integer grupo, Integer configuracion, Integer componenteParcial,
            Integer componenteFinal, Integer usuario, String estudiante, String docente) { }

    @TestConfiguration(proxyBeanMethods = false)
    static class AdaptadoresDePrueba {
        @Bean SeguridadContract seguridadCalificacionesDePrueba() { return mock(SeguridadContract.class); }
        @Bean AuditoriaContract auditoriaCalificacionesDePrueba() { return mock(AuditoriaContract.class); }
    }
}
