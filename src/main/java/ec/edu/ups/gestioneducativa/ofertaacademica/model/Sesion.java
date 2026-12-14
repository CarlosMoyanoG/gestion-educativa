package ec.edu.ups.gestioneducativa.ofertaacademica.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Espacio;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name="sesion")
public class Sesion {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_sesion", nullable=false) Integer idSesion;
    @Column(name="id_grupo", nullable=false) Integer idGrupo;
    @Column(name="id_espacio", nullable=true) Integer idEspacio;
    @Column(name="dia_semana", nullable=false) Short diaSemana;
    @Column(name="fecha_inicio", nullable=false) java.time.LocalDate fechaInicio;
    @Column(name="fecha_fin", nullable=false) java.time.LocalDate fechaFin;
    @Column(name="hora_inicio", nullable=false) java.time.LocalTime horaInicio;
    @Column(name="hora_fin", nullable=false) java.time.LocalTime horaFin;
    @Column(name="presencial", nullable=false) Boolean presencial;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_grupo", referencedColumnName="id_grupo", insertable=false, updatable=false)
    Grupo grupo;
    @ManyToOne(fetch=FetchType.LAZY, optional=true)
    @JoinColumn(name="id_espacio", referencedColumnName="id_espacio", insertable=false, updatable=false)
    Espacio espacio;
    public Sesion() {}

 
    public Integer getIdSesion() { return idSesion; }
    public void setIdSesion(Integer idSesion) { this.idSesion = idSesion; }
    public Integer getIdGrupo() { return idGrupo; }
    public void setIdGrupo(Integer idGrupo) { this.idGrupo = idGrupo; }
    public Integer getIdEspacio() { return idEspacio; }
    public void setIdEspacio(Integer idEspacio) { this.idEspacio = idEspacio; }
    public Short getDiaSemana() { return diaSemana; }
    public void setDiaSemana(Short diaSemana) { this.diaSemana = diaSemana; }
    public java.time.LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(java.time.LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public java.time.LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(java.time.LocalDate fechaFin) { this.fechaFin = fechaFin; }
    public java.time.LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(java.time.LocalTime horaInicio) { this.horaInicio = horaInicio; }
    public java.time.LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(java.time.LocalTime horaFin) { this.horaFin = horaFin; }
    public Boolean getPresencial() { return presencial; }
    public void setPresencial(Boolean presencial) { this.presencial = presencial; }
    public Grupo getGrupo() { return grupo; }
    public void setGrupo(Grupo grupo) { this.grupo = grupo; }
    public Espacio getEspacio() { return espacio; }
    public void setEspacio(Espacio espacio) { this.espacio = espacio; }
}

