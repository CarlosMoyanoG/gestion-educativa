package ec.edu.ups.gestioneducativa.tesoreria.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.tesoreria.model.Comprobante;
import ec.edu.ups.gestioneducativa.tesoreria.model.Rubro;
import java.math.BigDecimal;

@Entity
@Table(name="linea_comprobante")
public class LineaComprobante {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_linea", nullable=false) Integer idLinea;
    @Column(name="id_comprobante", nullable=false) Integer idComprobante;
    @Column(name="id_rubro", nullable=true) Integer idRubro;
    @Column(name="concepto", nullable=false, length=120) String concepto;
    @Column(name="valor", nullable=false, columnDefinition="numeric(10,2)") java.math.BigDecimal valor;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_comprobante", referencedColumnName="id_comprobante", insertable=false, updatable=false)
    Comprobante comprobante;
    @ManyToOne(fetch=FetchType.LAZY, optional=true)
    @JoinColumn(name="id_rubro", referencedColumnName="id_rubro", insertable=false, updatable=false)
    Rubro rubro;
    public LineaComprobante() {}

 
    public Integer getIdLinea() { return idLinea; }
    public void setIdLinea(Integer idLinea) { this.idLinea = idLinea; }
    public Integer getIdComprobante() { return idComprobante; }
    public void setIdComprobante(Integer idComprobante) { this.idComprobante = idComprobante; }
    public Integer getIdRubro() { return idRubro; }
    public void setIdRubro(Integer idRubro) { this.idRubro = idRubro; }
    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }
    public java.math.BigDecimal getValor() { return valor; }
    public void setValor(java.math.BigDecimal valor) { this.valor = valor; }
    public Comprobante getComprobante() { return comprobante; }
    public void setComprobante(Comprobante comprobante) { this.comprobante = comprobante; }
    public Rubro getRubro() { return rubro; }
    public void setRubro(Rubro rubro) { this.rubro = rubro; }
}

