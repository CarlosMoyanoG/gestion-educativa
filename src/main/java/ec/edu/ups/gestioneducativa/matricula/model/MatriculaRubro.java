package ec.edu.ups.gestioneducativa.matricula.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.matricula.model.Matricula;
import ec.edu.ups.gestioneducativa.tesoreria.model.Rubro;
import java.math.BigDecimal;

@Entity
@IdClass(MatriculaRubro.Key.class)
@Table(name="matricula_rubro")
public class MatriculaRubro {
    @Id @Column(name="id_matricula", nullable=false) Integer idMatricula;
    @Id @Column(name="id_rubro", nullable=false) Integer idRubro;
    @Column(name="id_periodo", nullable=false) Integer idPeriodo;
    @Column(name="importe_aplicado", nullable=false, columnDefinition="numeric(10,2)") java.math.BigDecimal importeAplicado;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_matricula", referencedColumnName="id_matricula", insertable=false, updatable=false)
    Matricula matricula;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_rubro", referencedColumnName="id_rubro", insertable=false, updatable=false)
    Rubro rubro;
    public MatriculaRubro() {}


    public static class Key implements java.io.Serializable {
        public Integer idMatricula;
        public Integer idRubro;
        public Key() {}
        public Key(Integer idMatricula, Integer idRubro) { this.idMatricula = idMatricula; this.idRubro = idRubro; }
        @Override public boolean equals(Object o) { return o instanceof Key k && java.util.Objects.equals(this.idMatricula,k.idMatricula) && java.util.Objects.equals(this.idRubro,k.idRubro); }
        @Override public int hashCode() { return java.util.Objects.hash(idMatricula, idRubro); }
    }
 
    public Integer getIdMatricula() { return idMatricula; }
    public void setIdMatricula(Integer idMatricula) { this.idMatricula = idMatricula; }
    public Integer getIdRubro() { return idRubro; }
    public void setIdRubro(Integer idRubro) { this.idRubro = idRubro; }
    public Integer getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(Integer idPeriodo) { this.idPeriodo = idPeriodo; }
    public java.math.BigDecimal getImporteAplicado() { return importeAplicado; }
    public void setImporteAplicado(java.math.BigDecimal importeAplicado) { this.importeAplicado = importeAplicado; }
    public Matricula getMatricula() { return matricula; }
    public void setMatricula(Matricula matricula) { this.matricula = matricula; }
    public Rubro getRubro() { return rubro; }
    public void setRubro(Rubro rubro) { this.rubro = rubro; }
}

