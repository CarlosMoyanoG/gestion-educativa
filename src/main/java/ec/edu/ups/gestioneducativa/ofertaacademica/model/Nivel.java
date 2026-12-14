package ec.edu.ups.gestioneducativa.ofertaacademica.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.PlanEstudio;

@Entity
@Table(name="nivel")
public class Nivel {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_nivel", nullable=false) Integer idNivel;
    @Column(name="id_plan", nullable=false) Integer idPlan;
    @Column(name="numero", nullable=false) Short numero;
    @Column(name="nombre", nullable=false, length=40) String nombre;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_plan", referencedColumnName="id_plan", insertable=false, updatable=false)
    PlanEstudio planEstudio;
    public Nivel() {}

 
    public Integer getIdNivel() { return idNivel; }
    public void setIdNivel(Integer idNivel) { this.idNivel = idNivel; }
    public Integer getIdPlan() { return idPlan; }
    public void setIdPlan(Integer idPlan) { this.idPlan = idPlan; }
    public Short getNumero() { return numero; }
    public void setNumero(Short numero) { this.numero = numero; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public PlanEstudio getPlanEstudio() { return planEstudio; }
    public void setPlanEstudio(PlanEstudio planEstudio) { this.planEstudio = planEstudio; }
}

