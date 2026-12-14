package ec.edu.ups.gestioneducativa.calificaciones.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.matricula.model.DetalleMatricula;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name="nota_final")
public class NotaFinal {
    @Id @Column(name="id_detalle", nullable=false) Integer idDetalle;
    @Column(name="id_grupo", nullable=false) Integer idGrupo;
    @Column(name="id_configuracion") Integer idConfiguracion;
    @Column(name="valor", nullable=true, columnDefinition="numeric(5,2)") java.math.BigDecimal valor;
    @Column(name="estado", nullable=false, length=30) String estado;
    @Column(name="fecha_calculo", nullable=true, columnDefinition="timestamp with time zone") java.time.OffsetDateTime fechaCalculo;
    @ManyToOne(fetch=FetchType.LAZY, optional=true)
    @JoinColumn(name="id_detalle", referencedColumnName="id_detalle", insertable=false, updatable=false)
    DetalleMatricula detalleMatricula;
    public NotaFinal() {}

 
    public Integer getIdDetalle() { return idDetalle; }
    public void setIdDetalle(Integer idDetalle) { this.idDetalle = idDetalle; }
    public Integer getIdGrupo() { return idGrupo; }
    public void setIdGrupo(Integer idGrupo) { this.idGrupo = idGrupo; }
    public Integer getIdConfiguracion() { return idConfiguracion; }
    public void setIdConfiguracion(Integer idConfiguracion) { this.idConfiguracion = idConfiguracion; }
    public java.math.BigDecimal getValor() { return valor; }
    public void setValor(java.math.BigDecimal valor) { this.valor = valor; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public java.time.OffsetDateTime getFechaCalculo() { return fechaCalculo; }
    public void setFechaCalculo(java.time.OffsetDateTime fechaCalculo) { this.fechaCalculo = fechaCalculo; }
    public DetalleMatricula getDetalleMatricula() { return detalleMatricula; }
    public void setDetalleMatricula(DetalleMatricula detalleMatricula) { this.detalleMatricula = detalleMatricula; }
}

