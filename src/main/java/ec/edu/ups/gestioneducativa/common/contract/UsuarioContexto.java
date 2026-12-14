package ec.edu.ups.gestioneducativa.common.contract;
import java.util.Set;
/** Contexto autenticado; identidades académicas explícitas y permisos ya resueltos. */
public record UsuarioContexto(Integer idUsuario, String identificador, String idEstudiante,
                              String idDocente, String perfil, Set<String> permisos) {
    public UsuarioContexto { permisos = Set.copyOf(permisos); }
    public boolean permite(String modulo, String accion) { return permisos.contains(modulo + ":" + accion); }
}
