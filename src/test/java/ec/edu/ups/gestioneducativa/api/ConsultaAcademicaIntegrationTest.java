package ec.edu.ups.gestioneducativa.api;

import ec.edu.ups.gestioneducativa.api.controller.ConsultaAcademicaController;
import ec.edu.ups.gestioneducativa.api.web.RegistroConsultaApiFilter;
import ec.edu.ups.gestioneducativa.calificaciones.service.ConsultaAcademicaCompletaService;
import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.common.exception.GlobalExceptionHandler;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@SpringBootTest
@Import(ConsultaAcademicaIntegrationTest.AdaptadoresPrueba.class)
class ConsultaAcademicaIntegrationTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired ConsultaAcademicaController controller;
    @Autowired RegistroConsultaApiFilter filter;
    @Autowired ConsumidoresApiContract consumers;
    @Autowired PersonasConsultaContract people;
    @Autowired PeriodosConsultaContract periods;
    @Autowired NotasPublicadasContract notasPublicadas;
    MockMvc mvc;
    String studentId, cedula, periodCode;
    int periodId, consumerId, profileId, userId;
    String basic;
    OffsetDateTime testStartedAt;

    @BeforeEach void setup() {
        testStartedAt = OffsetDateTime.now(ZoneOffset.UTC).minusSeconds(1);
        mvc = MockMvcBuilders.standaloneSetup(controller).addFilters((Filter) filter)
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        reset(consumers, people, periods);
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        studentId = "E" + suffix;
        cedula = suffix + "0";
        periodCode = "P" + suffix;
        profileId = scalar("INSERT INTO perfil(nombre) VALUES (?) RETURNING id_perfil", "P-API-" + suffix);
        userId = scalar("INSERT INTO usuario(id_perfil,identificador,nombre,correo,hash_contrasena) VALUES (?,?,?,?,?) RETURNING id_usuario",
                profileId, "U-API-" + suffix, "Usuario", "api-user-" + suffix + "@test.invalid", "hash");
        jdbc.update("INSERT INTO estudiante(id_estudiante,nombres,apellidos,fecha_nacimiento,correo,cedula) VALUES (?,?,?,DATE '2005-01-01',?,?)",
                studentId, "Estudiante", "Prueba", "student-" + suffix + "@test.invalid", cedula);
        periodId = scalar("INSERT INTO periodo_lectivo(codigo,fecha_inicio,fecha_fin,estado) VALUES (?,DATE '2020-01-01',DATE '2099-12-31','ACTIVO') RETURNING id_periodo", periodCode);
        consumerId = scalar("INSERT INTO consumidor_api(identificador,nombre,hash_credencial,activo,permite_consulta_academica) VALUES (?,?,?,true,true) RETURNING id_consumidor",
                "consumer-" + suffix, "Consumer", "never-logged");
        basic = "Basic " + Base64.getEncoder().encodeToString(("consumer-" + suffix + ":secret").getBytes(StandardCharsets.UTF_8));
        when(consumers.autenticarYAutorizar(anyString(), anyString(), eq("permite_consulta_academica")))
                .thenReturn(new ConsumidorApiContexto(consumerId, "consumer-" + suffix, true, true,
                        AutorizacionConsumidorApi.AUTENTICADO_AUTORIZADO));
        when(people.buscarEstudiantePorCedula(cedula)).thenReturn(Optional.of(new EstudianteRef(studentId, cedula, "Estudiante", "Prueba")));
        when(periods.buscarPeriodoPorCodigo(periodCode)).thenReturn(Optional.of(new PeriodoRef(periodId, periodCode,
                LocalDate.of(2020,1,1), LocalDate.of(2099,12,31), true)));
    }

    @AfterEach void cleanup() {
        if (studentId == null) return;
        jdbc.update("DELETE FROM registro_consulta_api WHERE fecha_hora>=?", testStartedAt);
        jdbc.update("DELETE FROM consumidor_api WHERE id_consumidor=?", consumerId);
        jdbc.update("DELETE FROM calificacion WHERE id_detalle IN (SELECT id_detalle FROM detalle_matricula WHERE id_estudiante=?)", studentId);
        jdbc.update("DELETE FROM rectificacion WHERE id_detalle IN (SELECT id_detalle FROM detalle_matricula WHERE id_estudiante=?)", studentId);
        jdbc.update("DELETE FROM nota_final WHERE id_detalle IN (SELECT id_detalle FROM detalle_matricula WHERE id_estudiante=?)", studentId);
        jdbc.update("DELETE FROM detalle_matricula WHERE id_estudiante=?", studentId);
        jdbc.update("DELETE FROM matricula WHERE id_estudiante=?", studentId);
        jdbc.update("DELETE FROM componente_evaluacion WHERE id_grupo IN (SELECT id_grupo FROM grupo WHERE id_periodo=?)", periodId);
        jdbc.update("DELETE FROM configuracion_evaluacion WHERE id_grupo IN (SELECT id_grupo FROM grupo WHERE id_periodo=?)", periodId);
        jdbc.update("DELETE FROM grupo WHERE id_periodo=?", periodId);
        jdbc.update("DELETE FROM asignatura WHERE codigo LIKE ?", "A" + studentId + "%");
        jdbc.update("DELETE FROM asignatura WHERE codigo LIKE ?", "B" + studentId + "%");
        jdbc.update("DELETE FROM nivel WHERE id_plan IN (SELECT id_plan FROM plan_estudio WHERE codigo=?)", "PL" + studentId);
        jdbc.update("DELETE FROM plan_estudio WHERE codigo=?", "PL" + studentId);
        jdbc.update("DELETE FROM estudiante WHERE id_estudiante=?", studentId);
        jdbc.update("DELETE FROM periodo_lectivo WHERE id_periodo=?", periodId);
        jdbc.update("DELETE FROM usuario WHERE id_usuario=?", userId);
        jdbc.update("DELETE FROM perfil WHERE id_perfil=?", profileId);
    }

    @Test void cp06ConservaMateriasEstadosYOcultaValoresNoPublicados() throws Exception {
        int plan = scalar("INSERT INTO plan_estudio(codigo,vigencia_inicio,vigencia_fin) VALUES (?,DATE '2020-01-01',DATE '2099-12-31') RETURNING id_plan", "PL" + studentId);
        int level = scalar("INSERT INTO nivel(id_plan,numero,nombre) VALUES (?,1,'Nivel') RETURNING id_nivel", plan);
        int subject1 = subject(level, "A" + studentId, "Álgebra");
        int subject2 = subject(level, "B" + studentId, "Historia");
        int group1 = group(subject1, "1" + studentId.substring(1));
        int group2 = group(subject2, "2" + studentId.substring(1));
        int enrollment = enrollment(group1, "M1" + studentId);
        int enrollment2 = enrollment(group2, "M2" + studentId);
        int config1 = config(group1);
        int config2 = config(group2);
        int unpub = component(config1, group1, "Tarea");
        int zero = component(config1, group1, "Parcial");
        int positive = component(config1, group1, "Examen");
        int absent = component(config2, group2, "Proyecto");
        jdbc.update("INSERT INTO calificacion(id_detalle,id_grupo,id_componente,id_configuracion,valor,estado) VALUES (?,?,?,?,8.50,'registrada_no_publicada')", enrollment, group1, unpub, config1);
        jdbc.update("INSERT INTO calificacion(id_detalle,id_grupo,id_componente,id_configuracion,valor,estado) VALUES (?,?,?,?,0,'publicada')", enrollment, group1, zero, config1);
        jdbc.update("INSERT INTO calificacion(id_detalle,id_grupo,id_componente,id_configuracion,valor,estado) VALUES (?,?,?,?,9.25,'publicada')", enrollment, group1, positive, config1);
        jdbc.update("INSERT INTO nota_final(id_detalle,id_grupo,valor,estado) VALUES (?,? ,NULL,'no_registrada')", enrollment, group1);
        jdbc.update("INSERT INTO nota_final(id_detalle,id_grupo,id_configuracion,valor,estado) VALUES (?,?,?,7.50,'publicada')",
                enrollment2, group2, config2);
        jdbc.update("INSERT INTO rectificacion(id_detalle,valor_anterior,valor_nuevo,id_autor,id_autorizador,motivo) VALUES (?,8,9,?,?,'Rectificación de prueba')",
                enrollment, userId, userId);
        mvc.perform(get("/api/v1/consultas-academicas/calificaciones").header("Authorization", basic)
                        .param("cedula", cedula).param("periodo", periodCode))
                .andExpect(status().isOk()).andExpect(jsonPath("$.asignaturas.length()").value(2))
                .andExpect(jsonPath("$.asignaturas[0].componentes.length()").value(3))
                .andExpect(jsonPath("$.asignaturas[0].componentes[0].estado").value("registrada_no_publicada"))
                .andExpect(jsonPath("$.asignaturas[0].componentes[0].valor").doesNotExist())
                .andExpect(jsonPath("$.asignaturas[0].componentes[1].valor").value(0.0))
                .andExpect(jsonPath("$.asignaturas[0].componentes[2].valor").value(9.25))
                .andExpect(jsonPath("$.asignaturas[1].componentes[0].estado").value("no_registrada"))
                .andExpect(jsonPath("$.asignaturas[1].componentes[0].valor").doesNotExist())
                .andExpect(jsonPath("$.asignaturas[0].estadoNotaFinal").value("no_registrada"))
                .andExpect(jsonPath("$.asignaturas[0].notaFinal").doesNotExist())
                .andExpect(header().exists("X-Request-ID"));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM registro_consulta_api WHERE fecha_hora>=? AND id_consumidor=? AND codigo_respuesta=200", Integer.class, testStartedAt, consumerId)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM rectificacion r JOIN detalle_matricula d ON d.id_detalle=r.id_detalle WHERE d.id_estudiante=?", Integer.class, studentId)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM registro_consulta_api WHERE fecha_hora>=? AND (id_solicitud LIKE '%secret%' OR id_solicitud LIKE '%Authorization%')", Integer.class, testStartedAt)).isZero();
        assertThat(enrollment2).isNotEqualTo(enrollment);
        assertThat(absent).isNotEqualTo(unpub);
        assertThat(notasPublicadas.consultarNotasPublicadas(studentId, periodId))
                .containsExactly(new NotaPublicadaRef("B" + studentId, "Historia", "2" + studentId.substring(1),
                        EstadoNotaConsulta.publicada, new BigDecimal("7.50")));
    }

    @Test void cp07ValidaAntesDeConsultarYRegistraErroresSinConsumidorFicticio() throws Exception {
        mvc.perform(get("/api/v1/consultas-academicas/calificaciones").param("cedula", cedula).param("periodo", periodCode))
                .andExpect(status().isUnauthorized());
        when(consumers.autenticarYAutorizar(anyString(), anyString(), anyString())).thenReturn(
                new ConsumidorApiContexto(null, null, false, false, AutorizacionConsumidorApi.NO_AUTENTICADO));
        mvc.perform(get("/api/v1/consultas-academicas/calificaciones").header("Authorization", basic).param("cedula", cedula).param("periodo", periodCode))
                .andExpect(status().isUnauthorized());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM registro_consulta_api WHERE fecha_hora>=? AND id_consumidor IS NULL AND codigo_respuesta=401", Integer.class, testStartedAt)).isEqualTo(2);
        when(consumers.autenticarYAutorizar(anyString(), anyString(), anyString())).thenReturn(
                new ConsumidorApiContexto(consumerId, "consumer", true, true, AutorizacionConsumidorApi.AUTENTICADO_AUTORIZADO));
        mvc.perform(get("/api/v1/consultas-academicas/calificaciones").header("Authorization", basic).param("periodo", periodCode))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/consultas-academicas/calificaciones").header("Authorization", basic).param("cedula", cedula))
                .andExpect(status().isBadRequest());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM registro_consulta_api WHERE fecha_hora>=? AND id_consumidor=? AND codigo_respuesta=400", Integer.class, testStartedAt, consumerId)).isEqualTo(2);
        when(consumers.autenticarYAutorizar(anyString(), anyString(), anyString())).thenReturn(
                new ConsumidorApiContexto(consumerId, "consumer", true, false, AutorizacionConsumidorApi.SIN_PERMISO));
        mvc.perform(get("/api/v1/consultas-academicas/calificaciones").header("Authorization", basic).param("cedula", cedula).param("periodo", periodCode))
                .andExpect(status().isForbidden());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM registro_consulta_api WHERE fecha_hora>=? AND codigo_respuesta=403", Integer.class, testStartedAt)).isEqualTo(1);

        reset(consumers, people, periods);
        when(consumers.autenticarYAutorizar(anyString(), anyString(), anyString())).thenReturn(
                new ConsumidorApiContexto(consumerId, "consumer", true, true, AutorizacionConsumidorApi.AUTENTICADO_AUTORIZADO));
        when(people.buscarEstudiantePorCedula(cedula)).thenReturn(Optional.empty());
        when(periods.buscarPeriodoPorCodigo(periodCode)).thenReturn(Optional.of(new PeriodoRef(periodId, periodCode,
                LocalDate.of(2020,1,1), LocalDate.of(2099,12,31), true)));
        mvc.perform(get("/api/v1/consultas-academicas/calificaciones").header("Authorization", basic).param("cedula", cedula).param("periodo", periodCode))
                .andExpect(status().isNotFound());

        when(people.buscarEstudiantePorCedula(cedula)).thenReturn(Optional.of(new EstudianteRef(studentId, cedula, "Estudiante", "Prueba")));
        when(periods.buscarPeriodoPorCodigo(periodCode)).thenReturn(Optional.empty());
        mvc.perform(get("/api/v1/consultas-academicas/calificaciones").header("Authorization", basic).param("cedula", cedula).param("periodo", periodCode))
                .andExpect(status().isNotFound());

        when(periods.buscarPeriodoPorCodigo(periodCode)).thenReturn(Optional.of(new PeriodoRef(periodId, periodCode,
                LocalDate.of(2020,1,1), LocalDate.of(2099,12,31), true)));
        mvc.perform(get("/api/v1/consultas-academicas/calificaciones").header("Authorization", basic).param("cedula", cedula).param("periodo", periodCode))
                .andExpect(status().isOk()).andExpect(jsonPath("$.asignaturas").isEmpty());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM registro_consulta_api WHERE fecha_hora>=? AND codigo_respuesta=404", Integer.class, testStartedAt)).isEqualTo(2);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM registro_consulta_api WHERE fecha_hora>=? AND codigo_respuesta=400", Integer.class, testStartedAt)).isEqualTo(2);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM registro_consulta_api WHERE fecha_hora>=? AND codigo_respuesta=200", Integer.class, testStartedAt)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM registro_consulta_api WHERE fecha_hora>=?", Integer.class, testStartedAt)).isEqualTo(8);
    }

    private int subject(int level, String code, String name) { return scalar("INSERT INTO asignatura(id_nivel,codigo,nombre,carga_horaria) VALUES (?,?,?,1) RETURNING id_asignatura", level, code, name); }
    private int group(int subject, String code) { return scalar("INSERT INTO grupo(id_asignatura,id_periodo,codigo,modalidad,cupo,cupos_disponibles) VALUES (?,?,?,'PRESENCIAL',10,10) RETURNING id_grupo", subject, periodId, code); }
    private int enrollment(int group, String number) {
        int enrollment = scalar("INSERT INTO matricula(numero,id_estudiante,id_periodo,id_usuario,fecha) VALUES (?,?,?,?,CURRENT_DATE) RETURNING id_matricula", number, studentId, periodId,
                jdbc.queryForObject("SELECT id_usuario FROM usuario ORDER BY id_usuario DESC LIMIT 1", Integer.class));
        return scalar("INSERT INTO detalle_matricula(id_matricula,id_estudiante,id_periodo,id_grupo) VALUES (?,?,?,?) RETURNING id_detalle", enrollment, studentId, periodId, group);
    }
    private int config(int group) { return scalar("INSERT INTO configuracion_evaluacion(id_grupo,version,escala_min,escala_max,id_usuario,activa) VALUES (?,1,0,10,(SELECT max(id_usuario) FROM usuario),true) RETURNING id_configuracion", group); }
    private int component(int config, int group, String name) { return scalar("INSERT INTO componente_evaluacion(id_configuracion,id_grupo,nombre,peso) VALUES (?,?,?,25) RETURNING id_componente", config, group, name); }
    private int scalar(String sql, Object... args) { return jdbc.queryForObject(sql, Integer.class, args); }

    @TestConfiguration
    static class AdaptadoresPrueba {
        @Bean ConsumidoresApiContract consumers() { return mock(ConsumidoresApiContract.class); }
        @Bean @Primary PersonasConsultaContract people() { return mock(PersonasConsultaContract.class); }
        @Bean @Primary PeriodosConsultaContract periods() { return mock(PeriodosConsultaContract.class); }
    }
}
