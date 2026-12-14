package ec.edu.ups.gestioneducativa.contabilidad.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.seguridad.model.Usuario;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name="transaccion_caja")
public class TransaccionCaja {
    @Id @Column(name="id_transaccion", nullable=false) java.util.UUID idTransaccion;
    @Column(name="id_usuario", nullable=false) Integer idUsuario;
    @Column(name="fecha", nullable=false, columnDefinition="timestamp with time zone") java.time.OffsetDateTime fecha = java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC);
    @Column(name="tipo", nullable=false, length=10) String tipo;
    @Column(name="importe", nullable=false, columnDefinition="numeric(10,2)") java.math.BigDecimal importe;
    @Column(name="concepto", nullable=false, length=120) String concepto;
    @Column(name="respaldo", nullable=false, length=255) String respaldo;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_usuario", referencedColumnName="id_usuario", insertable=false, updatable=false)
    Usuario usuario;
    public TransaccionCaja() {}

 
    public java.util.UUID getIdTransaccion() { return idTransaccion; }
    public void setIdTransaccion(java.util.UUID idTransaccion) { this.idTransaccion = idTransaccion; }
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public java.time.OffsetDateTime getFecha() { return fecha; }
    public void setFecha(java.time.OffsetDateTime fecha) { this.fecha = fecha; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public java.math.BigDecimal getImporte() { return importe; }
    public void setImporte(java.math.BigDecimal importe) { this.importe = importe; }
    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }
    public String getRespaldo() { return respaldo; }
    public void setRespaldo(String respaldo) { this.respaldo = respaldo; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}

