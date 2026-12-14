package ec.edu.ups.gestioneducativa.contabilidad.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.contabilidad.model.TransaccionCaja;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name="asiento")
public class Asiento {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_asiento", nullable=false) Integer idAsiento;
    @Column(name="numero", nullable=false, unique=true, length=20) String numero;
    @Column(name="id_transaccion", nullable=false, unique=true) java.util.UUID idTransaccion;
    @Column(name="fecha", nullable=false, columnDefinition="timestamp with time zone") java.time.OffsetDateTime fecha = java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC);
    @Column(name="referencia", nullable=false, length=120) String referencia;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_transaccion", referencedColumnName="id_transaccion", insertable=false, updatable=false)
    TransaccionCaja transaccionCaja;
    public Asiento() {}

 
    public Integer getIdAsiento() { return idAsiento; }
    public void setIdAsiento(Integer idAsiento) { this.idAsiento = idAsiento; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public java.util.UUID getIdTransaccion() { return idTransaccion; }
    public void setIdTransaccion(java.util.UUID idTransaccion) { this.idTransaccion = idTransaccion; }
    public java.time.OffsetDateTime getFecha() { return fecha; }
    public void setFecha(java.time.OffsetDateTime fecha) { this.fecha = fecha; }
    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }
    public TransaccionCaja getTransaccionCaja() { return transaccionCaja; }
    public void setTransaccionCaja(TransaccionCaja transaccionCaja) { this.transaccionCaja = transaccionCaja; }
}

