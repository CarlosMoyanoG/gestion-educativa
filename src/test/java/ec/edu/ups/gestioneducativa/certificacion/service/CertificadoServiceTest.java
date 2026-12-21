package ec.edu.ups.gestioneducativa.certificacion.service;
import ec.edu.ups.gestioneducativa.certificacion.dto.CertificadoDto;
import ec.edu.ups.gestioneducativa.certificacion.model.*;
import ec.edu.ups.gestioneducativa.certificacion.repository.*;
import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.tesoreria.service.*;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
class CertificadoServiceTest {
    @SuppressWarnings("unchecked")
    private final ObjectProvider<NotasPublicadasContract> notas=mock(ObjectProvider.class);
    @SuppressWarnings("unchecked")
    private final ObjectProvider<MatriculasConfirmadasContract> matriculas=mock(ObjectProvider.class);
    private final CertificadoRepository certificados=mock(CertificadoRepository.class);
    private final DetalleCertificadoRepository detalles=mock(DetalleCertificadoRepository.class);
    private final AuditoriaTesoreria auditoria=mock(AuditoriaTesoreria.class);
    private final CertificadoService servicio=new CertificadoService(certificados,detalles,notas,matriculas,auditoria);
    @Test void rechazaSinNotasPublicadas() {
        var n=mock(NotasPublicadasContract.class); var m=mock(MatriculasConfirmadasContract.class);
        when(notas.getIfAvailable()).thenReturn(n); when(matriculas.getIfAvailable()).thenReturn(m);
        when(m.consultarGruposConfirmados("E1",1)).thenReturn(List.of(new GrupoRef(1,"MAT","Matemática",1,"A",1,"P",10,List.of())));
        when(n.consultarNotasPublicadas("E1",1)).thenReturn(List.of());
        assertThatThrownBy(()->servicio.emitir(new CertificadoDto.Solicitud("E1",1))).isInstanceOf(BusinessRuleException.class);
        verify(certificados,never()).save(any());
    }
    @Test void conservaCeroPublicadoEnElCertificado() {
        var n=mock(NotasPublicadasContract.class); var m=mock(MatriculasConfirmadasContract.class);
        when(notas.getIfAvailable()).thenReturn(n); when(matriculas.getIfAvailable()).thenReturn(m);
        when(m.consultarGruposConfirmados("E1",1)).thenReturn(List.of(new GrupoRef(1,"MAT","Matemática",1,"A",1,"P",10,List.of())));
        when(n.consultarNotasPublicadas("E1",1)).thenReturn(List.of(new NotaPublicadaRef("MAT","Matemática","A",EstadoNotaConsulta.publicada,BigDecimal.ZERO)));
        when(certificados.save(any())).thenAnswer(i->{ Certificado c=i.getArgument(0); c.setIdCertificado(2); return c; });
        var resultado=servicio.emitir(new CertificadoDto.Solicitud("E1",1));
        assertThat(resultado.codigoVerificacion()).isNotBlank();
        verify(detalles).save(any(DetalleCertificado.class));
        verify(auditoria).registrar("EMITIR","certificado",2);
    }
}
