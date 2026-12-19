package ec.edu.ups.gestioneducativa.reportes.service;
import java.nio.charset.StandardCharsets;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
class DocumentoPdfTest {
    @Test void paginaYEscapaTexto() {
        var datos=IntStream.range(0,85).mapToObj(i->"Asignatura (Matemática) \\ "+i).toList();
        String pdf=new String(new DocumentoPdf().generar("Récord","Período 1",datos),StandardCharsets.ISO_8859_1);
        assertThat(pdf).startsWith("%PDF-1.4").contains("/Count 3","Pagina 3 de 3","\\(Matem","\\341");
        int inicio=pdf.lastIndexOf("startxref\n")+"startxref\n".length();
        int fin=pdf.indexOf('\n',inicio);
        int offset=Integer.parseInt(pdf.substring(inicio,fin));
        assertThat(pdf.substring(offset)).startsWith("xref\n");
    }
}
