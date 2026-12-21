package ec.edu.ups.gestioneducativa.seguridad.repository;

import ec.edu.ups.gestioneducativa.api.model.ConsumidorApi;
import org.springframework.data.repository.Repository;
import java.util.Optional;

public interface ConsumidorRepository extends Repository<ConsumidorApi, Integer> {
    interface Credenciales {
        Integer getIdConsumidor();
        Boolean getActivo();
        Boolean getPermiteConsultaAcademica();
        String getHashCredencial();
    }

    Optional<Credenciales> findByIdentificador(String identificador);
}
