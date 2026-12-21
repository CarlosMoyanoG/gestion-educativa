package ec.edu.ups.gestioneducativa.tesoreria.service;
import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.common.exception.*;
import ec.edu.ups.gestioneducativa.contabilidad.model.TransaccionCaja;
import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import ec.edu.ups.gestioneducativa.tesoreria.model.*;
import ec.edu.ups.gestioneducativa.tesoreria.repository.*;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
@Service
public class EmisionComprobanteService implements EmisionComprobanteContract {
    private final ComprobanteRepository comprobantes; private final LineaComprobanteRepository lineas;
    private final EntityManager em; private final AuditoriaTesoreria auditoria;
    public EmisionComprobanteService(ComprobanteRepository comprobantes,LineaComprobanteRepository lineas,EntityManager em,AuditoriaTesoreria auditoria) {
        this.comprobantes=comprobantes; this.lineas=lineas; this.em=em; this.auditoria=auditoria;
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public String emitir(UUID id,ComandoComprobante s) {
        if(id==null || s==null || s.numero()==null || s.numero().isBlank() || s.numero().length()>20 ||
            s.adquirente()==null || s.adquirente().isBlank() || s.adquirente().length()>120 ||
            s.total()==null || s.total().signum()<0 || s.total().scale()>2 || s.total().precision()-s.total().scale()>8 ||
            s.lineas()==null || s.lineas().isEmpty()) throw new BusinessRuleException("Comprobante incompleto o importe inválido");
        TransaccionCaja caja=em.find(TransaccionCaja.class,id);
        if(caja==null || !"INGRESO".equals(String.valueOf(caja.getTipo()))) throw new BusinessRuleException("El comprobante requiere un ingreso de caja");
        if(caja.getImporte().compareTo(s.total())!=0) throw new BusinessRuleException("El total debe coincidir con el ingreso");
        if(s.idEstudiante()!=null && em.find(Estudiante.class,s.idEstudiante())==null) throw new ResourceNotFoundException("Estudiante inexistente");
        if(comprobantes.existsByNumero(s.numero().trim()) || comprobantes.existsByIdTransaccion(id)) throw new ConflictException("El comprobante o la transacción ya existe");
        BigDecimal suma=BigDecimal.ZERO;
        for(var l:s.lineas()) {
            if(l==null || l.concepto()==null || l.concepto().isBlank() || l.concepto().length()>120 ||
               l.valor()==null || l.valor().signum()<0 || l.valor().scale()>2 || l.valor().precision()-l.valor().scale()>8)
                throw new BusinessRuleException("Línea de comprobante inválida");
            if(l.idRubro()!=null && em.find(Rubro.class,l.idRubro())==null) throw new ResourceNotFoundException("Rubro inexistente");
            suma=suma.add(l.valor());
        }
        if(suma.compareTo(s.total())!=0) throw new BusinessRuleException("La suma de las líneas no coincide con el total");
        Comprobante c=new Comprobante(); c.setNumero(s.numero().trim()); c.setIdTransaccion(id); c.setIdEstudiante(s.idEstudiante());
        c.setAdquirente(s.adquirente().trim()); c.setFecha(OffsetDateTime.now(ZoneOffset.UTC)); c.setTotal(s.total()); c.setEstado(EstadoComprobante.EMITIDO.name());
        comprobantes.save(c);
        for(var l:s.lineas()) {
            LineaComprobante linea=new LineaComprobante(); linea.setIdComprobante(c.getIdComprobante()); linea.setIdRubro(l.idRubro());
            linea.setConcepto(l.concepto().trim()); linea.setValor(l.valor()); lineas.save(linea);
        }
        auditoria.registrar("EMITIR","comprobante",c.getIdComprobante()); return c.getNumero();
    }
}
