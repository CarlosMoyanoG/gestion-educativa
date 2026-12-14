package ec.edu.ups.gestioneducativa.common.contract;
import java.util.List;
/** Owner: Carlos. Consumers: API and Mateo certification/reports. Returns only published records; never converts absence to zero. */
public interface NotasPublicadasContract { List<NotaPublicadaRef> consultarNotasPublicadas(String idEstudiante, Integer idPeriodo); }
