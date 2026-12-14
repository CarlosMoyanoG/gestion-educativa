package ec.edu.ups.gestioneducativa.contabilidad.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.contabilidad.model.Asiento;
import ec.edu.ups.gestioneducativa.tesoreria.model.CuentaContable;
import java.math.BigDecimal;

@Entity
@Table(name="linea_asiento")
public class LineaAsiento {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_linea", nullable=false) Integer idLinea;
    @Column(name="id_asiento", nullable=false) Integer idAsiento;
    @Column(name="id_cuenta", nullable=false) Integer idCuenta;
    @Column(name="debito", nullable=false, columnDefinition="numeric(10,2)") java.math.BigDecimal debito;
    @Column(name="credito", nullable=false, columnDefinition="numeric(10,2)") java.math.BigDecimal credito;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_asiento", referencedColumnName="id_asiento", insertable=false, updatable=false)
    Asiento asiento;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_cuenta", referencedColumnName="id_cuenta", insertable=false, updatable=false)
    CuentaContable cuentaContable;
    public LineaAsiento() {}

 
    public Integer getIdLinea() { return idLinea; }
    public void setIdLinea(Integer idLinea) { this.idLinea = idLinea; }
    public Integer getIdAsiento() { return idAsiento; }
    public void setIdAsiento(Integer idAsiento) { this.idAsiento = idAsiento; }
    public Integer getIdCuenta() { return idCuenta; }
    public void setIdCuenta(Integer idCuenta) { this.idCuenta = idCuenta; }
    public java.math.BigDecimal getDebito() { return debito; }
    public void setDebito(java.math.BigDecimal debito) { this.debito = debito; }
    public java.math.BigDecimal getCredito() { return credito; }
    public void setCredito(java.math.BigDecimal credito) { this.credito = credito; }
    public Asiento getAsiento() { return asiento; }
    public void setAsiento(Asiento asiento) { this.asiento = asiento; }
    public CuentaContable getCuentaContable() { return cuentaContable; }
    public void setCuentaContable(CuentaContable cuentaContable) { this.cuentaContable = cuentaContable; }
}

