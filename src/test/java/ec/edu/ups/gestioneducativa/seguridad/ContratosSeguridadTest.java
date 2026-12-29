package ec.edu.ups.gestioneducativa.seguridad;

import ec.edu.ups.gestioneducativa.common.contract.AuditoriaContract;
import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.seguridad.controller.AutenticacionController;
import ec.edu.ups.gestioneducativa.seguridad.controller.UsuarioController;
import ec.edu.ups.gestioneducativa.seguridad.dto.CrearUsuarioRequest;
import ec.edu.ups.gestioneducativa.seguridad.model.PermisoPerfil;
import ec.edu.ups.gestioneducativa.seguridad.repository.PerfilRepository;
import ec.edu.ups.gestioneducativa.seguridad.repository.UsuarioRepository;
import ec.edu.ups.gestioneducativa.seguridad.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ContratosSeguridadTest {
    @Test
    void solicitudNoExponeDatosPersonalesNiClaveEnLogs() {
        var alta = new CrearUsuarioRequest("ana01", "Ana", "ana@example.org", 1,
                "clave-privada", "E100", null);
        assertThat(alta.toString()).contains("PROTEGIDA")
                .doesNotContain(alta.contrasena(), alta.correo(), alta.identificador(), alta.idEstudiante());
    }

    @Test
    void sinUsuarioActualNoDevuelveDatosDeSesion() {
        var seguridad = mock(SeguridadContract.class);
        when(seguridad.usuarioActual()).thenReturn(Optional.empty());
        var respuesta = new AutenticacionController(seguridad).usuarioActual();
        assertThat(respuesta.getStatusCode().value()).isEqualTo(401);
        assertThat(respuesta.getBody()).isNull();
    }

    @Test
    void sinCatalogoNoCreaUsuarioVinculadoNiAuditaExito() throws Exception {
        var perfiles = mock(PerfilRepository.class);
        var usuarios = mock(UsuarioRepository.class);
        var encoder = mock(PasswordEncoder.class);
        var auditoria = mock(AuditoriaContract.class);
        when(perfiles.existsById(1)).thenReturn(true);
        var servicio = new UsuarioService(Optional.empty(), mock(SessionRegistry.class),
                usuarios, perfiles, encoder, auditoria);
        var mvc = MockMvcBuilders.standaloneSetup(new UsuarioController(servicio)).build();
        mvc.perform(post("/api/v1/usuarios").contentType("application/json").content("""
                {"identificador":"ana01","nombre":"Ana","correo":"ana@example.org",
                 "idPerfil":1,"contrasena":"clave-privada","idEstudiante":"E100"}
                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.path").value("/api/v1/usuarios"))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("personas")));
        verify(usuarios, never()).save(any());
        verifyNoInteractions(encoder, auditoria);
    }

    @Test
    void clavesDePermisosAislanPerfilesYModulos() {
        var permisos = Map.of(new PermisoPerfil.Key(500, "seguridad"), true,
                new PermisoPerfil.Key(501, "seguridad"), false);
        assertThat(permisos.get(new PermisoPerfil.Key(500, "seguridad"))).isTrue();
        assertThat(permisos.get(new PermisoPerfil.Key(501, "seguridad"))).isFalse();
        assertThat(permisos).doesNotContainKey(new PermisoPerfil.Key(500, "matricula"));
        assertThat(new PermisoPerfil.Key(500, "seguridad")).isNotEqualTo(new PermisoPerfil.Key(500, "matricula"));
    }
}
