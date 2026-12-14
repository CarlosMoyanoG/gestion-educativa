package ec.edu.ups.gestioneducativa.api.model;

import jakarta.persistence.*;

@Entity
@Table(name="consumidor_api")
public class ConsumidorApi {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_consumidor", nullable=false) Integer idConsumidor;
    @Column(name="identificador", nullable=false, unique=true, length=40) String identificador;
    @Column(name="nombre", nullable=false, length=100) String nombre;
    @Column(name="activo", nullable=false) Boolean activo = true;
    @Column(name="permite_consulta_academica", nullable=false) Boolean permiteConsultaAcademica = false;
    @Column(name="hash_credencial", nullable=false, length=255) String hashCredencial;
    public ConsumidorApi() {}

 
    public Integer getIdConsumidor() { return idConsumidor; }
    public void setIdConsumidor(Integer idConsumidor) { this.idConsumidor = idConsumidor; }
    public String getIdentificador() { return identificador; }
    public void setIdentificador(String identificador) { this.identificador = identificador; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
    public Boolean getPermiteConsultaAcademica() { return permiteConsultaAcademica; }
    public void setPermiteConsultaAcademica(Boolean permiteConsultaAcademica) { this.permiteConsultaAcademica = permiteConsultaAcademica; }
    public String getHashCredencial() { return hashCredencial; }
    public void setHashCredencial(String hashCredencial) { this.hashCredencial = hashCredencial; }
}

