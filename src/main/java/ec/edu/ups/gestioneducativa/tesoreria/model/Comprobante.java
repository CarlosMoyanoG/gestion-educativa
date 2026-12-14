package ec.edu.ups.gestioneducativa.tesoreria.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.contabilidad.model.TransaccionCaja;
import ec.edu.ups.gestioneducativa.personas.model.Estudiante;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name="comprobante")
public class Comprobante {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_comprobante", nullable=false) Integer idComprobante;
    @Column(name="numero", nullable=false, unique=true, length=20) String numero;
    @Column(name="id_transaccion", nullable=false, unique=true) java.util.UUID idTransaccion;
    @Column(name="id_estudiante", nullable=true, length=20) String idEstudiante;
    @Column(name="adquirente", nullable=false, length=120) String adquirente;
    @Column(name="fecha", nullable=false, columnDefinition="timestamp with time zone") java.time.OffsetDateTime fecha = java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC);
    @Column(name="total", nullable=false, columnDefinition="numeric(10,2)") java.math.BigDecimal total;
    @Column(name="estado", nullable=false, length=10) String estado;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_transaccion", referencedColumnName="id_transaccion", insertable=false, updatable=false)
    TransaccionCaja transaccionCaja;
    @ManyToOne(fetch=FetchType.LAZY, optional=true)
    @JoinColumn(name="id_estudiante", referencedColumnName="id_estudiante", insertable=false, updatable=false)
    Estudiante estudiante;
    public Comprobante() {}

 
    public Integer getIdComprobante() { return idComprobante; }
    public void setIdComprobante(Integer idComprobante) { this.idComprobante = idComprobante; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public java.util.UUID getIdTransaccion() { return idTransaccion; }
    public void setIdTransaccion(java.util.UUID idTransaccion) { this.idTransaccion = idTransaccion; }
    public String getIdEstudiante() { return idEstudiante; }
    public void setIdEstudiante(String idEstudiante) { this.idEstudiante = idEstudiante; }
    public String getAdquirente() { return adquirente; }
    public void setAdquirente(String adquirente) { this.adquirente = adquirente; }
    public java.time.OffsetDateTime getFecha() { return fecha; }
    public void setFecha(java.time.OffsetDateTime fecha) { this.fecha = fecha; }
    public java.math.BigDecimal getTotal() { return total; }
    public void setTotal(java.math.BigDecimal total) { this.total = total; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public TransaccionCaja getTransaccionCaja() { return transaccionCaja; }
    public void setTransaccionCaja(TransaccionCaja transaccionCaja) { this.transaccionCaja = transaccionCaja; }
    public Estudiante getEstudiante() { return estudiante; }
    public void setEstudiante(Estudiante estudiante) { this.estudiante = estudiante; }
}

