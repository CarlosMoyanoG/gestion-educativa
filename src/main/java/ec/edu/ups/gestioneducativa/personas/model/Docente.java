package ec.edu.ups.gestioneducativa.personas.model;

import jakarta.persistence.*;

@Entity
@Table(name="docente")
public class Docente {
    @Id @Column(name="id_docente", nullable=false, length=20) String idDocente;
    @Column(name="nombres", nullable=false, length=80) String nombres;
    @Column(name="apellidos", nullable=false, length=80) String apellidos;
    @Column(name="correo", nullable=false, length=120) String correo;
    @Column(name="estado", nullable=false, length=10) String estado;
    @Column(name="area_academica", nullable=false, length=80) String areaAcademica;
    @Column(name="cedula", nullable=true, unique=true, length=10) String cedula;
    public Docente() {}

 
    public String getIdDocente() { return idDocente; }
    public void setIdDocente(String idDocente) { this.idDocente = idDocente; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getAreaAcademica() { return areaAcademica; }
    public void setAreaAcademica(String areaAcademica) { this.areaAcademica = areaAcademica; }
    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }
}

