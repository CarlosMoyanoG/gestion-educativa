package ec.edu.ups.gestioneducativa.matricula.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.matricula.model.Matricula;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;

@Entity
@Table(name="detalle_matricula")
public class DetalleMatricula {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_detalle", nullable=false) Integer idDetalle;
    @Column(name="id_matricula", nullable=false) Integer idMatricula;
    @Column(name="id_estudiante", nullable=false, length=20) String idEstudiante;
    @Column(name="id_periodo", nullable=false) Integer idPeriodo;
    @Column(name="id_grupo", nullable=false) Integer idGrupo;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumns({@JoinColumn(name="id_matricula", referencedColumnName="id_matricula", insertable=false, updatable=false), @JoinColumn(name="id_estudiante", referencedColumnName="id_estudiante", insertable=false, updatable=false), @JoinColumn(name="id_periodo", referencedColumnName="id_periodo", insertable=false, updatable=false)})
    Matricula matricula;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumns({@JoinColumn(name="id_grupo", referencedColumnName="id_grupo", insertable=false, updatable=false), @JoinColumn(name="id_periodo", referencedColumnName="id_periodo", insertable=false, updatable=false)})
    Grupo grupo;
    public DetalleMatricula() {}

 
    public Integer getIdDetalle() { return idDetalle; }
    public void setIdDetalle(Integer idDetalle) { this.idDetalle = idDetalle; }
    public Integer getIdMatricula() { return idMatricula; }
    public void setIdMatricula(Integer idMatricula) { this.idMatricula = idMatricula; }
    public String getIdEstudiante() { return idEstudiante; }
    public void setIdEstudiante(String idEstudiante) { this.idEstudiante = idEstudiante; }
    public Integer getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(Integer idPeriodo) { this.idPeriodo = idPeriodo; }
    public Integer getIdGrupo() { return idGrupo; }
    public void setIdGrupo(Integer idGrupo) { this.idGrupo = idGrupo; }
    public Matricula getMatricula() { return matricula; }
    public void setMatricula(Matricula matricula) { this.matricula = matricula; }
    public Grupo getGrupo() { return grupo; }
    public void setGrupo(Grupo grupo) { this.grupo = grupo; }
}

