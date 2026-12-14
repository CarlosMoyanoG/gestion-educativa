package ec.edu.ups.gestioneducativa.ofertaacademica.model;

import jakarta.persistence.*;

@Entity
@Table(name="espacio")
public class Espacio {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_espacio", nullable=false) Integer idEspacio;
    @Column(name="codigo", nullable=false, unique=true, length=15) String codigo;
    @Column(name="capacidad", nullable=false) Integer capacidad;
    @Column(name="activo", nullable=false) Boolean activo = true;
    public Espacio() {}

 
    public Integer getIdEspacio() { return idEspacio; }
    public void setIdEspacio(Integer idEspacio) { this.idEspacio = idEspacio; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public Integer getCapacidad() { return capacidad; }
    public void setCapacidad(Integer capacidad) { this.capacidad = capacidad; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}

