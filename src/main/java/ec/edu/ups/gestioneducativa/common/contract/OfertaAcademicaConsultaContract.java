package ec.edu.ups.gestioneducativa.common.contract;
import java.util.List;
import java.util.Optional;
/** Owner: Juan. Consumers: Pedro, Carlos, Mateo. Read-only groups and dated sessions for RF-12..16, 18, 33. */
public interface OfertaAcademicaConsultaContract { Optional<GrupoRef> buscarGrupo(Integer idGrupo); List<GrupoRef> buscarGrupos(Integer idPeriodo); }
