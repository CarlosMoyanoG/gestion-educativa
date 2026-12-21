package ec.edu.ups.gestioneducativa.seguridad.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.seguridad.model.Perfil;

@Entity
@Table(name="usuario")
public class Usuario {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_usuario", nullable=false) Integer idUsuario;
    @Column(name="id_perfil", nullable=false) Integer idPerfil;
    @Column(name="identificador", nullable=false, unique=true, length=40) String identificador;
    @Column(name="nombre", nullable=false, length=120) String nombre;
    @Column(name="correo", nullable=false, unique=true, length=120) String correo;
    @Column(name="activo", nullable=false) Boolean activo = true;
    @Column(name="hash_contrasena", nullable=false, length=255) String hashContrasena;
    @Column(name = "id_estudiante", length = 20) String idEstudiante;
    @Column(name = "id_docente", length = 20) String idDocente;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_perfil", referencedColumnName="id_perfil", insertable=false, updatable=false)
    Perfil perfil;
    public Usuario() {}

 
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public Integer getIdPerfil() { return idPerfil; }
    public void setIdPerfil(Integer idPerfil) { this.idPerfil = idPerfil; }
    public String getIdentificador() { return identificador; }
    public void setIdentificador(String identificador) { this.identificador = identificador; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
    public String getHashContrasena() { return hashContrasena; }
    public void setHashContrasena(String hashContrasena) { this.hashContrasena = hashContrasena; }
    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }
    public String getIdEstudiante() {return idEstudiante;}
    public void setIdEstudiante(String idEstudiante) {this.idEstudiante = idEstudiante;}
    public String getIdDocente() {return idDocente;}
    public void setIdDocente(String idDocente) {this.idDocente = idDocente;}
}

