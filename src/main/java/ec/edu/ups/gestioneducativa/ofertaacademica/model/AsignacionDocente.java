package ec.edu.ups.gestioneducativa.ofertaacademica.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import ec.edu.ups.gestioneducativa.personas.model.Docente;
import java.time.LocalDate;

@Entity
@Table(name="asignacion_docente")
public class AsignacionDocente {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_asignacion", nullable=false) Integer idAsignacion;
    @Column(name="id_grupo", nullable=false) Integer idGrupo;
    @Column(name="id_docente", nullable=false, length=20) String idDocente;
    @Column(name="rol", nullable=false, length=40) String rol;
    @Column(name="vigencia_inicio", nullable=false) java.time.LocalDate vigenciaInicio;
    @Column(name="vigencia_fin", nullable=false) java.time.LocalDate vigenciaFin;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_grupo", referencedColumnName="id_grupo", insertable=false, updatable=false)
    Grupo grupo;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_docente", referencedColumnName="id_docente", insertable=false, updatable=false)
    Docente docente;
    public AsignacionDocente() {}

 
    public Integer getIdAsignacion() { return idAsignacion; }
    public void setIdAsignacion(Integer idAsignacion) { this.idAsignacion = idAsignacion; }
    public Integer getIdGrupo() { return idGrupo; }
    public void setIdGrupo(Integer idGrupo) { this.idGrupo = idGrupo; }
    public String getIdDocente() { return idDocente; }
    public void setIdDocente(String idDocente) { this.idDocente = idDocente; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public java.time.LocalDate getVigenciaInicio() { return vigenciaInicio; }
    public void setVigenciaInicio(java.time.LocalDate vigenciaInicio) { this.vigenciaInicio = vigenciaInicio; }
    public java.time.LocalDate getVigenciaFin() { return vigenciaFin; }
    public void setVigenciaFin(java.time.LocalDate vigenciaFin) { this.vigenciaFin = vigenciaFin; }
    public Grupo getGrupo() { return grupo; }
    public void setGrupo(Grupo grupo) { this.grupo = grupo; }
    public Docente getDocente() { return docente; }
    public void setDocente(Docente docente) { this.docente = docente; }
}

