package ec.edu.ups.gestioneducativa.common.service;

import ec.edu.ups.gestioneducativa.common.dto.HealthResponse;
import ec.edu.ups.gestioneducativa.common.repository.DatabaseHealthRepository;
import ec.edu.ups.gestioneducativa.common.exception.DatabaseUnavailableException;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataAccessException;

@Service
public class HealthService {
    private final DatabaseHealthRepository repository;
    public HealthService(DatabaseHealthRepository repository) { this.repository = repository; }
    public HealthResponse check() {
        try {
            if (!repository.isDatabaseConnected()) throw new DatabaseUnavailableException();
        } catch (DataAccessException exception) {
            throw new DatabaseUnavailableException(exception);
        }
        return new HealthResponse("UP", "CONNECTED", "Gestion Educativa", "11");
    }
}

