package ec.edu.ups.gestioneducativa.certificacion.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import java.time.OffsetDateTime;

@Entity
@Table(name="certificado")
public class Certificado {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_certificado", nullable=false) Integer idCertificado;
    @Column(name="id_estudiante", nullable=false, length=20) String idEstudiante;
    @Column(name="id_periodo", nullable=false) Integer idPeriodo;
    @Column(name="codigo_verificacion", nullable=false, unique=true, length=40) String codigoVerificacion;
    @Column(name="fecha_emision", nullable=false, columnDefinition="timestamp with time zone") java.time.OffsetDateTime fechaEmision = java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC);
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_estudiante", referencedColumnName="id_estudiante", insertable=false, updatable=false)
    Estudiante estudiante;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_periodo", referencedColumnName="id_periodo", insertable=false, updatable=false)
    PeriodoLectivo periodoLectivo;
    public Certificado() {}

 
    public Integer getIdCertificado() { return idCertificado; }
    public void setIdCertificado(Integer idCertificado) { this.idCertificado = idCertificado; }
    public String getIdEstudiante() { return idEstudiante; }
    public void setIdEstudiante(String idEstudiante) { this.idEstudiante = idEstudiante; }
    public Integer getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(Integer idPeriodo) { this.idPeriodo = idPeriodo; }
    public String getCodigoVerificacion() { return codigoVerificacion; }
    public void setCodigoVerificacion(String codigoVerificacion) { this.codigoVerificacion = codigoVerificacion; }
    public java.time.OffsetDateTime getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(java.time.OffsetDateTime fechaEmision) { this.fechaEmision = fechaEmision; }
    public Estudiante getEstudiante() { return estudiante; }
    public void setEstudiante(Estudiante estudiante) { this.estudiante = estudiante; }
    public PeriodoLectivo getPeriodoLectivo() { return periodoLectivo; }
    public void setPeriodoLectivo(PeriodoLectivo periodoLectivo) { this.periodoLectivo = periodoLectivo; }
}

