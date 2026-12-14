package ec.edu.ups.gestioneducativa.api.model;

import jakarta.persistence.*;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import ec.edu.ups.gestioneducativa.api.model.ConsumidorApi;
import java.time.OffsetDateTime;

@Entity
@Table(name="registro_consulta_api")
public class RegistroConsultaApi {
    @Id  @GeneratedValue(strategy=GenerationType.IDENTITY)@Column(name="id_consulta", nullable=false) Long idConsulta;
    @Column(name="id_consumidor", nullable=true) Integer idConsumidor;
    @Column(name="id_solicitud", nullable=false, unique=true, length=40) String idSolicitud;
    @Column(name="fecha_hora", nullable=false, columnDefinition="timestamp with time zone") java.time.OffsetDateTime fechaHora = java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC);
    @Column(name="codigo_respuesta", nullable=false) Short codigoRespuesta;
    @ManyToOne(fetch=FetchType.LAZY, optional=true)
    @JoinColumn(name="id_consumidor", referencedColumnName="id_consumidor", insertable=false, updatable=false)
    ConsumidorApi consumidorApi;
    public RegistroConsultaApi() {}

 
    public Long getIdConsulta() { return idConsulta; }
    public void setIdConsulta(Long idConsulta) { this.idConsulta = idConsulta; }
    public Integer getIdConsumidor() { return idConsumidor; }
    public void setIdConsumidor(Integer idConsumidor) { this.idConsumidor = idConsumidor; }
    public String getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(String idSolicitud) { this.idSolicitud = idSolicitud; }
    public java.time.OffsetDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(java.time.OffsetDateTime fechaHora) { this.fechaHora = fechaHora; }
    public Short getCodigoRespuesta() { return codigoRespuesta; }
    public void setCodigoRespuesta(Short codigoRespuesta) { this.codigoRespuesta = codigoRespuesta; }
    public ConsumidorApi getConsumidorApi() { return consumidorApi; }
    public void setConsumidorApi(ConsumidorApi consumidorApi) { this.consumidorApi = consumidorApi; }
}

