package ec.edu.ups.gestioneducativa.calificaciones.controller;

import ec.edu.ups.gestioneducativa.common.contract.AuditoriaContract;
import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.common.contract.UsuarioContexto;
import ec.edu.ups.gestioneducativa.common.exception.GlobalExceptionHandler;
import ec.edu.ups.gestioneducativa.calificaciones.service.CalificacionService;
import ec.edu.ups.gestioneducativa.calificaciones.controller.ActaController;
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
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.transaction.TestTransaction;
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
    @Autowired ActaController actaController;
    MockMvc mvc;

    private final Set<String> permisos = new HashSet<>();
    private Datos datos;

    @BeforeEach void prepararDatosPostgres() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(controller, actaController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
        reset(seguridad, auditoria);
        permisos.clear();
        permisos.addAll(Set.of("calificaciones:consultar", "calificaciones:registrar",
                "calificaciones:calcular", "calificaciones:publicar", "calificaciones:rectificar",
                "calificaciones:cerrar_acta", "calificaciones:consultar_acta",
                "calificaciones:consultar_rectificaciones"));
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

    @Test void consultaActaAbiertaYNotasPendientes() throws Exception {
        mvc.perform(get(rutaActa())).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ABIERTA"))
                .andExpect(jsonPath("$.notasPendientes").value(1));
    }

    @Test void cierreExitosoExigeNotaFinalPublicadaVigenteYAudita() throws Exception {
        prepararNotaFinalPublicada();
        mvc.perform(post(rutaActa("/cerrar"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CERRADA"))
                .andExpect(jsonPath("$.idConfiguracion").value(datos.configuracion()))
                .andExpect(jsonPath("$.fechaCierre").exists())
                .andExpect(jsonPath("$.notasPendientes").value(0));
        assertThat(jdbc.queryForObject("SELECT estado FROM acta WHERE id_grupo=?", String.class, datos.grupo()))
                .isEqualTo("CERRADA");
        verify(auditoria).registrar("CERRAR_ACTA", "acta", jdbc.queryForObject(
                "SELECT id_acta::text FROM acta WHERE id_grupo=?", String.class, datos.grupo()));
    }

    @Test void rechazaCierreConNotaFinalAusenteONoPublicada() throws Exception {
        mvc.perform(post(rutaActa("/cerrar"))).andExpect(status().isConflict());
        assertThat(scalar("SELECT count(*) FROM acta WHERE id_grupo=? AND estado='CERRADA'", datos.grupo())).isZero();
    }

    @Test void rechazaCierreConNotaFinalDesactualizada() throws Exception {
        prepararNotaFinalPublicada();
        jdbc.update("UPDATE calificacion SET valor=7 WHERE id_detalle=? AND id_componente=?",
                datos.detalle(), datos.componenteParcial());
        entityManager.clear();
        mvc.perform(post(rutaActa("/cerrar"))).andExpect(status().isConflict());
        assertThat(scalar("SELECT count(*) FROM acta WHERE id_grupo=? AND estado='CERRADA'", datos.grupo())).isZero();
    }

    @Test void rechazaCierreDuplicado() throws Exception {
        prepararNotaFinalPublicada();
        mvc.perform(post(rutaActa("/cerrar"))).andExpect(status().isOk());
        mvc.perform(post(rutaActa("/cerrar"))).andExpect(status().isConflict());
    }

    @Test void permisosDeCierreYRectificacionSonObligatorios() throws Exception {
        permisos.remove("calificaciones:cerrar_acta");
        mvc.perform(post(rutaActa("/cerrar"))).andExpect(status().isForbidden());
        permisos.remove("calificaciones:rectificar");
        mvc.perform(post(ruta("/calificaciones/999999/rectificar")).contentType(APPLICATION_JSON)
                .content("{\"nuevoValor\":7,\"motivo\":\"Corrección\"}"))
                .andExpect(status().isForbidden());
    }

    @Test void actaCerradaBloqueaModificacionOrdinaria() throws Exception {
        prepararNotaFinalPublicada();
        mvc.perform(post(rutaActa("/cerrar"))).andExpect(status().isOk());
        putNota(datos.componenteParcial(), "7").andExpect(status().isConflict());
    }

    @Test void rectificacionAutorizadaConservaTrazabilidadEInvalidaFinal() throws Exception {
        prepararNotaFinalPublicada();
        mvc.perform(post(rutaActa("/cerrar"))).andExpect(status().isOk());
        Integer idCalificacion = jdbc.queryForObject("SELECT id_calificacion FROM calificacion WHERE id_detalle=? AND id_componente=?",
                Integer.class, datos.detalle(), datos.componenteParcial());
        mvc.perform(post(ruta("/calificaciones/" + idCalificacion + "/rectificar")).contentType(APPLICATION_JSON)
                        .content("{\"nuevoValor\":7,\"motivo\":\"Corrección autorizada de evaluación\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorAnterior").value(8.00))
                .andExpect(jsonPath("$.valorNuevo").value(7.00))
                .andExpect(jsonPath("$.idAutor").value(datos.usuario()))
                .andExpect(jsonPath("$.idAutorizador").value(datos.usuario()));
        assertThat(jdbc.queryForObject("SELECT estado FROM acta WHERE id_grupo=?", String.class, datos.grupo()))
                .isEqualTo("CERRADA");
        assertThat(jdbc.queryForObject("SELECT estado FROM calificacion WHERE id_calificacion=?", String.class, idCalificacion))
                .isEqualTo("registrada_no_publicada");
        assertThat(jdbc.queryForObject("SELECT valor FROM nota_final WHERE id_detalle=?", java.math.BigDecimal.class, datos.detalle()))
                .isNull();
        assertThat(scalar("SELECT count(*) FROM rectificacion WHERE id_calificacion=? AND motivo=? AND valor_anterior=8 AND valor_nuevo=7",
                idCalificacion, "Corrección autorizada de evaluación")).isEqualTo(1);
        mvc.perform(get(rutaActa("/rectificaciones"))).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].motivo").value("Corrección autorizada de evaluación"));
    }

    @Test void rechazaRectificacionSinMotivoOFueraDeEscala() throws Exception {
        putNota(datos.componenteParcial(), "8").andExpect(status().isOk());
        Integer idCalificacion = jdbc.queryForObject("SELECT id_calificacion FROM calificacion WHERE id_detalle=? AND id_componente=?",
                Integer.class, datos.detalle(), datos.componenteParcial());
        mvc.perform(post(ruta("/calificaciones/" + idCalificacion + "/rectificar")).contentType(APPLICATION_JSON)
                .content("{\"nuevoValor\":7,\"motivo\":\" \"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post(ruta("/calificaciones/" + idCalificacion + "/rectificar")).contentType(APPLICATION_JSON)
                .content("{\"nuevoValor\":11,\"motivo\":\"Corrección\"}"))
                .andExpect(status().isUnprocessableEntity());
        assertThat(scalar("SELECT count(*) FROM rectificacion WHERE id_calificacion=?", idCalificacion)).isZero();
    }

    @Test void recalculoYRepublicacionPosterioresALaRectificacionSePermitenSinReabrirActa() throws Exception {
        prepararNotaFinalPublicada();
        mvc.perform(post(rutaActa("/cerrar"))).andExpect(status().isOk());
        Integer idCalificacion = jdbc.queryForObject("SELECT id_calificacion FROM calificacion WHERE id_detalle=? AND id_componente=?",
                Integer.class, datos.detalle(), datos.componenteParcial());
        mvc.perform(post(ruta("/calificaciones/" + idCalificacion + "/rectificar")).contentType(APPLICATION_JSON)
                .content("{\"nuevoValor\":7,\"motivo\":\"Corrección posterior al cierre\"}"))
                .andExpect(status().isOk());
        mvc.perform(post(ruta("/calificaciones/" + datos.componenteFinal() + "/publicar")))
                .andExpect(status().isConflict());
        mvc.perform(post(ruta("/nota-final/calcular"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value(8.20))
                .andExpect(jsonPath("$.estado").value("registrada_no_publicada"));
        mvc.perform(post(ruta("/nota-final/publicar"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("publicada"));
        assertThat(jdbc.queryForObject("SELECT estado FROM acta WHERE id_grupo=?", String.class, datos.grupo()))
                .isEqualTo("CERRADA");
    }

    @Test void rectificacionDeNotaFinalDebeCoincidirConElCalculoVigente() throws Exception {
        registrarDosYCalcular();
        mvc.perform(post(ruta("/nota-final/rectificar")).contentType(APPLICATION_JSON)
                .content("{\"nuevoValor\":8.6,\"motivo\":\"Validación documentada\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tipo").value("NOTA_FINAL"));
        mvc.perform(post(ruta("/nota-final/rectificar")).contentType(APPLICATION_JSON)
                .content("{\"nuevoValor\":9,\"motivo\":\"No debe alterar el cálculo\"}"))
                .andExpect(status().isConflict());
        assertThat(scalar("SELECT count(*) FROM rectificacion WHERE id_detalle=?", datos.detalle())).isEqualTo(1);
    }

    @Test void falloDeAuditoriaRevierteLaRectificacionCompleta() throws Exception {
        putNota(datos.componenteParcial(), "8").andExpect(status().isOk());
        Integer idCalificacion = jdbc.queryForObject("SELECT id_calificacion FROM calificacion WHERE id_detalle=? AND id_componente=?",
                Integer.class, datos.detalle(), datos.componenteParcial());
        doAnswer(inv -> {
            if ("RECTIFICAR_CALIFICACION".equals(inv.getArgument(0))) throw new IllegalStateException("auditoría no disponible");
            return null;
        }).when(auditoria).registrar(anyString(), anyString(), anyString());
        mvc.perform(post(ruta("/calificaciones/" + idCalificacion + "/rectificar")).contentType(APPLICATION_JSON)
                .content("{\"nuevoValor\":7,\"motivo\":\"Auditoría debe confirmar\"}"))
                .andExpect(status().isInternalServerError());
        assertThat(TestTransaction.isFlaggedForRollback()).isTrue();
    }

    private void registrarDosYCalcular() throws Exception {
        putNota(datos.componenteParcial(), "8").andExpect(status().isOk());
        putNota(datos.componenteFinal(), "9").andExpect(status().isOk());
        mvc.perform(post(ruta("/nota-final/calcular"))).andExpect(status().isOk());
    }

    private void prepararNotaFinalPublicada() throws Exception {
        registrarDosYCalcular();
        mvc.perform(post(ruta("/nota-final/publicar"))).andExpect(status().isOk());
    }

    private org.springframework.test.web.servlet.ResultActions putNota(Integer idComponente, String valor) throws Exception {
        return mvc.perform(put(ruta("/calificaciones/" + idComponente)).contentType(APPLICATION_JSON)
                .content("{\"valor\":" + valor + "}"));
    }

    private String ruta(String sufijo) { return "/api/v1/matriculas/detalles/" + datos.detalle() + sufijo; }
    private String rutaActa() { return "/api/v1/grupos/" + datos.grupo() + "/acta"; }
    private String rutaActa(String sufijo) { return rutaActa() + sufijo; }

    private <T> T insertar(String sql, Class<T> tipo, Object... args) {
        return jdbc.queryForObject(sql, tipo, args);
    }

    private Integer scalar(String sql, Object... args) { return jdbc.queryForObject(sql, Integer.class, args); }

    private record Datos(Integer detalle, Integer grupo, Integer configuracion, Integer componenteParcial,
            Integer componenteFinal, Integer usuario, String estudiante, String docente) { }

    @TestConfiguration(proxyBeanMethods = false)
    static class AdaptadoresDePrueba {
        @Bean @Primary SeguridadContract seguridadCalificacionesDePrueba() { return mock(SeguridadContract.class); }
        @Bean @Primary AuditoriaContract auditoriaCalificacionesDePrueba() { return mock(AuditoriaContract.class); }
    }
}
