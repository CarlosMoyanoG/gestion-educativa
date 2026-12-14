package ec.edu.ups.gestioneducativa.tesoreria.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo;
import ec.edu.ups.gestioneducativa.tesoreria.model.CuentaContable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name="rubro")
public class Rubro {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_rubro", nullable=false) Integer idRubro;
    @Column(name="id_periodo", nullable=false) Integer idPeriodo;
    @Column(name="id_cuenta", nullable=false) Integer idCuenta;
    @Column(name="codigo", nullable=false, length=15) String codigo;
    @Column(name="concepto", nullable=false, length=100) String concepto;
    @Column(name="importe", nullable=false, columnDefinition="numeric(10,2)") java.math.BigDecimal importe;
    @Column(name="vigencia_inicio", nullable=false) java.time.LocalDate vigenciaInicio;
    @Column(name="vigencia_fin", nullable=false) java.time.LocalDate vigenciaFin;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_periodo", referencedColumnName="id_periodo", insertable=false, updatable=false)
    PeriodoLectivo periodoLectivo;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_cuenta", referencedColumnName="id_cuenta", insertable=false, updatable=false)
    CuentaContable cuentaContable;
    public Rubro() {}

 
    public Integer getIdRubro() { return idRubro; }
    public void setIdRubro(Integer idRubro) { this.idRubro = idRubro; }
    public Integer getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(Integer idPeriodo) { this.idPeriodo = idPeriodo; }
    public Integer getIdCuenta() { return idCuenta; }
    public void setIdCuenta(Integer idCuenta) { this.idCuenta = idCuenta; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }
    public java.math.BigDecimal getImporte() { return importe; }
    public void setImporte(java.math.BigDecimal importe) { this.importe = importe; }
    public java.time.LocalDate getVigenciaInicio() { return vigenciaInicio; }
    public void setVigenciaInicio(java.time.LocalDate vigenciaInicio) { this.vigenciaInicio = vigenciaInicio; }
    public java.time.LocalDate getVigenciaFin() { return vigenciaFin; }
    public void setVigenciaFin(java.time.LocalDate vigenciaFin) { this.vigenciaFin = vigenciaFin; }
    public PeriodoLectivo getPeriodoLectivo() { return periodoLectivo; }
    public void setPeriodoLectivo(PeriodoLectivo periodoLectivo) { this.periodoLectivo = periodoLectivo; }
    public CuentaContable getCuentaContable() { return cuentaContable; }
    public void setCuentaContable(CuentaContable cuentaContable) { this.cuentaContable = cuentaContable; }
}

