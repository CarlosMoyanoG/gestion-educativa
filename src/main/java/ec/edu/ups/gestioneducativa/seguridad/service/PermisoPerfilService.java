package ec.edu.ups.gestioneducativa.seguridad.service;

import ec.edu.ups.gestioneducativa.common.contract.AuditoriaContract;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.seguridad.dto.ActualizarPermisoRequest;
import ec.edu.ups.gestioneducativa.seguridad.dto.PermisoPerfilResponse;
import ec.edu.ups.gestioneducativa.seguridad.model.PermisoPerfil;
import ec.edu.ups.gestioneducativa.seguridad.repository.PerfilRepository;
import ec.edu.ups.gestioneducativa.seguridad.repository.PermisoPerfilRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Comparator;
import java.util.List;

@Service
@Validated
public class PermisoPerfilService {

    private final PermisoPerfilRepository permisoRepository;
    private final PerfilRepository perfilRepository;
    private final AuditoriaContract auditoriaContract;

    public PermisoPerfilService(
            PermisoPerfilRepository permisoRepository,
            PerfilRepository perfilRepository,
            AuditoriaContract auditoriaContract) {

        this.permisoRepository = permisoRepository;
        this.perfilRepository = perfilRepository;
        this.auditoriaContract = auditoriaContract;
    }

    @Transactional(readOnly = true)
    public List<PermisoPerfilResponse> listar(
            @NotNull @Positive Integer idPerfil) {

        validarPerfil(idPerfil);

        return permisoRepository.findByIdPerfil(idPerfil)
                .stream()
                .sorted(Comparator.comparing(PermisoPerfil::getModulo))
                .map(this::convertir)
                .toList();
    }

    @Transactional
    public PermisoPerfilResponse actualizar(
            @NotNull @Positive Integer idPerfil,
            @NotNull
            @Pattern(regexp = "[a-z][a-z0-9_-]{0,49}")
            String modulo,
            @NotNull @Valid ActualizarPermisoRequest request) {

        validarPerfil(idPerfil);

        PermisoPerfil.Key clave =
                new PermisoPerfil.Key(idPerfil, modulo);

        PermisoPerfil permiso = permisoRepository
                .findById(clave)
                .orElseGet(() -> {

                    PermisoPerfil nuevo = new PermisoPerfil();

                    nuevo.setIdPerfil(idPerfil);
                    nuevo.setModulo(modulo);

                    return nuevo;
                });

        permiso.setLeer(request.leer());
        permiso.setCrear(request.crear());
        permiso.setEditar(request.editar());
        permiso.setAprobar(request.aprobar());

        permiso = permisoRepository.saveAndFlush(permiso);

        auditoriaContract.registrar(
                "CONFIGURAR",
                "permiso_perfil",
                idPerfil + ":" + modulo
        );

        return convertir(permiso);
    }

    private void validarPerfil(Integer idPerfil) {

        if (!perfilRepository.existsById(idPerfil)) {
            throw new ResourceNotFoundException(
                    "El perfil indicado no existe");
        }
    }

    private PermisoPerfilResponse convertir(PermisoPerfil permiso) {

        return new PermisoPerfilResponse(
                permiso.getIdPerfil(),
                permiso.getModulo(),
                permiso.getLeer(),
                permiso.getCrear(),
                permiso.getEditar(),
                permiso.getAprobar()
        );
    }
}