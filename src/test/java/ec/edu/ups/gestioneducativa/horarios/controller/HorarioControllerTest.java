
package ec.edu.ups.gestioneducativa.horarios.controller;

import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.api.service.RegistroConsultaApiService;
import ec.edu.ups.gestioneducativa.horarios.dto.HorarioResponse;
import ec.edu.ups.gestioneducativa.horarios.service.HorarioService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HorarioController.class)
class HorarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HorarioService service;

    @MockitoBean
    private SeguridadContract seguridad;

    @MockitoBean
    private RegistroConsultaApiService registroConsultaApiService;

    @Test
    void consultarHorarioEstudiante_deberiaRetornar200CuandoEstaAutorizado()
            throws Exception {

        when(seguridad.autorizado("horarios", "leer"))
                .thenReturn(true);

        when(service.consultarHorarioEstudiante("EST01", 1))
                .thenReturn(crearRespuesta());

        mockMvc.perform(get(
                        "/api/v1/horarios/estudiantes/EST01/periodos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPeriodo").value(1))
                .andExpect(jsonPath("$.codigoPeriodo").value("2026-A"))
                .andExpect(jsonPath("$.sesiones").isArray());
    }

    @Test
    void consultarHorarioEstudiante_deberiaRetornar403CuandoNoEstaAutorizado()
            throws Exception {

        when(seguridad.autorizado("horarios", "leer"))
                .thenReturn(false);

        mockMvc.perform(get(
                        "/api/v1/horarios/estudiantes/EST01/periodos/1"))
                .andExpect(status().isForbidden());

        verify(service, never())
                .consultarHorarioEstudiante("EST01", 1);
    }

    @Test
    void consultarHorarioDocente_deberiaRetornar200CuandoEstaAutorizado()
            throws Exception {

        when(seguridad.autorizado("horarios", "leer"))
                .thenReturn(true);

        when(service.consultarHorarioDocente("DOC01", 1))
                .thenReturn(crearRespuesta());

        mockMvc.perform(get(
                        "/api/v1/horarios/docentes/DOC01/periodos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPeriodo").value(1))
                .andExpect(jsonPath("$.sesiones").isArray());
    }

    @Test
    void consultarHorarioDocente_deberiaRetornar403CuandoNoEstaAutorizado()
            throws Exception {

        when(seguridad.autorizado("horarios", "leer"))
                .thenReturn(false);

        mockMvc.perform(get(
                        "/api/v1/horarios/docentes/DOC01/periodos/1"))
                .andExpect(status().isForbidden());

        verify(service, never())
                .consultarHorarioDocente("DOC01", 1);
    }

    @Test
    void consultarHorarioGrupo_deberiaRetornar200CuandoEstaAutorizado()
            throws Exception {

        when(seguridad.autorizado("horarios", "leer"))
                .thenReturn(true);

        when(service.consultarHorarioGrupo(20, 1))
                .thenReturn(crearRespuesta());

        mockMvc.perform(get(
                        "/api/v1/horarios/grupos/20/periodos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPeriodo").value(1))
                .andExpect(jsonPath("$.sesiones").isArray());
    }

    @Test
    void consultarHorarioGrupo_deberiaRetornar403CuandoNoEstaAutorizado()
            throws Exception {

        when(seguridad.autorizado("horarios", "leer"))
                .thenReturn(false);

        mockMvc.perform(get(
                        "/api/v1/horarios/grupos/20/periodos/1"))
                .andExpect(status().isForbidden());

        verify(service, never())
                .consultarHorarioGrupo(20, 1);
    }

    private HorarioResponse crearRespuesta() {
        return new HorarioResponse(
                1,
                "2026-A",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                List.of()
        );
    }
}
