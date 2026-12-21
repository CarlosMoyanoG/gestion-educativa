package ec.edu.ups.gestioneducativa.tesoreria.service;
import ec.edu.ups.gestioneducativa.common.contract.AuditoriaContract;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
@Component
public class AuditoriaTesoreria {
    private final ObjectProvider<AuditoriaContract> auditoria;
    public AuditoriaTesoreria(ObjectProvider<AuditoriaContract> auditoria) { this.auditoria=auditoria; }
    public void registrar(String operacion,String entidad,Object id) {
        AuditoriaContract servicio=auditoria.getIfAvailable();
        if(servicio==null) throw new DependenciaPendienteException("El módulo de auditoría aún no está disponible");
        servicio.registrar(operacion,entidad,String.valueOf(id));
    }
}
