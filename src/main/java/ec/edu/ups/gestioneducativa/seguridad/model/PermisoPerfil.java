package ec.edu.ups.gestioneducativa.seguridad.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.seguridad.model.Perfil;

@Entity
@IdClass(PermisoPerfil.Key.class)
@Table(name="permiso_perfil")
public class PermisoPerfil {
    @Id @Column(name="id_perfil", nullable=false) Integer idPerfil;
    @Id @Column(name="modulo", nullable=false, length=50) String modulo;
    @Column(name="leer", nullable=false) Boolean leer = false;
    @Column(name="crear", nullable=false) Boolean crear = false;
    @Column(name="editar", nullable=false) Boolean editar = false;
    @Column(name="aprobar", nullable=false) Boolean aprobar = false;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_perfil", referencedColumnName="id_perfil", insertable=false, updatable=false)
    Perfil perfil;
    public PermisoPerfil() {}


    public static class Key implements java.io.Serializable {
        public Integer idPerfil;
        public String modulo;
        public Key() {}
        public Key(Integer idPerfil, String modulo) { this.idPerfil = idPerfil; this.modulo = modulo; }
        @Override public boolean equals(Object o) { return o instanceof Key k && java.util.Objects.equals(this.idPerfil,k.idPerfil) && java.util.Objects.equals(this.modulo,k.modulo); }
        @Override public int hashCode() { return java.util.Objects.hash(idPerfil, modulo); }
    }
 
    public Integer getIdPerfil() { return idPerfil; }
    public void setIdPerfil(Integer idPerfil) { this.idPerfil = idPerfil; }
    public String getModulo() { return modulo; }
    public void setModulo(String modulo) { this.modulo = modulo; }
    public Boolean getLeer() { return leer; }
    public void setLeer(Boolean leer) { this.leer = leer; }
    public Boolean getCrear() { return crear; }
    public void setCrear(Boolean crear) { this.crear = crear; }
    public Boolean getEditar() { return editar; }
    public void setEditar(Boolean editar) { this.editar = editar; }
    public Boolean getAprobar() { return aprobar; }
    public void setAprobar(Boolean aprobar) { this.aprobar = aprobar; }
    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }
}

