package ec.edu.ups.gestioneducativa.common.service;

import ec.edu.ups.gestioneducativa.common.contract.AuditoriaContract;
import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.common.contract.UsuarioContexto;
import ec.edu.ups.gestioneducativa.common.exception.AuthenticationRequiredException;
import ec.edu.ups.gestioneducativa.common.exception.AuthorizationDeniedException;
import ec.edu.ups.gestioneducativa.common.exception.DependencyUnavailableException;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccesoModuloServiceTest {
    @Test void seguridadAusenteFallaCerrado() {
        var seguridad = mock(ObjectProvider.class); var auditoria = mock(ObjectProvider.class);
        when(seguridad.getIfAvailable()).thenReturn(null);
        var acceso = new AccesoModuloService(seguridad, auditoria);
        assertThatThrownBy(() -> acceso.exigir("calificaciones", "configurar"))
                .isInstanceOf(DependencyUnavailableException.class);
    }

    @Test void identidadAusenteProduceErrorDeAutenticacion() {
        SeguridadContract contrato = mock(SeguridadContract.class);
        when(contrato.usuarioActual()).thenReturn(Optional.empty());
        var acceso = acceso(contrato, mock(AuditoriaContract.class));
        assertThatThrownBy(() -> acceso.exigir("calificaciones", "configurar"))
                .isInstanceOf(AuthenticationRequiredException.class);
    }

    @Test void identidadSinUsuarioPersistibleProduceErrorDeAutenticacion() {
        SeguridadContract contrato = mock(SeguridadContract.class);
        when(contrato.usuarioActual()).thenReturn(Optional.of(new UsuarioContexto(null, "u", null, null, "DOCENTE", Set.of())));
        assertThatThrownBy(() -> acceso(contrato, mock(AuditoriaContract.class)).exigir("calificaciones", "configurar"))
                .isInstanceOf(AuthenticationRequiredException.class);
        verify(contrato, never()).autorizado(any(), any());
    }

    @Test void deniegaPermisoNoConcedido() {
        SeguridadContract contrato = mock(SeguridadContract.class);
        when(contrato.usuarioActual()).thenReturn(Optional.of(new UsuarioContexto(2, "u", null, null, "DOCENTE", Set.of())));
        when(contrato.autorizado("calificaciones", "configurar")).thenReturn(false);
        assertThatThrownBy(() -> acceso(contrato, mock(AuditoriaContract.class)).exigir("calificaciones", "configurar"))
                .isInstanceOf(AuthorizationDeniedException.class);
    }

    @Test void auditoriaAusenteFallaCerrado() {
        SeguridadContract seguridadContract = mock(SeguridadContract.class);
        var seguridad = mock(ObjectProvider.class); when(seguridad.getIfAvailable()).thenReturn(seguridadContract);
        var auditoria = mock(ObjectProvider.class); when(auditoria.getIfAvailable()).thenReturn(null);
        assertThatThrownBy(() -> new AccesoModuloService(seguridad, auditoria).auditar("CAMBIO", "entidad", "1"))
                .isInstanceOf(DependencyUnavailableException.class);
    }

    private AccesoModuloService acceso(SeguridadContract contrato, AuditoriaContract bitacora) {
        var seguridad = mock(ObjectProvider.class); when(seguridad.getIfAvailable()).thenReturn(contrato);
        var auditoria = mock(ObjectProvider.class); when(auditoria.getIfAvailable()).thenReturn(bitacora);
        return new AccesoModuloService(seguridad, auditoria);
    }
}
