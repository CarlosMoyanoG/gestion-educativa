package ec.edu.ups.gestioneducativa.calificaciones.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import ec.edu.ups.gestioneducativa.seguridad.model.Usuario;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name="configuracion_evaluacion")
public class ConfiguracionEvaluacion {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_configuracion", nullable=false) Integer idConfiguracion;
    @Column(name="id_grupo", nullable=false) Integer idGrupo;
    @Column(name="version", nullable=false) Integer version;
    @Column(name="escala_min", nullable=false, columnDefinition="numeric(5,2)") java.math.BigDecimal escalaMin;
    @Column(name="escala_max", nullable=false, columnDefinition="numeric(5,2)") java.math.BigDecimal escalaMax;
    @Column(name="id_usuario", nullable=false) Integer idUsuario;
    @Column(name="creada_en", nullable=false, columnDefinition="timestamp with time zone") java.time.OffsetDateTime creadaEn = java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC);
    @Column(name="activa", nullable=false) Boolean activa;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_grupo", referencedColumnName="id_grupo", insertable=false, updatable=false)
    Grupo grupo;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_usuario", referencedColumnName="id_usuario", insertable=false, updatable=false)
    Usuario usuario;
    public ConfiguracionEvaluacion() {}

 
    public Integer getIdConfiguracion() { return idConfiguracion; }
    public void setIdConfiguracion(Integer idConfiguracion) { this.idConfiguracion = idConfiguracion; }
    public Integer getIdGrupo() { return idGrupo; }
    public void setIdGrupo(Integer idGrupo) { this.idGrupo = idGrupo; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public java.math.BigDecimal getEscalaMin() { return escalaMin; }
    public void setEscalaMin(java.math.BigDecimal escalaMin) { this.escalaMin = escalaMin; }
    public java.math.BigDecimal getEscalaMax() { return escalaMax; }
    public void setEscalaMax(java.math.BigDecimal escalaMax) { this.escalaMax = escalaMax; }
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public java.time.OffsetDateTime getCreadaEn() { return creadaEn; }
    public void setCreadaEn(java.time.OffsetDateTime creadaEn) { this.creadaEn = creadaEn; }
    public Boolean getActiva() { return activa; }
    public void setActiva(Boolean activa) { this.activa = activa; }
    public Grupo getGrupo() { return grupo; }
    public void setGrupo(Grupo grupo) { this.grupo = grupo; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}

