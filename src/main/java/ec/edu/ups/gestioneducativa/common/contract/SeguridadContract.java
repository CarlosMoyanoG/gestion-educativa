package ec.edu.ups.gestioneducativa.common.contract;
import java.util.Optional;
/** Owner: Pedro. Consumers: all modules and Carlos API. Central identity/authorization contract; never infer academic identity from email. RF-01,02 and RNF-01,06. */
public interface SeguridadContract { Optional<UsuarioContexto> usuarioActual(); boolean autorizado(String modulo, String permiso); }
