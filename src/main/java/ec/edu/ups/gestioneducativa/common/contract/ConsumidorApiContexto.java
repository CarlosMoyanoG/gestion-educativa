package ec.edu.ups.gestioneducativa.common.contract;

public record ConsumidorApiContexto(Integer idConsumidor, String identificador,
                                    boolean activo, boolean permiteConsultaAcademica,
                                    AutorizacionConsumidorApi resultado) {}
