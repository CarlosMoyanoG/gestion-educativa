package ec.edu.ups.gestioneducativa.common.contract;
import java.math.BigDecimal;
public record NotaPublicadaRef(String asignaturaCodigo, String asignatura, String grupo,
                               EstadoNotaConsulta estado, BigDecimal valor) {
 public NotaPublicadaRef {
  if (estado != EstadoNotaConsulta.publicada || valor == null)
   throw new IllegalArgumentException("El contrato de notas publicadas solo acepta valores publicados");
 }
}
