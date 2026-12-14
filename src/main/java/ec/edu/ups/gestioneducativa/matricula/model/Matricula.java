package ec.edu.ups.gestioneducativa.matricula.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import ec.edu.ups.gestioneducativa.seguridad.model.Usuario;
import java.time.LocalDate;

@Entity
@Table(name="matricula")
public class Matricula {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_matricula", nullable=false) Integer idMatricula;
    @Column(name="numero", nullable=false, unique=true, length=20) String numero;
    @Column(name="id_estudiante", nullable=false, length=20) String idEstudiante;
    @Column(name="id_periodo", nullable=false) Integer idPeriodo;
    @Column(name="id_usuario", nullable=false) Integer idUsuario;
    @Column(name="fecha", nullable=false) java.time.LocalDate fecha;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_estudiante", referencedColumnName="id_estudiante", insertable=false, updatable=false)
    Estudiante estudiante;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_periodo", referencedColumnName="id_periodo", insertable=false, updatable=false)
    PeriodoLectivo periodoLectivo;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_usuario", referencedColumnName="id_usuario", insertable=false, updatable=false)
    Usuario usuario;
    public Matricula() {}

 
    public Integer getIdMatricula() { return idMatricula; }
    public void setIdMatricula(Integer idMatricula) { this.idMatricula = idMatricula; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getIdEstudiante() { return idEstudiante; }
    public void setIdEstudiante(String idEstudiante) { this.idEstudiante = idEstudiante; }
    public Integer getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(Integer idPeriodo) { this.idPeriodo = idPeriodo; }
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public java.time.LocalDate getFecha() { return fecha; }
    public void setFecha(java.time.LocalDate fecha) { this.fecha = fecha; }
    public Estudiante getEstudiante() { return estudiante; }
    public void setEstudiante(Estudiante estudiante) { this.estudiante = estudiante; }
    public PeriodoLectivo getPeriodoLectivo() { return periodoLectivo; }
    public void setPeriodoLectivo(PeriodoLectivo periodoLectivo) { this.periodoLectivo = periodoLectivo; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}

