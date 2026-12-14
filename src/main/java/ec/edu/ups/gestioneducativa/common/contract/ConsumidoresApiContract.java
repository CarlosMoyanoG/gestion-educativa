package ec.edu.ups.gestioneducativa.common.contract;

/** Owner: Pedro; integration: Carlos. No credential material is returned by this contract. */
public interface ConsumidoresApiContract {
    ConsumidorApiContexto autenticarYAutorizar(String identificador, String credencialPresentada,
                                               String permisoRequerido);
}
