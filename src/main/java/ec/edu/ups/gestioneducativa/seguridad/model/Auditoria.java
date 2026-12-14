package ec.edu.ups.gestioneducativa.seguridad.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.seguridad.model.Usuario;
import java.time.OffsetDateTime;

@Entity
@Table(name="auditoria")
public class Auditoria {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_auditoria", nullable=false) Long idAuditoria;
    @Column(name="id_usuario", nullable=true) Integer idUsuario;
    @Column(name="fecha", nullable=false, columnDefinition="timestamp with time zone") java.time.OffsetDateTime fecha = java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC);
    @Column(name="operacion", nullable=false, length=30) String operacion;
    @Column(name="entidad", nullable=false, length=60) String entidad;
    @Column(name="id_registro", nullable=false, length=80) String idRegistro;
    @ManyToOne(fetch=FetchType.LAZY, optional=true)
    @JoinColumn(name="id_usuario", referencedColumnName="id_usuario", insertable=false, updatable=false)
    Usuario usuario;
    public Auditoria() {}

 
    public Long getIdAuditoria() { return idAuditoria; }
    public void setIdAuditoria(Long idAuditoria) { this.idAuditoria = idAuditoria; }
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public java.time.OffsetDateTime getFecha() { return fecha; }
    public void setFecha(java.time.OffsetDateTime fecha) { this.fecha = fecha; }
    public String getOperacion() { return operacion; }
    public void setOperacion(String operacion) { this.operacion = operacion; }
    public String getEntidad() { return entidad; }
    public void setEntidad(String entidad) { this.entidad = entidad; }
    public String getIdRegistro() { return idRegistro; }
    public void setIdRegistro(String idRegistro) { this.idRegistro = idRegistro; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}

