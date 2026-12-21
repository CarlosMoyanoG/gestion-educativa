package ec.edu.ups.gestioneducativa.api.controller;

import ec.edu.ups.gestioneducativa.api.dto.*;
import ec.edu.ups.gestioneducativa.api.web.RegistroConsultaApiFilter;
import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.common.exception.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@RestController
@RequestMapping("/api/v1/consultas-academicas")
@Tag(name = "Consulta académica", description = "Consulta externa de solo lectura")
public class ConsultaAcademicaController {
    private static final String PERMISSION = "permite_consulta_academica";
    private final ObjectProvider<ConsumidoresApiContract> consumers;
    private final ObjectProvider<PersonasConsultaContract> people;
    private final ObjectProvider<PeriodosConsultaContract> periods;
    private final ObjectProvider<ConsultaAcademicaCompletaContract> academic;

    public ConsultaAcademicaController(ObjectProvider<ConsumidoresApiContract> consumers,
            ObjectProvider<PersonasConsultaContract> people,
            ObjectProvider<PeriodosConsultaContract> periods,
            ObjectProvider<ConsultaAcademicaCompletaContract> academic) {
        this.consumers = consumers;
        this.people = people;
        this.periods = periods;
        this.academic = academic;
    }

    @Operation(summary = "Consultar calificaciones por cédula y período",
            description = "Requiere credencial del consumidor administrada por el contrato de seguridad. No devuelve valores no publicados.",
            security = @SecurityRequirement(name = "consumerBasicAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta completa; la lista de asignaturas puede estar vacía"),
            @ApiResponse(responseCode = "400", description = "Falta cédula o código del período"),
            @ApiResponse(responseCode = "401", description = "Credencial ausente, inválida o consumidor inactivo"),
            @ApiResponse(responseCode = "403", description = "Consumidor sin permiso académico"),
            @ApiResponse(responseCode = "404", description = "Estudiante o período inexistente"),
            @ApiResponse(responseCode = "503", description = "Adaptador requerido no disponible")
    })
    @GetMapping(value = "/calificaciones", produces = MediaType.APPLICATION_JSON_VALUE)
    public ConsultaAcademicaRespuesta consultar(
            @Parameter(hidden = true) @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestParam(value = "cedula", required = false) String cedula,
            @RequestParam(value = "periodo", required = false) String codigoPeriodo,
            HttpServletRequest request) throws MissingServletRequestParameterException {
        // Authentication and authorization precede all parameter and catalog reads.
        ConsumidoresApiContract auth = consumers.getIfAvailable();
        if (auth == null) throw new DependencyUnavailableException("El adaptador de consumidores API no está integrado");
        Credentials credentials = decode(authorization);
        ConsumidorApiContexto context = auth.autenticarYAutorizar(credentials.id(), credentials.secret(), PERMISSION);
        if (context == null) throw new DependencyUnavailableException("El adaptador de consumidores API devolvió un resultado inválido");
        if (context.resultado() == AutorizacionConsumidorApi.NO_AUTENTICADO ||
                context.resultado() == AutorizacionConsumidorApi.INACTIVO || !context.activo()) {
            throw new AuthenticationRequiredException("Credenciales de consumidor inválidas");
        }
        if (context.idConsumidor() != null) request.setAttribute(RegistroConsultaApiFilter.CONSUMER_ID, context.idConsumidor());
        if (context.resultado() == AutorizacionConsumidorApi.SIN_PERMISO || !context.permiteConsultaAcademica()) {
            throw new AuthorizationDeniedException("El consumidor no tiene permiso para consultar información académica");
        }
        if (context.resultado() != AutorizacionConsumidorApi.AUTENTICADO_AUTORIZADO) {
            throw new AuthenticationRequiredException("No fue posible autenticar al consumidor");
        }

        if (cedula == null || cedula.isBlank() || codigoPeriodo == null || codigoPeriodo.isBlank()) {
            throw new MissingServletRequestParameterException(cedula == null || cedula.isBlank() ? "cedula" : "periodo", "String");
        }
        PersonasConsultaContract personContract = require(people.getIfAvailable(), "PersonasConsultaContract");
        PeriodosConsultaContract periodContract = require(periods.getIfAvailable(), "PeriodosConsultaContract");
        EstudianteRef student = personContract.buscarEstudiantePorCedula(cedula.trim())
                .orElseThrow(() -> new ResourceNotFoundException("No existe el estudiante solicitado"));
        PeriodoRef period = periodContract.buscarPeriodoPorCodigo(codigoPeriodo.trim())
                .orElseThrow(() -> new ResourceNotFoundException("No existe el período solicitado"));
        ConsultaAcademicaCompletaContract query = require(academic.getIfAvailable(), "ConsultaAcademicaCompletaContract");
        String requestId = (String) request.getAttribute(RegistroConsultaApiFilter.REQUEST_ID);
        ConsultaAcademicaCompletaRef result = query.consultar(student.idEstudiante(), period.idPeriodo(), requestId);
        if (result == null) throw new DependencyUnavailableException("La consulta académica no produjo respuesta");
        return new ConsultaAcademicaRespuesta(result.idSolicitud(), result.consultadoEn(), result.idEstudiante(),
                result.idPeriodo(), result.asignaturas().stream().map(a -> new AsignaturaAcademicaRespuesta(
                a.idAsignatura(), a.codigoAsignatura(), a.nombreAsignatura(), a.idGrupo(), a.grupo(),
                a.componentes().stream().map(c -> new ComponenteAcademicoRespuesta(c.idComponente(), c.nombre(),
                        c.estado(), c.valorVisible())).toList(), a.notaFinal(), a.estadoNotaFinal())).toList());
    }

    private static <T> T require(T dependency, String name) {
        if (dependency == null) throw new DependencyUnavailableException("El adaptador " + name + " no está integrado");
        return dependency;
    }

    private static Credentials decode(String authorization) {
        if (authorization == null || !authorization.regionMatches(true, 0, "Basic ", 0, 6))
            throw new AuthenticationRequiredException("Se requiere una credencial reconocida por el contrato de consumidores API");
        try {
            String value = new String(Base64.getDecoder().decode(authorization.substring(6).trim()), StandardCharsets.UTF_8);
            int separator = value.indexOf(':');
            if (separator < 1 || separator == value.length() - 1) throw new IllegalArgumentException();
            return new Credentials(value.substring(0, separator), value.substring(separator + 1));
        } catch (IllegalArgumentException ex) {
            throw new AuthenticationRequiredException("Credenciales de consumidor inválidas");
        }
    }

    private record Credentials(String id, String secret) {}
}
