package ec.edu.ups.gestioneducativa.calificaciones.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.calificaciones.model.ConfiguracionEvaluacion;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import ec.edu.ups.gestioneducativa.calificaciones.model.ConfiguracionEvaluacion;
import java.math.BigDecimal;

@Entity
@Table(name="componente_evaluacion")
public class ComponenteEvaluacion {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_componente", nullable=false) Integer idComponente;
    @Column(name="id_configuracion", nullable=false) Integer idConfiguracion;
    @Column(name="id_grupo", nullable=false) Integer idGrupo;
    @Column(name="nombre", nullable=false, length=60) String nombre;
    @Column(name="peso", nullable=false, columnDefinition="numeric(5,2)") java.math.BigDecimal peso;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_configuracion", referencedColumnName="id_configuracion", insertable=false, updatable=false)
    ConfiguracionEvaluacion configuracionEvaluacion;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_grupo", referencedColumnName="id_grupo", insertable=false, updatable=false)
    Grupo grupo;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumns({@JoinColumn(name="id_configuracion", referencedColumnName="id_configuracion", insertable=false, updatable=false), @JoinColumn(name="id_grupo", referencedColumnName="id_grupo", insertable=false, updatable=false)})
    ConfiguracionEvaluacion configuracionEvaluacion2;
    public ComponenteEvaluacion() {}

 
    public Integer getIdComponente() { return idComponente; }
    public void setIdComponente(Integer idComponente) { this.idComponente = idComponente; }
    public Integer getIdConfiguracion() { return idConfiguracion; }
    public void setIdConfiguracion(Integer idConfiguracion) { this.idConfiguracion = idConfiguracion; }
    public Integer getIdGrupo() { return idGrupo; }
    public void setIdGrupo(Integer idGrupo) { this.idGrupo = idGrupo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public java.math.BigDecimal getPeso() { return peso; }
    public void setPeso(java.math.BigDecimal peso) { this.peso = peso; }
    public ConfiguracionEvaluacion getConfiguracionEvaluacion() { return configuracionEvaluacion; }
    public void setConfiguracionEvaluacion(ConfiguracionEvaluacion configuracionEvaluacion) { this.configuracionEvaluacion = configuracionEvaluacion; }
    public Grupo getGrupo() { return grupo; }
    public void setGrupo(Grupo grupo) { this.grupo = grupo; }
    public ConfiguracionEvaluacion getConfiguracionEvaluacion2() { return configuracionEvaluacion2; }
    public void setConfiguracionEvaluacion2(ConfiguracionEvaluacion configuracionEvaluacion2) { this.configuracionEvaluacion2 = configuracionEvaluacion2; }
}

