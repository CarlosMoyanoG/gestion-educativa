
package ec.edu.ups.gestioneducativa.configuracion.service;

import ec.edu.ups.gestioneducativa.common.contract.PeriodoRef;
import ec.edu.ups.gestioneducativa.common.contract.PeriodosConsultaContract;
import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import ec.edu.ups.gestioneducativa.configuracion.repository.PeriodoLectivoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class PeriodoLectivoService implements PeriodosConsultaContract {

    private final PeriodoLectivoRepository repository;

    public PeriodoLectivoService(PeriodoLectivoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public PeriodoRef registrarPeriodo(String codigo, java.time.LocalDate fechaInicio,
                                       java.time.LocalDate fechaFin, String estado) {

        if (codigo == null || codigo.isBlank()) {
            throw new BusinessRuleException("El código del período es obligatorio");
        }

        if (fechaInicio == null || fechaFin == null) {
            throw new BusinessRuleException("Las fechas de inicio y fin son obligatorias");
        }

        if (fechaFin.isBefore(fechaInicio)) {
            throw new BusinessRuleException(
                    "La fecha de finalización no puede ser anterior a la fecha de inicio");
        }

        if (estado == null || (!estado.equals("ACTIVO") && !estado.equals("INACTIVO"))) {
            throw new BusinessRuleException("El estado debe ser ACTIVO o INACTIVO");
        }

        codigo = codigo.trim();

        if (repository.existsByCodigo(codigo)) {
            throw new ConflictException("Ya existe un período con ese código");
        }

        PeriodoLectivo periodo = new PeriodoLectivo();
        periodo.setCodigo(codigo);
        periodo.setFechaInicio(fechaInicio);
        periodo.setFechaFin(fechaFin);
        periodo.setEstado(estado);

        return convertir(repository.save(periodo));
    }

    @Override
    public Optional<PeriodoRef> buscarPeriodo(Integer idPeriodo) {
        return repository.findById(idPeriodo).map(this::convertir);
    }

    @Override
    public Optional<PeriodoRef> buscarPeriodoPorCodigo(String codigo) {
        return repository.findByCodigo(codigo).map(this::convertir);
    }

    @Override
    public List<PeriodoRef> buscarPeriodosActivos() {
        return repository.findByEstado("ACTIVO").stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public PeriodoRef obtenerPeriodo(Integer idPeriodo) {
        return buscarPeriodo(idPeriodo)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe el período lectivo solicitado"));
    }

    private PeriodoRef convertir(PeriodoLectivo periodo) {
        return new PeriodoRef(
                periodo.getIdPeriodo(),
                periodo.getCodigo(),
                periodo.getFechaInicio(),
                periodo.getFechaFin(),
                "ACTIVO".equals(periodo.getEstado())
        );
    }
}
