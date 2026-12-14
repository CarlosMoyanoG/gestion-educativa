package ec.edu.ups.gestioneducativa.seguridad.model;

import jakarta.persistence.*;

@Entity
@Table(name="perfil")
public class Perfil {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_perfil", nullable=false) Integer idPerfil;
    @Column(name="nombre", nullable=false, unique=true, length=40) String nombre;
    public Perfil() {}

    public Perfil(String nombre) { this.nombre = nombre; }
 
    public Integer getIdPerfil() { return idPerfil; }
    public void setIdPerfil(Integer idPerfil) { this.idPerfil = idPerfil; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}

