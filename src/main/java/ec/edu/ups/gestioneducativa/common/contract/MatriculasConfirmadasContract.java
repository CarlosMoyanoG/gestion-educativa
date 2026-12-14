package ec.edu.ups.gestioneducativa.common.contract;
import java.util.List;
/** Owner: Pedro. Consumers: Carlos API and Mateo reports. Read-only committed enrollments for RF-25..27,32. */
public interface MatriculasConfirmadasContract { List<GrupoRef> consultarGruposConfirmados(String idEstudiante, Integer idPeriodo); }
