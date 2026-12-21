package ec.edu.ups.gestioneducativa.common.service;

import ec.edu.ups.gestioneducativa.common.contract.AuditoriaContract;
import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.common.contract.UsuarioContexto;
import ec.edu.ups.gestioneducativa.common.exception.AuthenticationRequiredException;
import ec.edu.ups.gestioneducativa.common.exception.AuthorizationDeniedException;
import ec.edu.ups.gestioneducativa.common.exception.DependencyUnavailableException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class AccesoModuloService {
    private final ObjectProvider<SeguridadContract> seguridad;
    private final ObjectProvider<AuditoriaContract> auditoria;

    public AccesoModuloService(ObjectProvider<SeguridadContract> seguridad,
                               ObjectProvider<AuditoriaContract> auditoria) {
        this.seguridad = seguridad;
        this.auditoria = auditoria;
    }

    public UsuarioContexto exigir(String modulo, String permiso) {
        SeguridadContract contrato = seguridad.getIfAvailable();
        if (contrato == null) throw new DependencyUnavailableException("El servicio de seguridad no está integrado");
        UsuarioContexto usuario = contrato.usuarioActual()
                .orElseThrow(() -> new AuthenticationRequiredException("Se requiere una identidad autenticada"));
        if (usuario.idUsuario() == null) {
            throw new AuthenticationRequiredException("La identidad autenticada no está vinculada a un usuario del sistema");
        }
        if (!contrato.autorizado(modulo, permiso)) {
            throw new AuthorizationDeniedException("La identidad no tiene permiso para esta operación");
        }
        return usuario;
    }

    public void auditar(String operacion, String entidad, String idRegistro) {
        AuditoriaContract contrato = auditoria.getIfAvailable();
        if (contrato == null) throw new DependencyUnavailableException("El servicio de auditoría no está integrado");
        contrato.registrar(operacion, entidad, idRegistro);
    }
}
