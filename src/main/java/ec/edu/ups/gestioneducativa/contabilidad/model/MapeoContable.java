package ec.edu.ups.gestioneducativa.contabilidad.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.tesoreria.model.CuentaContable;
import ec.edu.ups.gestioneducativa.tesoreria.model.CuentaContable;

@Entity
@Table(name="mapeo_contable")
public class MapeoContable {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_mapeo", nullable=false) Integer idMapeo;
    @Column(name="tipo", nullable=false, length=20) String tipo;
    @Column(name="concepto", nullable=false, length=60) String concepto;
    @Column(name="id_cuenta_debito", nullable=false) Integer idCuentaDebito;
    @Column(name="id_cuenta_credito", nullable=false) Integer idCuentaCredito;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_cuenta_debito", referencedColumnName="id_cuenta", insertable=false, updatable=false)
    CuentaContable cuentaContable;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_cuenta_credito", referencedColumnName="id_cuenta", insertable=false, updatable=false)
    CuentaContable cuentaContable2;
    public MapeoContable() {}

 
    public Integer getIdMapeo() { return idMapeo; }
    public void setIdMapeo(Integer idMapeo) { this.idMapeo = idMapeo; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }
    public Integer getIdCuentaDebito() { return idCuentaDebito; }
    public void setIdCuentaDebito(Integer idCuentaDebito) { this.idCuentaDebito = idCuentaDebito; }
    public Integer getIdCuentaCredito() { return idCuentaCredito; }
    public void setIdCuentaCredito(Integer idCuentaCredito) { this.idCuentaCredito = idCuentaCredito; }
    public CuentaContable getCuentaContable() { return cuentaContable; }
    public void setCuentaContable(CuentaContable cuentaContable) { this.cuentaContable = cuentaContable; }
    public CuentaContable getCuentaContable2() { return cuentaContable2; }
    public void setCuentaContable2(CuentaContable cuentaContable2) { this.cuentaContable2 = cuentaContable2; }
}

