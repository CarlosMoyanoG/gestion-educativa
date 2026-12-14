package ec.edu.ups.gestioneducativa.calificaciones.model;
public enum EstadoCalificacion { NO_REGISTRADA("no_registrada"), REGISTRADA_NO_PUBLICADA("registrada_no_publicada"), PUBLICADA("publicada"); private final String valor; EstadoCalificacion(String valor){this.valor=valor;} public String getValor(){return valor;} }
