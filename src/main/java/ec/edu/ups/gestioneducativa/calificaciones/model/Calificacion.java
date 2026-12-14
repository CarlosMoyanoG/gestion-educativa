package ec.edu.ups.gestioneducativa.calificaciones.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.matricula.model.DetalleMatricula;
import ec.edu.ups.gestioneducativa.calificaciones.model.ComponenteEvaluacion;
import java.math.BigDecimal;

@Entity
@Table(name="calificacion")
public class Calificacion {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_calificacion", nullable=false) Integer idCalificacion;
    @Column(name="id_detalle", nullable=false) Integer idDetalle;
    @Column(name="id_grupo", nullable=false) Integer idGrupo;
    @Column(name="id_componente", nullable=false) Integer idComponente;
    @Column(name="id_configuracion", nullable=false) Integer idConfiguracion;
    @Column(name="valor", nullable=true, columnDefinition="numeric(5,2)") java.math.BigDecimal valor;
    @Column(name="estado", nullable=false, length=30) String estado;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumns({@JoinColumn(name="id_detalle", referencedColumnName="id_detalle", insertable=false, updatable=false), @JoinColumn(name="id_grupo", referencedColumnName="id_grupo", insertable=false, updatable=false)})
    DetalleMatricula detalleMatricula;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumns({@JoinColumn(name="id_componente", referencedColumnName="id_componente", insertable=false, updatable=false), @JoinColumn(name="id_grupo", referencedColumnName="id_grupo", insertable=false, updatable=false)})
    ComponenteEvaluacion componenteEvaluacion;
    public Calificacion() {}

 
    public Integer getIdCalificacion() { return idCalificacion; }
    public void setIdCalificacion(Integer idCalificacion) { this.idCalificacion = idCalificacion; }
    public Integer getIdDetalle() { return idDetalle; }
    public void setIdDetalle(Integer idDetalle) { this.idDetalle = idDetalle; }
    public Integer getIdGrupo() { return idGrupo; }
    public void setIdGrupo(Integer idGrupo) { this.idGrupo = idGrupo; }
    public Integer getIdComponente() { return idComponente; }
    public void setIdComponente(Integer idComponente) { this.idComponente = idComponente; }
    public Integer getIdConfiguracion() { return idConfiguracion; }
    public void setIdConfiguracion(Integer idConfiguracion) { this.idConfiguracion = idConfiguracion; }
    public java.math.BigDecimal getValor() { return valor; }
    public void setValor(java.math.BigDecimal valor) { this.valor = valor; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public DetalleMatricula getDetalleMatricula() { return detalleMatricula; }
    public void setDetalleMatricula(DetalleMatricula detalleMatricula) { this.detalleMatricula = detalleMatricula; }
    public ComponenteEvaluacion getComponenteEvaluacion() { return componenteEvaluacion; }
    public void setComponenteEvaluacion(ComponenteEvaluacion componenteEvaluacion) { this.componenteEvaluacion = componenteEvaluacion; }
}

