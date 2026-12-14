package ec.edu.ups.gestioneducativa.configuracion.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.seguridad.model.Usuario;
import java.time.OffsetDateTime;

@Entity
@Table(name="parametro_sistema")
public class ParametroSistema {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_parametro", nullable=false) Integer idParametro;
    @Column(name="id_usuario", nullable=false) Integer idUsuario;
    @Column(name="ambito", nullable=false, length=40) String ambito;
    @Column(name="clave", nullable=false, length=60) String clave;
    @Column(name="valor", nullable=false) String valor;
    @Column(name="version", nullable=false) Integer version;
    @Column(name="fecha", nullable=false, columnDefinition="timestamp with time zone") java.time.OffsetDateTime fecha = java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC);
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_usuario", referencedColumnName="id_usuario", insertable=false, updatable=false)
    Usuario usuario;
    public ParametroSistema() {}

 
    public Integer getIdParametro() { return idParametro; }
    public void setIdParametro(Integer idParametro) { this.idParametro = idParametro; }
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public String getAmbito() { return ambito; }
    public void setAmbito(String ambito) { this.ambito = ambito; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getValor() { return valor; }
    public void setValor(String valor) { this.valor = valor; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public java.time.OffsetDateTime getFecha() { return fecha; }
    public void setFecha(java.time.OffsetDateTime fecha) { this.fecha = fecha; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}

