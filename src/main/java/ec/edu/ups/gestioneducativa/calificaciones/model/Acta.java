package ec.edu.ups.gestioneducativa.calificaciones.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import java.time.OffsetDateTime;

@Entity
@Table(name="acta")
public class Acta {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_acta", nullable=false) Integer idActa;
    @Column(name="id_grupo", nullable=false, unique=true) Integer idGrupo;
    @Column(name="id_configuracion") Integer idConfiguracion;
    @Column(name="estado", nullable=false, length=10) String estado;
    @Column(name="fecha_cierre", nullable=true, columnDefinition="timestamp with time zone") java.time.OffsetDateTime fechaCierre;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_grupo", referencedColumnName="id_grupo", insertable=false, updatable=false)
    Grupo grupo;
    public Acta() {}

 
    public Integer getIdActa() { return idActa; }
    public void setIdActa(Integer idActa) { this.idActa = idActa; }
    public Integer getIdGrupo() { return idGrupo; }
    public void setIdGrupo(Integer idGrupo) { this.idGrupo = idGrupo; }
    public Integer getIdConfiguracion() { return idConfiguracion; }
    public void setIdConfiguracion(Integer idConfiguracion) { this.idConfiguracion = idConfiguracion; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public java.time.OffsetDateTime getFechaCierre() { return fechaCierre; }
    public void setFechaCierre(java.time.OffsetDateTime fechaCierre) { this.fechaCierre = fechaCierre; }
    public Grupo getGrupo() { return grupo; }
    public void setGrupo(Grupo grupo) { this.grupo = grupo; }
}

