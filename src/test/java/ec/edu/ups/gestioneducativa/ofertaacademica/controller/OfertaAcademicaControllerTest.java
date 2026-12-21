package ec.edu.ups.gestioneducativa.ofertaacademica.controller;

import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.api.service.RegistroConsultaApiService;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearAsignaturaRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearNivelRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearPlanEstudioRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Asignatura;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Nivel;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.PlanEstudio;
import ec.edu.ups.gestioneducativa.ofertaacademica.service.OfertaAcademicaService;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearGrupoRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearAsignacionDocenteRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.AsignacionDocente;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearSesionRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Sesion;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.OfertaPeriodoResponse;

import java.time.LocalDate;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.AsignaturaConsultaResponse;
import java.util.List;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OfertaAcademicaController.class)
class OfertaAcademicaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OfertaAcademicaService service;

    @MockitoBean
    private SeguridadContract seguridad;

    @MockitoBean
    private RegistroConsultaApiService registroConsultaApiService;

    @Test
    void registrarPlan_deberiaRetornar201CuandoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "crear")).thenReturn(true);

        PlanEstudio plan = new PlanEstudio();
        plan.setCodigo("PLAN-2026");
        plan.setVigenciaInicio(LocalDate.of(2026, 1, 1));
        plan.setVigenciaFin(LocalDate.of(2030, 12, 31));

        when(service.registrarPlan(any(CrearPlanEstudioRequest.class))).thenReturn(plan);

        mockMvc.perform(post("/api/v1/oferta-academica/planes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigo": "PLAN-2026",
                                  "vigenciaInicio": "2026-01-01",
                                  "vigenciaFin": "2030-12-31"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("PLAN-2026"));
    }

    @Test
    void registrarPlan_deberiaRetornar403CuandoNoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "crear")).thenReturn(false);

        mockMvc.perform(post("/api/v1/oferta-academica/planes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigo": "PLAN-2026",
                                  "vigenciaInicio": "2026-01-01",
                                  "vigenciaFin": "2030-12-31"
                                }
                                """))
                .andExpect(status().isForbidden());

        verify(service, never()).registrarPlan(any(CrearPlanEstudioRequest.class));
    }

    @Test
    void registrarNivel_deberiaRetornar201CuandoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "crear")).thenReturn(true);

        Nivel nivel = new Nivel();
        nivel.setIdPlan(1);
        nivel.setNumero((short) 1);
        nivel.setNombre("Primero");

        when(service.registrarNivel(any(CrearNivelRequest.class))).thenReturn(nivel);

        mockMvc.perform(post("/api/v1/oferta-academica/niveles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idPlan": 1,
                                  "numero": 1,
                                  "nombre": "Primero"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Primero"));
    }

    @Test
    void registrarNivel_deberiaRetornar403CuandoNoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "crear")).thenReturn(false);

        mockMvc.perform(post("/api/v1/oferta-academica/niveles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idPlan": 1,
                                  "numero": 1,
                                  "nombre": "Primero"
                                }
                                """))
                .andExpect(status().isForbidden());

        verify(service, never()).registrarNivel(any(CrearNivelRequest.class));
    }

    @Test
    void registrarAsignatura_deberiaRetornar201CuandoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "crear")).thenReturn(true);

        Asignatura asignatura = new Asignatura();
        asignatura.setIdNivel(1);
        asignatura.setCodigo("MAT-101");
        asignatura.setNombre("MatemÃ¡ticas");
        asignatura.setCargaHoraria(120);

        when(service.registrarAsignatura(any(CrearAsignaturaRequest.class)))
                .thenReturn(asignatura);

        mockMvc.perform(post("/api/v1/oferta-academica/asignaturas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idNivel": 1,
                                  "codigo": "MAT-101",
                                  "nombre": "MatemÃ¡ticas",
                                  "cargaHoraria": 120
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("MAT-101"))
                .andExpect(jsonPath("$.cargaHoraria").value(120));
    }

    @Test
    void registrarAsignatura_deberiaRetornar403CuandoNoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "crear")).thenReturn(false);

        mockMvc.perform(post("/api/v1/oferta-academica/asignaturas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idNivel": 1,
                                  "codigo": "MAT-101",
                                  "nombre": "MatemÃ¡ticas",
                                  "cargaHoraria": 120
                                }
                                """))
                .andExpect(status().isForbidden());

        verify(service, never()).registrarAsignatura(any(CrearAsignaturaRequest.class));
    }


    @Test
    void consultarAsignaturas_deberiaRetornar200CuandoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "leer")).thenReturn(true);

        AsignaturaConsultaResponse asignatura = new AsignaturaConsultaResponse(
                "MAT-101",
                "MatemÃ¡ticas",
                120,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2030, 12, 31)
        );

        when(service.consultarAsignaturas(1, 2))
                .thenReturn(List.of(asignatura));

        mockMvc.perform(get(
                        "/api/v1/oferta-academica/planes/1/niveles/2/asignaturas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("MAT-101"))
                .andExpect(jsonPath("$[0].nombre").value("MatemÃ¡ticas"))
                .andExpect(jsonPath("$[0].cargaHoraria").value(120))
                .andExpect(jsonPath("$[0].vigenciaInicio").value("2026-01-01"))
                .andExpect(jsonPath("$[0].vigenciaFin").value("2030-12-31"));
    }

    @Test
    void consultarAsignaturas_deberiaRetornar403CuandoNoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "leer")).thenReturn(false);

        mockMvc.perform(get(
                        "/api/v1/oferta-academica/planes/1/niveles/2/asignaturas"))
                .andExpect(status().isForbidden());

        verify(service, never()).consultarAsignaturas(1, 2);
    }


    @Test
    void registrarGrupo_deberiaRetornar201CuandoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "crear")).thenReturn(true);

        Grupo grupo = new Grupo();
        grupo.setIdGrupo(1);
        grupo.setIdAsignatura(2);
        grupo.setIdPeriodo(3);
        grupo.setCodigo("A");
        grupo.setModalidad("PRESENCIAL");
        grupo.setCupo(30);
        grupo.setCuposDisponibles(30);

        when(service.registrarGrupo(any(CrearGrupoRequest.class))).thenReturn(grupo);

        mockMvc.perform(post("/api/v1/oferta-academica/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idAsignatura": 2,
                                  "idPeriodo": 3,
                                  "codigo": "A",
                                  "modalidad": "PRESENCIAL",
                                  "cupo": 30
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idGrupo").value(1))
                .andExpect(jsonPath("$.idAsignatura").value(2))
                .andExpect(jsonPath("$.idPeriodo").value(3))
                .andExpect(jsonPath("$.codigo").value("A"))
                .andExpect(jsonPath("$.modalidad").value("PRESENCIAL"))
                .andExpect(jsonPath("$.cupo").value(30))
                .andExpect(jsonPath("$.cuposDisponibles").value(30));
    }

    @Test
    void registrarGrupo_deberiaRetornar403CuandoNoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "crear")).thenReturn(false);

        mockMvc.perform(post("/api/v1/oferta-academica/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idAsignatura": 2,
                                  "idPeriodo": 3,
                                  "codigo": "A",
                                  "modalidad": "PRESENCIAL",
                                  "cupo": 30
                                }
                                """))
                .andExpect(status().isForbidden());

        verify(service, never()).registrarGrupo(any(CrearGrupoRequest.class));
    }

    @Test
    void registrarAsignacionDocente_deberiaRetornar201CuandoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "crear")).thenReturn(true);

        AsignacionDocente asignacion = new AsignacionDocente();
        asignacion.setIdAsignacion(1);
        asignacion.setIdGrupo(2);
        asignacion.setIdDocente("DOC-1");
        asignacion.setRol("TITULAR");
        asignacion.setVigenciaInicio(LocalDate.of(2026, 3, 1));
        asignacion.setVigenciaFin(LocalDate.of(2026, 7, 31));

        when(service.registrarAsignacionDocente(
                any(CrearAsignacionDocenteRequest.class)))
                .thenReturn(asignacion);

        mockMvc.perform(post("/api/v1/oferta-academica/asignaciones-docentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idGrupo": 2,
                                  "idDocente": "DOC-1",
                                  "rol": "TITULAR",
                                  "vigenciaInicio": "2026-03-01",
                                  "vigenciaFin": "2026-07-31"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idAsignacion").value(1))
                .andExpect(jsonPath("$.idGrupo").value(2))
                .andExpect(jsonPath("$.idDocente").value("DOC-1"))
                .andExpect(jsonPath("$.rol").value("TITULAR"))
                .andExpect(jsonPath("$.vigenciaInicio").value("2026-03-01"))
                .andExpect(jsonPath("$.vigenciaFin").value("2026-07-31"));
    }

    @Test
    void registrarAsignacionDocente_deberiaRetornar403CuandoNoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "crear")).thenReturn(false);

        mockMvc.perform(post("/api/v1/oferta-academica/asignaciones-docentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idGrupo": 2,
                                  "idDocente": "DOC-1",
                                  "rol": "TITULAR",
                                  "vigenciaInicio": "2026-03-01",
                                  "vigenciaFin": "2026-07-31"
                                }
                                """))
                .andExpect(status().isForbidden());

        verify(service, never()).registrarAsignacionDocente(
                any(CrearAsignacionDocenteRequest.class));
    }

    @Test
    void registrarAsignacionDocente_deberiaRetornar400CuandoFaltanDatosObligatorios() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "crear")).thenReturn(true);

        mockMvc.perform(post("/api/v1/oferta-academica/asignaciones-docentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idGrupo": null,
                                  "idDocente": "",
                                  "rol": "",
                                  "vigenciaInicio": null,
                                  "vigenciaFin": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(service, never()).registrarAsignacionDocente(
                any(CrearAsignacionDocenteRequest.class));
    }

        @Test
    void registrarSesion_deberiaRetornar201CuandoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "crear")).thenReturn(true);

        Sesion sesion = new Sesion();
        sesion.setIdSesion(1);
        sesion.setIdGrupo(2);
        sesion.setIdEspacio(10);
        sesion.setDiaSemana((short) 1);
        sesion.setFechaInicio(LocalDate.of(2026, 3, 1));
        sesion.setFechaFin(LocalDate.of(2026, 7, 31));
        sesion.setHoraInicio(java.time.LocalTime.of(8, 0));
        sesion.setHoraFin(java.time.LocalTime.of(10, 0));
        sesion.setPresencial(true);

        when(service.registrarSesion(any(CrearSesionRequest.class)))
                .thenReturn(sesion);

        mockMvc.perform(post("/api/v1/oferta-academica/sesiones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idGrupo": 2,
                                  "idEspacio": 10,
                                  "diaSemana": 1,
                                  "fechaInicio": "2026-03-01",
                                  "fechaFin": "2026-07-31",
                                  "horaInicio": "08:00:00",
                                  "horaFin": "10:00:00",
                                  "presencial": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idSesion").value(1))
                .andExpect(jsonPath("$.idGrupo").value(2))
                .andExpect(jsonPath("$.idEspacio").value(10))
                .andExpect(jsonPath("$.diaSemana").value(1))
                .andExpect(jsonPath("$.presencial").value(true));
    }

    @Test
    void registrarSesion_deberiaRetornar403CuandoNoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "crear")).thenReturn(false);

        mockMvc.perform(post("/api/v1/oferta-academica/sesiones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idGrupo": 2,
                                  "idEspacio": 10,
                                  "diaSemana": 1,
                                  "fechaInicio": "2026-03-01",
                                  "fechaFin": "2026-07-31",
                                  "horaInicio": "08:00:00",
                                  "horaFin": "10:00:00",
                                  "presencial": true
                                }
                                """))
                .andExpect(status().isForbidden());

        verify(service, never()).registrarSesion(
                any(CrearSesionRequest.class));
    }

    @Test
    void registrarSesion_deberiaRetornar400CuandoFaltanDatosObligatorios() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "crear")).thenReturn(true);

        mockMvc.perform(post("/api/v1/oferta-academica/sesiones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idGrupo": null,
                                  "diaSemana": null,
                                  "fechaInicio": null,
                                  "fechaFin": null,
                                  "horaInicio": null,
                                  "horaFin": null,
                                  "presencial": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(service, never()).registrarSesion(
                any(CrearSesionRequest.class));
    }

    @Test
    void consultarOfertaPeriodo_deberiaRetornar200CuandoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "leer")).thenReturn(true);

        OfertaPeriodoResponse oferta = new OfertaPeriodoResponse(
                3,
                "2026-A",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 7, 31),
                List.of()
        );

        when(service.consultarOfertaPeriodo(3)).thenReturn(oferta);

        mockMvc.perform(get("/api/v1/oferta-academica/periodos/3/oferta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPeriodo").value(3))
                .andExpect(jsonPath("$.codigoPeriodo").value("2026-A"))
                .andExpect(jsonPath("$.grupos").isArray());
    }

    @Test
    void consultarOfertaPeriodo_deberiaRetornar403CuandoNoEstaAutorizado() throws Exception {
        when(seguridad.autorizado("ofertaacademica", "leer")).thenReturn(false);

        mockMvc.perform(get("/api/v1/oferta-academica/periodos/3/oferta"))
                .andExpect(status().isForbidden());

        verify(service, never()).consultarOfertaPeriodo(3);
    }
}

