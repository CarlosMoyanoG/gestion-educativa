package ec.edu.ups.gestioneducativa.certificacion.service;
import ec.edu.ups.gestioneducativa.certificacion.dto.CertificadoDto;
import ec.edu.ups.gestioneducativa.certificacion.model.*;
import ec.edu.ups.gestioneducativa.certificacion.repository.*;
import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.common.exception.*;
import ec.edu.ups.gestioneducativa.tesoreria.service.*;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @Transactional(readOnly=true)
public class CertificadoService {
    private final CertificadoRepository certificados; private final DetalleCertificadoRepository detalles;
    private final ObjectProvider<NotasPublicadasContract> notas; private final ObjectProvider<MatriculasConfirmadasContract> matriculas;
    private final AuditoriaTesoreria auditoria;
    public CertificadoService(CertificadoRepository certificados,DetalleCertificadoRepository detalles,
        ObjectProvider<NotasPublicadasContract> notas,ObjectProvider<MatriculasConfirmadasContract> matriculas,AuditoriaTesoreria auditoria) {
        this.certificados=certificados; this.detalles=detalles; this.notas=notas; this.matriculas=matriculas; this.auditoria=auditoria;
    }
    @Transactional public CertificadoDto.Respuesta emitir(CertificadoDto.Solicitud s) {
        var n=notas.getIfAvailable(); var m=matriculas.getIfAvailable();
        if(n==null || m==null) throw new DependenciaPendienteException("Los módulos de notas y matrículas deben estar disponibles");
        String estudiante=s.idEstudiante().trim();
        var grupos=m.consultarGruposConfirmados(estudiante,s.idPeriodo());
        if(grupos.isEmpty()) throw new BusinessRuleException("El estudiante no tiene matrícula confirmada en el período");
        var publicadas=n.consultarNotasPublicadas(estudiante,s.idPeriodo());
        if(publicadas.isEmpty()) throw new BusinessRuleException("No hay notas publicadas para certificar");
        for(var nota:publicadas) {
            if(nota.estado()!=EstadoNotaConsulta.publicada || nota.valor()==null ||
               grupos.stream().noneMatch(g->Objects.equals(g.codigoAsignatura(),nota.asignaturaCodigo()) && Objects.equals(g.codigoGrupo(),nota.grupo())))
                throw new BusinessRuleException("La nota publicada no corresponde a una matrícula confirmada");
        }
        Certificado c=new Certificado(); c.setIdEstudiante(estudiante); c.setIdPeriodo(s.idPeriodo());
        c.setCodigoVerificacion(UUID.randomUUID().toString()); c.setFechaEmision(OffsetDateTime.now(ZoneOffset.UTC)); certificados.save(c);
        for(var nota:publicadas) detalles.save(new DetalleCertificado(c.getIdCertificado(),nota.asignaturaCodigo(),nota.asignatura(),nota.grupo(),nota.valor()));
        auditoria.registrar("EMITIR","certificado",c.getIdCertificado());
        return respuesta(c);
    }
    public CertificadoDto.Respuesta obtener(Integer id) {
        return respuesta(certificados.findById(id).orElseThrow(()->new ResourceNotFoundException("Certificado inexistente")));
    }
    public CertificadoDto.Respuesta verificar(String codigo) {
        return respuesta(certificados.findByCodigoVerificacion(codigo).orElseThrow(()->new ResourceNotFoundException("Código de certificado inexistente")));
    }
    private CertificadoDto.Respuesta respuesta(Certificado c) {
        var items=detalles.findByIdCertificadoOrderByIdAsc(c.getIdCertificado()).stream()
            .map(d->new CertificadoDto.Asignatura(d.getCodigoAsignatura(),d.getAsignatura(),d.getGrupo(),d.getNota())).toList();
        return new CertificadoDto.Respuesta(c.getIdCertificado(),c.getIdEstudiante(),c.getIdPeriodo(),c.getCodigoVerificacion(),c.getFechaEmision(),items);
    }
}
