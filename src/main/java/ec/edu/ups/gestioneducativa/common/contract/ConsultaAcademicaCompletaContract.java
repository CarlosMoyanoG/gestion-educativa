package ec.edu.ups.gestioneducativa.common.contract;

/** Owner: Carlos. Devuelve todas las matrículas/componentes; no revela notas no publicadas (RF-26, RN-04). */
public interface ConsultaAcademicaCompletaContract {
    ConsultaAcademicaCompletaRef consultar(String idEstudiante, Integer idPeriodo, String idSolicitud);
}
