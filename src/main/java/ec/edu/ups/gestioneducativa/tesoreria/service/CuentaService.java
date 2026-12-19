package ec.edu.ups.gestioneducativa.tesoreria.service;
import ec.edu.ups.gestioneducativa.common.contract.CuentasActivasContract;
import ec.edu.ups.gestioneducativa.common.exception.*;
import ec.edu.ups.gestioneducativa.tesoreria.dto.CuentaDto;
import ec.edu.ups.gestioneducativa.tesoreria.model.CuentaContable;
import ec.edu.ups.gestioneducativa.tesoreria.repository.CuentaContableRepository;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@Transactional(readOnly=true)
public class CuentaService implements CuentasActivasContract {
    private final CuentaContableRepository cuentas;
    private final AuditoriaTesoreria auditoria;
    public CuentaService(CuentaContableRepository cuentas,AuditoriaTesoreria auditoria) { this.cuentas=cuentas; this.auditoria=auditoria; }
    public List<CuentaDto.Respuesta> listar() { return cuentas.findAll().stream().map(CuentaDto.Respuesta::de).toList(); }
    public CuentaDto.Respuesta obtener(Integer id) { return CuentaDto.Respuesta.de(buscar(id)); }
    private CuentaContable buscar(Integer id) { return cuentas.findById(id).orElseThrow(()->new ResourceNotFoundException("Cuenta inexistente")); }
    @Transactional public CuentaDto.Respuesta crear(CuentaDto.Solicitud s) {
        String codigo=s.codigo().trim();
        if(cuentas.findByCodigo(codigo).isPresent()) throw new ConflictException("El código de cuenta ya existe");
        CuentaContable c=new CuentaContable(); c.setCodigo(codigo); c.setNombre(s.nombre().trim()); c.setActiva(s.activa());
        cuentas.save(c); auditoria.registrar("CREAR","cuenta_contable",c.getIdCuenta()); return CuentaDto.Respuesta.de(c);
    }
    @Transactional public CuentaDto.Respuesta actualizar(Integer id,CuentaDto.Solicitud s) {
        CuentaContable c=buscar(id);
        if(!c.getCodigo().equals(s.codigo().trim())) throw new BusinessRuleException("El código de una cuenta existente es inmutable");
        c.setNombre(s.nombre().trim()); c.setActiva(s.activa()); cuentas.save(c);
        auditoria.registrar("ACTUALIZAR","cuenta_contable",id); return CuentaDto.Respuesta.de(c);
    }
    public Optional<Integer> buscarCuentaActiva(String codigo) {
        if(codigo==null) return Optional.empty();
        return cuentas.findByCodigoAndActivaTrue(codigo.trim()).map(CuentaContable::getIdCuenta);
    }
    public boolean estaActiva(Integer id) { return id!=null && cuentas.findById(id).map(CuentaContable::getActiva).orElse(false); }
}
