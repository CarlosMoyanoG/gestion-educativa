package ec.edu.ups.gestioneducativa.configuracion.service;

import ec.edu.ups.gestioneducativa.common.contract.UsuarioContexto;
import ec.edu.ups.gestioneducativa.common.exception.ConflictException;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.common.service.AccesoModuloService;
import ec.edu.ups.gestioneducativa.configuracion.dto.ParametroSistemaRespuesta;
import ec.edu.ups.gestioneducativa.configuracion.dto.ParametroSistemaSolicitud;
import ec.edu.ups.gestioneducativa.configuracion.model.ParametroSistema;
import ec.edu.ups.gestioneducativa.configuracion.repository.ParametroSistemaRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParametroSistemaService {
    private final ParametroSistemaRepository parametros;
    private final AccesoModuloService acceso;

    public ParametroSistemaService(ParametroSistemaRepository parametros, AccesoModuloService acceso) {
        this.parametros = parametros; this.acceso = acceso;
    }

    @Transactional
    public ParametroSistemaRespuesta registrar(ParametroSistemaSolicitud solicitud) {
        UsuarioContexto actor = acceso.exigir("configuracion", "configurar");
        int version = parametros.findTopByAmbitoAndClaveOrderByVersionDesc(solicitud.ambito().strip(), solicitud.clave().strip())
                .map(p -> p.getVersion() + 1).orElse(1);
        ParametroSistema p = new ParametroSistema(); p.setAmbito(solicitud.ambito().strip());
        p.setClave(solicitud.clave().strip()); p.setValor(solicitud.valor()); p.setVersion(version); p.setIdUsuario(actor.idUsuario());
        try { p = parametros.saveAndFlush(p); }
        catch (DataIntegrityViolationException ex) { throw new ConflictException("Conflicto concurrente al versionar el parámetro; consulte el historial y reintente"); }
        acceso.auditar("CREAR_VERSION", "parametro_sistema", p.getIdParametro().toString());
        return respuesta(p);
    }

    @Transactional(readOnly = true)
    public ParametroSistemaRespuesta vigente(String ambito, String clave) {
        acceso.exigir("configuracion", "consultar");
        return parametros.findTopByAmbitoAndClaveOrderByVersionDesc(ambito, clave).map(this::respuesta)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el parámetro solicitado"));
    }

    @Transactional(readOnly = true)
    public List<ParametroSistemaRespuesta> historial(String ambito, String clave) {
        acceso.exigir("configuracion", "consultar");
        List<ParametroSistemaRespuesta> result = parametros.findByAmbitoAndClaveOrderByVersionDesc(ambito, clave).stream().map(this::respuesta).toList();
        if (result.isEmpty()) throw new ResourceNotFoundException("No existe el parámetro solicitado");
        return result;
    }

    private ParametroSistemaRespuesta respuesta(ParametroSistema p) {
        return new ParametroSistemaRespuesta(p.getIdParametro(), p.getAmbito(), p.getClave(), p.getValor(), p.getVersion(), p.getFecha(), p.getIdUsuario());
    }
}
