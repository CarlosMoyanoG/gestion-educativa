package ec.edu.ups.gestioneducativa.common.contract;
/** Owner: Pedro. Consumers: all state-changing modules. Implementation must participate in caller transaction and store actor, operation, entity and record id (RNF-02, DA-07). */
public interface AuditoriaContract { void registrar(String operacion, String entidad, String idRegistro); }
