package ec.edu.ups.gestioneducativa.configuracion.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="periodo_lectivo")
public class PeriodoLectivo {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_periodo", nullable=false) Integer idPeriodo;
    @Column(name="codigo", nullable=false, unique=true, length=15) String codigo;
    @Column(name="fecha_inicio", nullable=false) java.time.LocalDate fechaInicio;
    @Column(name="fecha_fin", nullable=false) java.time.LocalDate fechaFin;
    @Column(name="estado", nullable=false, length=10) String estado;
    public PeriodoLectivo() {}

 
    public Integer getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(Integer idPeriodo) { this.idPeriodo = idPeriodo; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public java.time.LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(java.time.LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public java.time.LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(java.time.LocalDate fechaFin) { this.fechaFin = fechaFin; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}

