package ec.edu.ups.gestioneducativa.ofertaacademica.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="plan_estudio")
public class PlanEstudio {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_plan", nullable=false) Integer idPlan;
    @Column(name="codigo", nullable=false, unique=true, length=15) String codigo;
    @Column(name="vigencia_inicio", nullable=false) java.time.LocalDate vigenciaInicio;
    @Column(name="vigencia_fin", nullable=false) java.time.LocalDate vigenciaFin;
    public PlanEstudio() {}

 
    public Integer getIdPlan() { return idPlan; }
    public void setIdPlan(Integer idPlan) { this.idPlan = idPlan; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public java.time.LocalDate getVigenciaInicio() { return vigenciaInicio; }
    public void setVigenciaInicio(java.time.LocalDate vigenciaInicio) { this.vigenciaInicio = vigenciaInicio; }
    public java.time.LocalDate getVigenciaFin() { return vigenciaFin; }
    public void setVigenciaFin(java.time.LocalDate vigenciaFin) { this.vigenciaFin = vigenciaFin; }
}

