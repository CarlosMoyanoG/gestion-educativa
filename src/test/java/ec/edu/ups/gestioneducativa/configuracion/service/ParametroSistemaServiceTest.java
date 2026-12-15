package ec.edu.ups.gestioneducativa.configuracion.service;

import ec.edu.ups.gestioneducativa.common.contract.UsuarioContexto;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.common.service.AccesoModuloService;
import ec.edu.ups.gestioneducativa.configuracion.dto.ParametroSistemaSolicitud;
import ec.edu.ups.gestioneducativa.configuracion.model.ParametroSistema;
import ec.edu.ups.gestioneducativa.configuracion.repository.ParametroSistemaRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ParametroSistemaServiceTest {
    private ParametroSistemaRepository repository;
    private AccesoModuloService acceso;
    private ParametroSistemaService service;

    @BeforeEach void setUp() {
        repository = mock(ParametroSistemaRepository.class); acceso = mock(AccesoModuloService.class);
        when(acceso.exigir("configuracion", "configurar")).thenReturn(new UsuarioContexto(9, "actor", null, null, "ADMIN", Set.of()));
        when(repository.findTopByAmbitoAndClaveOrderByVersionDesc("academico", "periodo")).thenReturn(Optional.empty());
        when(repository.saveAndFlush(any())).thenAnswer(inv -> {
            ParametroSistema p = inv.getArgument(0); p.setIdParametro(33); return p;
        });
        service = new ParametroSistemaService(repository, acceso);
    }

    @Test void creaPrimeraVersionConActorYAuditoria() {
        var result = service.registrar(new ParametroSistemaSolicitud(" academico ", " periodo ", "valor"));
        assertThat(result.version()).isEqualTo(1);
        assertThat(result.idUsuario()).isEqualTo(9);
        assertThat(result.valor()).isEqualTo("valor");
        verify(acceso).auditar("CREAR_VERSION", "parametro_sistema", "33");
    }

    @Test void incrementaVersionExistente() {
        ParametroSistema anterior = new ParametroSistema(); anterior.setVersion(4);
        when(repository.findTopByAmbitoAndClaveOrderByVersionDesc("academico", "periodo")).thenReturn(Optional.of(anterior));
        assertThat(service.registrar(new ParametroSistemaSolicitud("academico", "periodo", "nuevo")).version()).isEqualTo(5);
    }

    @Test void devuelveLaVersionVigente() {
        ParametroSistema vigente = new ParametroSistema(); vigente.setAmbito("academico"); vigente.setClave("periodo"); vigente.setValor("2026"); vigente.setVersion(2);
        when(repository.findTopByAmbitoAndClaveOrderByVersionDesc("academico", "periodo")).thenReturn(Optional.of(vigente));
        assertThat(service.vigente("academico", "periodo").valor()).isEqualTo("2026");
    }

    @Test void historialFaltanteRespondeNotFound() {
        when(repository.findByAmbitoAndClaveOrderByVersionDesc("academico", "periodo")).thenReturn(List.of());
        assertThatThrownBy(() -> service.historial("academico", "periodo")).isInstanceOf(ResourceNotFoundException.class);
    }
}
