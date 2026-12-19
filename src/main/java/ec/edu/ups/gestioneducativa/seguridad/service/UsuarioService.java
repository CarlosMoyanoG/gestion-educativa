package ec.edu.ups.gestioneducativa.seguridad.service;

import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.common.contract.AuditoriaContract;
import ec.edu.ups.gestioneducativa.seguridad.dto.CrearUsuarioRequest;
import ec.edu.ups.gestioneducativa.seguridad.dto.UsuarioResponse;
import ec.edu.ups.gestioneducativa.seguridad.model.Usuario;
import ec.edu.ups.gestioneducativa.seguridad.repository.PerfilRepository;
import ec.edu.ups.gestioneducativa.seguridad.repository.UsuarioRepository;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import ec.edu.ups.gestioneducativa.common.contract.PersonasConsultaContract;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.util.Optional;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Service
@Validated
public class UsuarioService {

    private final Optional<PersonasConsultaContract> personas;
    private final SessionRegistry sesiones;
    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaContract auditoriaContract;

    public UsuarioService(
        Optional<PersonasConsultaContract> personas,
        SessionRegistry sesiones,
        UsuarioRepository usuarioRepository,
        PerfilRepository perfilRepository,
        PasswordEncoder passwordEncoder,
        AuditoriaContract auditoriaContract) {

        this.personas = personas;
        this.sesiones = sesiones;
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditoriaContract = auditoriaContract;
    }

    @Transactional
    public UsuarioResponse crear(@Valid @NotNull CrearUsuarioRequest request) {

        String identificador = request.identificador().strip();
        String correo = request.correo().strip()
                .toLowerCase(Locale.ROOT);

        if (!perfilRepository.existsById(request.idPerfil())) {
            throw new ResourceNotFoundException(
                    "El perfil indicado no existe");
        }

        if (usuarioRepository.existsByIdentificador(identificador)) {
            throw new ConflictException(
                    "El identificador ya está registrado");
        }

        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictException(
                    "El correo ya está registrado");
        }

        if (request.contrasena().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessRuleException(
                    "La contraseña supera la longitud admitida");
        }

        Usuario usuario = new Usuario();

        if (request.idEstudiante() != null || request.idDocente() != null) {
            var catalogo = personas.orElseThrow(CatalogoNoDisponible::new);
            if (request.idEstudiante() != null && catalogo.buscarEstudiante(request.idEstudiante()).isEmpty()) {
                throw new ResourceNotFoundException("Estudiante inexistente");
            }
            if (request.idDocente() != null && catalogo.buscarDocente(request.idDocente()).isEmpty()) {
                throw new ResourceNotFoundException("Docente inexistente");
            }
            usuario.setIdEstudiante(request.idEstudiante());
            usuario.setIdDocente(request.idDocente());
        }
        usuario.setIdentificador(identificador);
        usuario.setNombre(request.nombre().strip());
        usuario.setCorreo(correo);
        usuario.setIdPerfil(request.idPerfil());
        usuario.setActivo(true);
        usuario.setHashContrasena(
                passwordEncoder.encode(request.contrasena()));

        usuario = usuarioRepository.saveAndFlush(usuario);

        auditoriaContract.registrar(
                "CREAR",
                "usuario",
                usuario.getIdUsuario().toString()
        );

        return convertir(usuario);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {

        return usuarioRepository
                .findAll(Sort.by("idUsuario"))
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorId(@NotNull @Positive Integer id) {

        return convertir(buscarUsuario(id));
    }

    @Transactional
    public UsuarioResponse cambiarEstado(
            @NotNull @Positive Integer id,
            @NotNull Boolean activo) {

        Usuario usuario = buscarUsuario(id);

        if (!activo.equals(usuario.getActivo())) {

            auditoriaContract.registrar(
                    activo ? "ACTIVAR" : "DESACTIVAR",
                    "usuario",
                    id.toString()
            );

            usuario.setActivo(activo);
            if (!activo) {
                String nombre = usuario.getIdentificador();
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        sesiones.getAllPrincipals().stream()
                                .filter(p -> p instanceof UserDetails u && nombre.equals(u.getUsername()))
                                .flatMap(p -> sesiones.getAllSessions(p, false).stream())
                                .forEach(s -> s.expireNow());
                    }
                });
            }
        }

        return convertir(usuarioRepository.save(usuario));
    }

    public static class CatalogoNoDisponible extends RuntimeException {}

    private Usuario buscarUsuario(Integer id) {

        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El usuario indicado no existe"));
    }

    private UsuarioResponse convertir(Usuario usuario) {

        return new UsuarioResponse(
                usuario.getIdUsuario(),
                usuario.getIdPerfil(),
                usuario.getIdentificador(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getActivo()
        );
    }
}