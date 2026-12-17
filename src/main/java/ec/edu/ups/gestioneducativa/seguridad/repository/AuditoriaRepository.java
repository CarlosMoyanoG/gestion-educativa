package ec.edu.ups.gestioneducativa.seguridad.repository;

import ec.edu.ups.gestioneducativa.seguridad.model.Auditoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditoriaRepository
        extends JpaRepository<Auditoria, Long> {
}