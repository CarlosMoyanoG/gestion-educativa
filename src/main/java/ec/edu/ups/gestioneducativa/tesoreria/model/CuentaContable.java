package ec.edu.ups.gestioneducativa.tesoreria.model;

import jakarta.persistence.*;

@Entity
@Table(name="cuenta_contable")
public class CuentaContable {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_cuenta", nullable=false) Integer idCuenta;
    @Column(name="codigo", nullable=false, unique=true, length=20) String codigo;
    @Column(name="nombre", nullable=false, length=100) String nombre;
    @Column(name="activa", nullable=false) Boolean activa = true;
    public CuentaContable() {}

 
    public Integer getIdCuenta() { return idCuenta; }
    public void setIdCuenta(Integer idCuenta) { this.idCuenta = idCuenta; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Boolean getActiva() { return activa; }
    public void setActiva(Boolean activa) { this.activa = activa; }
}

