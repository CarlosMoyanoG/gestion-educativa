package ec.edu.ups.gestioneducativa.matricula.service;

import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.matricula.dto.SeleccionRequest;
import ec.edu.ups.gestioneducativa.matricula.repository.ConfirmacionRepository;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

@Service
@Validated
public class ConfirmacionService {
    private final SeleccionService seleccion;
    private final ConfirmacionRepository registro;
    private final ReservaCuposContract cupos;
    private final Optional<RubrosConsultaContract> tesoreria;
    private final AuditoriaContract auditoria;
    private final SeguridadContract seguridad;

    public ConfirmacionService(SeleccionService seleccion, ConfirmacionRepository registro,
            ReservaCuposContract cupos, Optional<RubrosConsultaContract> tesoreria,
            AuditoriaContract auditoria, SeguridadContract seguridad) {
        this.seleccion = seleccion;
        this.registro = registro;
        this.cupos = cupos;
        this.tesoreria = tesoreria;
        this.auditoria = auditoria;
        this.seguridad = seguridad;
    }

    @Schema(name = "ConfirmacionMatricula")
    public record Resultado(@Schema(example = "42") int idMatricula,
                            @Schema(example = "MAT-42") String numero,
                            @Schema(example = "2026-12-18") LocalDate fecha) {}

    @Transactional(rollbackFor = Exception.class)
    public Resultado confirmar(@Valid SeleccionRequest solicitud) {
        var actor = seguridad.usuarioActual()
                .filter(u -> u.permite("matricula", "crear"))
                .filter(u -> u.idEstudiante() == null || u.idEstudiante().equals(solicitud.idEstudiante()))
                .orElseThrow(() -> new AccessDeniedException("Acceso denegado"));

        var consulta = tesoreria.orElseThrow(SeleccionService.CatalogoNoDisponible::new);
        registro.bloquearEstudiante(solicitud.idEstudiante());
        seleccion.validar(solicitud);
        var fecha = LocalDate.now(ZoneId.of("America/Guayaquil"));
        var rubros = consulta.buscarRubrosAplicables(solicitud.idPeriodo(), fecha);
        for (var rubro : rubros) {
            if (!solicitud.idPeriodo().equals(rubro.idPeriodo()) || rubro.importe().signum() < 0) {
                throw new BusinessRuleException("Rubro incompatible con la matrícula");
            }
        }
        for (var grupo : solicitud.grupos().stream().sorted().toList()) {
            if (!cupos.reservarCupo(grupo)) {
                throw new ConflictException("Sin cupos en el grupo " + grupo);
            }
        }
        int id = registro.registrar(solicitud, actor.idUsuario(), fecha, rubros);
        auditoria.registrar("CONFIRMAR", "matricula", Integer.toString(id));
        return new Resultado(id, "MAT-" + id, fecha);
    }
}
