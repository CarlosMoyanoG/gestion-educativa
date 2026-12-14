package ec.edu.ups.gestioneducativa.personas.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="estudiante")
public class Estudiante {
    @Id @Column(name="id_estudiante", nullable=false, length=20) String idEstudiante;
    @Column(name="nombres", nullable=false, length=80) String nombres;
    @Column(name="apellidos", nullable=false, length=80) String apellidos;
    @Column(name="fecha_nacimiento", nullable=false) java.time.LocalDate fechaNacimiento;
    @Column(name="correo", nullable=true, length=120) String correo;
    @Column(name="telefono", nullable=true, length=20) String telefono;
    @Column(name="cedula", nullable=true, unique=true, length=10) String cedula;
    @Column(name="tipo_documento", nullable=true, length=15) String tipoDocumento;
    @Column(name="numero_documento", nullable=true, length=30) String numeroDocumento;
    public Estudiante() {}

 
    public String getIdEstudiante() { return idEstudiante; }
    public void setIdEstudiante(String idEstudiante) { this.idEstudiante = idEstudiante; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public java.time.LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(java.time.LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }
    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }
    public String getNumeroDocumento() { return numeroDocumento; }
    public void setNumeroDocumento(String numeroDocumento) { this.numeroDocumento = numeroDocumento; }
}

