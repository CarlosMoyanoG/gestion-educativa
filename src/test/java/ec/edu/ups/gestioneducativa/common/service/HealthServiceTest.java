package ec.edu.ups.gestioneducativa.common.service;

import ec.edu.ups.gestioneducativa.common.dto.HealthResponse;
import ec.edu.ups.gestioneducativa.common.exception.DatabaseUnavailableException;
import ec.edu.ups.gestioneducativa.common.repository.DatabaseHealthRepository;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HealthServiceTest {
    @Test void returnsConnectedWhenDatabaseResponds() {
        DatabaseHealthRepository repository=mock(DatabaseHealthRepository.class);
        when(repository.isDatabaseConnected()).thenReturn(true);
        HealthResponse result=new HealthService(repository).check();
        assertThat(result.status()).isEqualTo("UP");
        assertThat(result.database()).isEqualTo("CONNECTED");
        assertThat(result.group()).isEqualTo("11");
    }
    @Test void failsWhenDatabaseIsUnavailable() {
        DatabaseHealthRepository repository=mock(DatabaseHealthRepository.class);
        when(repository.isDatabaseConnected()).thenReturn(false);
        assertThatThrownBy(()->new HealthService(repository).check()).isInstanceOf(DatabaseUnavailableException.class);
    }
}
