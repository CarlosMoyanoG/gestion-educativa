package ec.edu.ups.gestioneducativa.ofertaacademica.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Nivel;

@Entity
@Table(name="asignatura")
public class Asignatura {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_asignatura", nullable=false) Integer idAsignatura;
    @Column(name="id_nivel", nullable=false) Integer idNivel;
    @Column(name="codigo", nullable=false, unique=true, length=15) String codigo;
    @Column(name="nombre", nullable=false, length=100) String nombre;
    @Column(name="carga_horaria", nullable=false) Integer cargaHoraria;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_nivel", referencedColumnName="id_nivel", insertable=false, updatable=false)
    Nivel nivel;
    public Asignatura() {}

 
    public Integer getIdAsignatura() { return idAsignatura; }
    public void setIdAsignatura(Integer idAsignatura) { this.idAsignatura = idAsignatura; }
    public Integer getIdNivel() { return idNivel; }
    public void setIdNivel(Integer idNivel) { this.idNivel = idNivel; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Integer getCargaHoraria() { return cargaHoraria; }
    public void setCargaHoraria(Integer cargaHoraria) { this.cargaHoraria = cargaHoraria; }
    public Nivel getNivel() { return nivel; }
    public void setNivel(Nivel nivel) { this.nivel = nivel; }
}

