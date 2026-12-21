package ec.edu.ups.gestioneducativa.tesoreria.service;
import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.common.exception.*;
import ec.edu.ups.gestioneducativa.tesoreria.dto.RubroDto;
import ec.edu.ups.gestioneducativa.tesoreria.model.Rubro;
import ec.edu.ups.gestioneducativa.tesoreria.repository.*;
import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@Transactional(readOnly=true)
public class RubroService implements RubrosConsultaContract {
    private final RubroRepository rubros; private final CuentaContableRepository cuentas;
    private final AuditoriaTesoreria auditoria; private final EntityManager em;
    public RubroService(RubroRepository rubros,CuentaContableRepository cuentas,AuditoriaTesoreria auditoria,EntityManager em) {
        this.rubros=rubros; this.cuentas=cuentas; this.auditoria=auditoria; this.em=em;
    }
    public List<RubroDto.Respuesta> listar(Integer periodo) {
        if(em.find(PeriodoLectivo.class,periodo)==null) throw new ResourceNotFoundException("Período inexistente");
        return rubros.findByIdPeriodoOrderByCodigo(periodo).stream().map(RubroDto.Respuesta::de).toList();
    }
    public RubroDto.Respuesta obtener(Integer id) {
        return rubros.findById(id).map(RubroDto.Respuesta::de).orElseThrow(()->new ResourceNotFoundException("Rubro inexistente"));
    }
    @Transactional public RubroDto.Respuesta crear(RubroDto.Solicitud s) {
        if(s.vigenciaFin().isBefore(s.vigenciaInicio())) throw new BusinessRuleException("La vigencia final precede a la inicial");
        PeriodoLectivo p=em.find(PeriodoLectivo.class,s.idPeriodo());
        if(p==null) throw new ResourceNotFoundException("Período inexistente");
        if(s.vigenciaInicio().isBefore(p.getFechaInicio()) || s.vigenciaFin().isAfter(p.getFechaFin()))
            throw new BusinessRuleException("La vigencia debe estar dentro del período");
        if(!cuentas.findById(s.idCuenta()).map(c->Boolean.TRUE.equals(c.getActiva())).orElse(false))
            throw new BusinessRuleException("La cuenta debe existir y estar activa");
        if(rubros.existsByIdPeriodoAndCodigo(s.idPeriodo(),s.codigo().trim())) throw new ConflictException("El código de rubro ya existe en el período");
        Rubro r=new Rubro(); r.setIdPeriodo(s.idPeriodo()); r.setIdCuenta(s.idCuenta()); r.setCodigo(s.codigo().trim());
        r.setConcepto(s.concepto().trim()); r.setImporte(s.importe()); r.setVigenciaInicio(s.vigenciaInicio()); r.setVigenciaFin(s.vigenciaFin());
        rubros.save(r); auditoria.registrar("CREAR","rubro",r.getIdRubro()); return RubroDto.Respuesta.de(r);
    }
    public List<RubroRef> buscarRubrosAplicables(Integer periodo,LocalDate fecha) {
        if(periodo==null || fecha==null) throw new BusinessRuleException("Período y fecha son obligatorios");
        return rubros.aplicables(periodo,fecha).stream().map(r->new RubroRef(r.getIdRubro(),r.getIdPeriodo(),r.getIdCuenta(),r.getCodigo(),r.getConcepto(),r.getImporte())).toList();
    }
}
