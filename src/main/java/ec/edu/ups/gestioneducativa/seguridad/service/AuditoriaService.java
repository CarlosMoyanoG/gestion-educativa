package ec.edu.ups.gestioneducativa.seguridad.service;

import ec.edu.ups.gestioneducativa.common.contract.AuditoriaContract;
import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.common.contract.UsuarioContexto;
import ec.edu.ups.gestioneducativa.seguridad.model.Auditoria;
import ec.edu.ups.gestioneducativa.seguridad.repository.AuditoriaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Service
public class AuditoriaService implements AuditoriaContract {

    private final AuditoriaRepository auditoriaRepository;
    private final SeguridadContract seguridadContract;

    public AuditoriaService(
            AuditoriaRepository auditoriaRepository,
            SeguridadContract seguridadContract) {

        this.auditoriaRepository = auditoriaRepository;
        this.seguridadContract = seguridadContract;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(
            String operacion,
            String entidad,
            String idRegistro) {

        Integer idUsuario = seguridadContract.usuarioActual()
                .map(UsuarioContexto::idUsuario)
                .orElseThrow(() -> new IllegalStateException("La auditoría requiere un usuario activo"));

        Auditoria auditoria = new Auditoria();

        auditoria.setIdUsuario(idUsuario);
        auditoria.setOperacion(operacion);
        auditoria.setEntidad(entidad);
        auditoria.setIdRegistro(idRegistro);
        auditoria.setFecha(OffsetDateTime.now(ZoneOffset.UTC));

        auditoriaRepository.save(auditoria);
    }
}