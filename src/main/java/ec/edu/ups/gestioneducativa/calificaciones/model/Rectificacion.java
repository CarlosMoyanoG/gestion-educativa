package ec.edu.ups.gestioneducativa.calificaciones.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.calificaciones.model.Calificacion;
import ec.edu.ups.gestioneducativa.matricula.model.DetalleMatricula;
import ec.edu.ups.gestioneducativa.seguridad.model.Usuario;
import ec.edu.ups.gestioneducativa.seguridad.model.Usuario;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name="rectificacion")
public class Rectificacion {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_rectificacion", nullable=false) Integer idRectificacion;
    @Column(name="id_calificacion", nullable=true) Integer idCalificacion;
    @Column(name="id_detalle", nullable=true) Integer idDetalle;
    @Column(name="valor_anterior", nullable=true, columnDefinition="numeric(5,2)") java.math.BigDecimal valorAnterior;
    @Column(name="valor_nuevo", nullable=true, columnDefinition="numeric(5,2)") java.math.BigDecimal valorNuevo;
    @Column(name="id_autor", nullable=false) Integer idAutor;
    @Column(name="id_autorizador", nullable=false) Integer idAutorizador;
    @Column(name="fecha", nullable=false, columnDefinition="timestamp with time zone") java.time.OffsetDateTime fecha = java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC);
    @Column(name="motivo", nullable=false, length=500) String motivo;
    @ManyToOne(fetch=FetchType.LAZY, optional=true)
    @JoinColumn(name="id_calificacion", referencedColumnName="id_calificacion", insertable=false, updatable=false)
    Calificacion calificacion;
    @ManyToOne(fetch=FetchType.LAZY, optional=true)
    @JoinColumn(name="id_detalle", referencedColumnName="id_detalle", insertable=false, updatable=false)
    DetalleMatricula detalleMatricula;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_autor", referencedColumnName="id_usuario", insertable=false, updatable=false)
    Usuario usuario;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_autorizador", referencedColumnName="id_usuario", insertable=false, updatable=false)
    Usuario usuario2;
    public Rectificacion() {}

 
    public Integer getIdRectificacion() { return idRectificacion; }
    public void setIdRectificacion(Integer idRectificacion) { this.idRectificacion = idRectificacion; }
    public Integer getIdCalificacion() { return idCalificacion; }
    public void setIdCalificacion(Integer idCalificacion) { this.idCalificacion = idCalificacion; }
    public Integer getIdDetalle() { return idDetalle; }
    public void setIdDetalle(Integer idDetalle) { this.idDetalle = idDetalle; }
    public java.math.BigDecimal getValorAnterior() { return valorAnterior; }
    public void setValorAnterior(java.math.BigDecimal valorAnterior) { this.valorAnterior = valorAnterior; }
    public java.math.BigDecimal getValorNuevo() { return valorNuevo; }
    public void setValorNuevo(java.math.BigDecimal valorNuevo) { this.valorNuevo = valorNuevo; }
    public Integer getIdAutor() { return idAutor; }
    public void setIdAutor(Integer idAutor) { this.idAutor = idAutor; }
    public Integer getIdAutorizador() { return idAutorizador; }
    public void setIdAutorizador(Integer idAutorizador) { this.idAutorizador = idAutorizador; }
    public java.time.OffsetDateTime getFecha() { return fecha; }
    public void setFecha(java.time.OffsetDateTime fecha) { this.fecha = fecha; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public Calificacion getCalificacion() { return calificacion; }
    public void setCalificacion(Calificacion calificacion) { this.calificacion = calificacion; }
    public DetalleMatricula getDetalleMatricula() { return detalleMatricula; }
    public void setDetalleMatricula(DetalleMatricula detalleMatricula) { this.detalleMatricula = detalleMatricula; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Usuario getUsuario2() { return usuario2; }
    public void setUsuario2(Usuario usuario2) { this.usuario2 = usuario2; }
}

