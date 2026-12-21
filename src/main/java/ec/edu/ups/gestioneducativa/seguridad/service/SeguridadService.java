package ec.edu.ups.gestioneducativa.seguridad.service;

import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.common.contract.UsuarioContexto;
import ec.edu.ups.gestioneducativa.seguridad.model.Usuario;
import ec.edu.ups.gestioneducativa.seguridad.repository.PerfilRepository;
import ec.edu.ups.gestioneducativa.seguridad.repository.PermisoPerfilRepository;
import ec.edu.ups.gestioneducativa.seguridad.repository.UsuarioRepository;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class SeguridadService
        implements SeguridadContract, UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PermisoPerfilRepository permisoRepository;

    public SeguridadService(
            UsuarioRepository usuarioRepository,
            PerfilRepository perfilRepository,
            PermisoPerfilRepository permisoRepository) {

        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.permisoRepository = permisoRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String identificador) {

        Usuario usuario = usuarioRepository
                .findByIdentificador(identificador)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Credenciales inválidas"));

        return User.withUsername(usuario.getIdentificador())
                .password(usuario.getHashContrasena())
                .disabled(!Boolean.TRUE.equals(usuario.getActivo()))
                .authorities(
                        obtenerPermisos(usuario)
                                .toArray(String[]::new)
                )
                .build();
    }

    @Override
    public Optional<UsuarioContexto> usuarioActual() {

        Authentication autenticacion = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (autenticacion == null
                || !autenticacion.isAuthenticated()
                || autenticacion instanceof AnonymousAuthenticationToken) {

            return Optional.empty();
        }

        return usuarioRepository
                .findByIdentificador(autenticacion.getName())
                .filter(usuario ->
                        Boolean.TRUE.equals(usuario.getActivo()))
                .flatMap(usuario -> perfilRepository
                        .findById(usuario.getIdPerfil())
                        .map(perfil -> new UsuarioContexto(
                                usuario.getIdUsuario(),
                                usuario.getIdentificador(),
                                usuario.getIdEstudiante(),
                                usuario.getIdDocente(),
                                perfil.getNombre(),
                                obtenerPermisos(usuario)
                        )));
    }

    @Override
    public boolean autorizado(String modulo, String permiso) {

        return usuarioActual()
                .map(usuario -> usuario.permite(modulo, permiso))
                .orElse(false);
    }

    private Set<String> obtenerPermisos(Usuario usuario) {

        Set<String> permisos = new HashSet<>();

        permisoRepository.findByIdPerfil(usuario.getIdPerfil())
                .stream()
                .filter(p -> usuario.getIdEstudiante() == null || !"seguridad".equals(p.getModulo()))
                .forEach(permiso -> {

                    String modulo = permiso.getModulo();

                    if (Boolean.TRUE.equals(permiso.getLeer())) {
                        permisos.add(modulo + ":leer");
                    }

                    if (Boolean.TRUE.equals(permiso.getCrear())) {
                        permisos.add(modulo + ":crear");
                    }

                    if (Boolean.TRUE.equals(permiso.getEditar())) {
                        permisos.add(modulo + ":editar");
                    }

                    if (Boolean.TRUE.equals(permiso.getAprobar())) {
                        permisos.add(modulo + ":aprobar");
                    }
                });

        return permisos;
    }
}