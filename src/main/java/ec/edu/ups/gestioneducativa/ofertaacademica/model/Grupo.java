package ec.edu.ups.gestioneducativa.ofertaacademica.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Asignatura;
import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import java.math.BigDecimal;

@Entity
@Table(name="grupo")
public class Grupo {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_grupo", nullable=false) Integer idGrupo;
    @Column(name="id_asignatura", nullable=false) Integer idAsignatura;
    @Column(name="id_periodo", nullable=false) Integer idPeriodo;
    @Column(name="codigo", nullable=false, length=10) String codigo;
    @Column(name="modalidad", nullable=false, length=12) String modalidad;
    @Column(name="cupo", nullable=false) Integer cupo;
    @Column(name="cupos_disponibles", nullable=false) Integer cuposDisponibles;
    @Column(name="escala_min", nullable=true, columnDefinition="numeric(5,2)") java.math.BigDecimal escalaMin;
    @Column(name="escala_max", nullable=true, columnDefinition="numeric(5,2)") java.math.BigDecimal escalaMax;
    @Column(name="version_evaluacion", nullable=false) Integer versionEvaluacion = 0;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_asignatura", referencedColumnName="id_asignatura", insertable=false, updatable=false)
    Asignatura asignatura;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_periodo", referencedColumnName="id_periodo", insertable=false, updatable=false)
    PeriodoLectivo periodoLectivo;
    public Grupo() {}

 
    public Integer getIdGrupo() { return idGrupo; }
    public void setIdGrupo(Integer idGrupo) { this.idGrupo = idGrupo; }
    public Integer getIdAsignatura() { return idAsignatura; }
    public void setIdAsignatura(Integer idAsignatura) { this.idAsignatura = idAsignatura; }
    public Integer getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(Integer idPeriodo) { this.idPeriodo = idPeriodo; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getModalidad() { return modalidad; }
    public void setModalidad(String modalidad) { this.modalidad = modalidad; }
    public Integer getCupo() { return cupo; }
    public void setCupo(Integer cupo) { this.cupo = cupo; }
    public Integer getCuposDisponibles() { return cuposDisponibles; }
    public void setCuposDisponibles(Integer cuposDisponibles) { this.cuposDisponibles = cuposDisponibles; }
    public java.math.BigDecimal getEscalaMin() { return escalaMin; }
    public void setEscalaMin(java.math.BigDecimal escalaMin) { this.escalaMin = escalaMin; }
    public java.math.BigDecimal getEscalaMax() { return escalaMax; }
    public void setEscalaMax(java.math.BigDecimal escalaMax) { this.escalaMax = escalaMax; }
    public Integer getVersionEvaluacion() { return versionEvaluacion; }
    public void setVersionEvaluacion(Integer versionEvaluacion) { this.versionEvaluacion = versionEvaluacion; }
    public Asignatura getAsignatura() { return asignatura; }
    public void setAsignatura(Asignatura asignatura) { this.asignatura = asignatura; }
    public PeriodoLectivo getPeriodoLectivo() { return periodoLectivo; }
    public void setPeriodoLectivo(PeriodoLectivo periodoLectivo) { this.periodoLectivo = periodoLectivo; }
}

