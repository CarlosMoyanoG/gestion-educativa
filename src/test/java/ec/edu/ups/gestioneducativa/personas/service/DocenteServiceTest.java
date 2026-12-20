
package ec.edu.ups.gestioneducativa.personas.service;

import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.personas.dto.CrearDocenteRequest;
import ec.edu.ups.gestioneducativa.personas.model.Docente;
import ec.edu.ups.gestioneducativa.personas.repository.DocenteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocenteServiceTest {

    @Mock
    private DocenteRepository repository;

    @InjectMocks
    private DocenteService service;

    private CrearDocenteRequest crearRequest() {
        return new CrearDocenteRequest(
                "DOC-001",
                "Carlos",
                "Moyano",
                "carlos@email.com",
                "ACTIVO",
                "Ingeniería",
                "0101234567"
        );
    }

    @Test
    void registraDocenteCorrectamente() {
        when(repository.existsById("DOC-001")).thenReturn(false);
        when(repository.existsByCedula("0101234567")).thenReturn(false);
        when(repository.save(any(Docente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Docente resultado = service.registrarDocente(crearRequest());

        assertThat(resultado.getIdDocente()).isEqualTo("DOC-001");
        assertThat(resultado.getNombres()).isEqualTo("Carlos");
        assertThat(resultado.getEstado()).isEqualTo("ACTIVO");

        verify(repository).save(any(Docente.class));
    }

    @Test
    void rechazaSolicitudNula() {
        assertThatThrownBy(() -> service.registrarDocente(null))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaIdentificadorVacio() {
        CrearDocenteRequest request = new CrearDocenteRequest(
                " ", "Carlos", "Moyano", "carlos@email.com",
                "ACTIVO", "Ingeniería", "0101234567"
        );

        assertThatThrownBy(() -> service.registrarDocente(request))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaCorreoVacio() {
        CrearDocenteRequest request = new CrearDocenteRequest(
                "DOC-001", "Carlos", "Moyano", " ",
                "ACTIVO", "Ingeniería", "0101234567"
        );

        assertThatThrownBy(() -> service.registrarDocente(request))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaEstadoNoPermitido() {
        CrearDocenteRequest request = new CrearDocenteRequest(
                "DOC-001", "Carlos", "Moyano", "carlos@email.com",
                "PENDIENTE", "Ingeniería", "0101234567"
        );

        assertThatThrownBy(() -> service.registrarDocente(request))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaAreaAcademicaVacia() {
        CrearDocenteRequest request = new CrearDocenteRequest(
                "DOC-001", "Carlos", "Moyano", "carlos@email.com",
                "ACTIVO", " ", "0101234567"
        );

        assertThatThrownBy(() -> service.registrarDocente(request))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void permiteRegistrarDocenteSinCedula() {
        CrearDocenteRequest request = new CrearDocenteRequest(
                "DOC-002", "Carlos", "Moyano", "carlos@email.com",
                "ACTIVO", "Ingeniería", null
        );

        when(repository.existsById("DOC-002")).thenReturn(false);
        when(repository.save(any(Docente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Docente resultado = service.registrarDocente(request);

        assertThat(resultado.getCedula()).isNull();
    }

    @Test
    void rechazaIdentificadorDuplicado() {
        when(repository.existsById("DOC-001")).thenReturn(true);

        assertThatThrownBy(() -> service.registrarDocente(crearRequest()))
                .isInstanceOf(ConflictException.class);

        verify(repository, never()).save(any(Docente.class));
    }

    @Test
    void rechazaCedulaDuplicada() {
        when(repository.existsById("DOC-001")).thenReturn(false);
        when(repository.existsByCedula("0101234567")).thenReturn(true);

        assertThatThrownBy(() -> service.registrarDocente(crearRequest()))
                .isInstanceOf(ConflictException.class);

        verify(repository, never()).save(any(Docente.class));
    }

    @Test
    void eliminaEspaciosExterioresAntesDeGuardarYComprobarDuplicados() {
        CrearDocenteRequest request = new CrearDocenteRequest(
                " DOC-003 ", " Carlos ", " Moyano ",
                " carlos@email.com ", "ACTIVO",
                " Ingeniería ", " 0101234568 "
        );

        when(repository.existsById("DOC-003")).thenReturn(false);
        when(repository.existsByCedula("0101234568")).thenReturn(false);
        when(repository.save(any(Docente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Docente resultado = service.registrarDocente(request);

        assertThat(resultado.getIdDocente()).isEqualTo("DOC-003");
        assertThat(resultado.getCedula()).isEqualTo("0101234568");
        assertThat(resultado.getNombres()).isEqualTo("Carlos");

        verify(repository).existsById("DOC-003");
        verify(repository).existsByCedula("0101234568");
    }
}
