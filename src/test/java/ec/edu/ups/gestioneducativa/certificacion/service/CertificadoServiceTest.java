package ec.edu.ups.gestioneducativa.certificacion.service;
import ec.edu.ups.gestioneducativa.certificacion.dto.CertificadoDto;
import ec.edu.ups.gestioneducativa.certificacion.model.*;
import ec.edu.ups.gestioneducativa.certificacion.repository.*;
import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.common.exception.BusinessRuleException;
import ec.edu.ups.gestioneducativa.common.exception.ResourceNotFoundException;
import ec.edu.ups.gestioneducativa.tesoreria.service.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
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
    @Test void noEmiteSiFaltanModulos() {
        assertThatThrownBy(()->servicio.emitir(new CertificadoDto.Solicitud("E1",1)))
            .isInstanceOf(DependenciaPendienteException.class);
        verifyNoInteractions(certificados,detalles,auditoria);
    }
    @Test void rechazaEstudianteSinMatriculaConfirmada() {
        var n=mock(NotasPublicadasContract.class); var m=mock(MatriculasConfirmadasContract.class);
        when(notas.getIfAvailable()).thenReturn(n); when(matriculas.getIfAvailable()).thenReturn(m);
        when(m.consultarGruposConfirmados("E1",1)).thenReturn(List.of());
        assertThatThrownBy(()->servicio.emitir(new CertificadoDto.Solicitud("E1",1)))
            .isInstanceOf(BusinessRuleException.class).hasMessageContaining("matrícula");
        verifyNoInteractions(n,certificados,detalles,auditoria);
    }
    @Test void rechazaNotaDeOtroGrupo() {
        var n=mock(NotasPublicadasContract.class); var m=mock(MatriculasConfirmadasContract.class);
        when(notas.getIfAvailable()).thenReturn(n); when(matriculas.getIfAvailable()).thenReturn(m);
        when(m.consultarGruposConfirmados("E1",1)).thenReturn(List.of(new GrupoRef(1,"MAT","Matemática",1,"A",1,"P",10,List.of())));
        when(n.consultarNotasPublicadas("E1",1)).thenReturn(List.of(new NotaPublicadaRef("MAT","Matemática","B",EstadoNotaConsulta.publicada,new BigDecimal("8.00"))));
        assertThatThrownBy(()->servicio.emitir(new CertificadoDto.Solicitud("E1",1)))
            .isInstanceOf(BusinessRuleException.class).hasMessageContaining("matrícula confirmada");
        verifyNoInteractions(certificados,detalles,auditoria);
    }
    @Test void consultaCopiaHistoricaPorIdYVerificacion() {
        var c=new Certificado(); c.setIdCertificado(3); c.setIdEstudiante("E1"); c.setIdPeriodo(1); c.setCodigoVerificacion("codigo");
        when(certificados.findById(3)).thenReturn(Optional.of(c));
        when(certificados.findByCodigoVerificacion("codigo")).thenReturn(Optional.of(c));
        when(detalles.findByIdCertificadoOrderByIdAsc(3)).thenReturn(List.of(
            new DetalleCertificado(3,"MAT","Matemática","A",new BigDecimal("8.50"))));
        var resultado=servicio.obtener(3);
        assertThat(resultado.asignaturas()).singleElement().satisfies(a->{
            assertThat(a.codigo()).isEqualTo("MAT");
            assertThat(a.notaPublicada()).isEqualByComparingTo("8.50");
        });
        assertThat(servicio.verificar("codigo")).isEqualTo(resultado);
        assertThatThrownBy(()->servicio.obtener(99)).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(()->servicio.verificar("otro")).isInstanceOf(ResourceNotFoundException.class);
    }
}
