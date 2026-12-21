package ec.edu.ups.gestioneducativa.certificacion.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="detalle_certificado")
public class DetalleCertificado {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_detalle_certificado") private Integer id;
    @Column(name="id_certificado",nullable=false) private Integer idCertificado;
    @Column(name="codigo_asignatura",nullable=false,length=15) private String codigoAsignatura;
    @Column(name="asignatura",nullable=false,length=100) private String asignatura;
    @Column(name="grupo",nullable=false,length=10) private String grupo;
    @Column(name="nota",nullable=false,precision=5,scale=2) private BigDecimal nota;
    public DetalleCertificado() {}
    public DetalleCertificado(Integer idCertificado,String codigoAsignatura,String asignatura,String grupo,BigDecimal nota) {
        this.idCertificado=idCertificado; this.codigoAsignatura=codigoAsignatura; this.asignatura=asignatura; this.grupo=grupo; this.nota=nota;
    }
    public String getCodigoAsignatura() { return codigoAsignatura; }
    public String getAsignatura() { return asignatura; }
    public String getGrupo() { return grupo; }
    public BigDecimal getNota() { return nota; }
}
