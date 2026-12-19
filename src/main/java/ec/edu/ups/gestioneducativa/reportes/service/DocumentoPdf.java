package ec.edu.ups.gestioneducativa.reportes.service;
import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;
import org.springframework.stereotype.Component;
/** Genera documentos de texto con fuentes estándar y paginación. */
@Component
public class DocumentoPdf {
    private static final Charset WIN=Charset.forName("windows-1252");
    private static final int[] ANCHOS={
        278,278,355,556,556,889,667,191,333,333,389,584,278,333,278,278,
        556,556,556,556,556,556,556,556,556,556,278,278,584,584,584,556,
        1015,667,667,722,722,667,611,778,722,278,500,667,556,833,722,778,
        667,778,722,667,611,722,667,944,667,667,611,278,278,278,469,556,
        333,556,556,500,556,556,278,556,556,222,222,500,222,833,556,556,
        556,556,333,500,278,556,500,722,500,500,500,334,260,334,584
    };
    public byte[] generar(String titulo,String filtros,List<String> contenido) {
        List<String> lineas=new ArrayList<>();
        agregarLineas(lineas,"Filtros: "+filtros);
        lineas.add("");
        for(String texto:contenido) agregarLineas(lineas,texto);
        int paginas=Math.max(1,(lineas.size()+39)/40);
        List<byte[]> objetos=new ArrayList<>();
        objetos.add(bytes("<< /Type /Catalog /Pages 2 0 R >>"));
        StringBuilder kids=new StringBuilder();
        for(int i=0;i<paginas;i++) kids.append(4+i*2).append(" 0 R ");
        objetos.add(bytes("<< /Type /Pages /Count "+paginas+" /Kids [ "+kids+"] >>"));
        objetos.add(bytes("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>"));
        for(int i=0;i<paginas;i++) {
            int streamId=5+i*2;
            objetos.add(bytes("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 3 0 R >> >> /Contents "+streamId+" 0 R >>"));
            StringBuilder s=new StringBuilder("BT /F1 14 Tf 40 800 Td (").append(esc(titulo)).append(") Tj /F1 9 Tf 0 -28 Td 14 TL ");
            for(int j=i*40;j<Math.min((i+1)*40,lineas.size());j++) s.append("(").append(esc(lineas.get(j))).append(") Tj T* ");
            s.append("ET BT /F1 9 Tf 40 28 Td (").append(esc("Página ")).append(i+1).append(" de ").append(paginas).append(") Tj ET");
            byte[] contenidoPagina=bytes(s.toString());
            ByteArrayOutputStream o=new ByteArrayOutputStream();
            o.writeBytes(bytes("<< /Length "+contenidoPagina.length+" >>\nstream\n")); o.writeBytes(contenidoPagina); o.writeBytes(bytes("\nendstream"));
            objetos.add(o.toByteArray());
        }
        ByteArrayOutputStream out=new ByteArrayOutputStream(); out.writeBytes(bytes("%PDF-1.4\n"));
        List<Integer> offsets=new ArrayList<>(); offsets.add(0);
        for(int i=0;i<objetos.size();i++) {
            offsets.add(out.size()); out.writeBytes(bytes((i+1)+" 0 obj\n")); out.writeBytes(objetos.get(i)); out.writeBytes(bytes("\nendobj\n"));
        }
        int xref=out.size(); out.writeBytes(bytes("xref\n0 "+offsets.size()+"\n0000000000 65535 f \n"));
        for(int i=1;i<offsets.size();i++) out.writeBytes(bytes(String.format(Locale.ROOT,"%010d 00000 n \n",offsets.get(i))));
        out.writeBytes(bytes("trailer\n<< /Size "+offsets.size()+" /Root 1 0 R >>\nstartxref\n"+xref+"\n%%EOF\n")); return out.toByteArray();
    }
    private void agregarLineas(List<String> lineas,String texto) {
        String pendiente=texto.replace('\r',' ').replace('\n',' ');
        while(!pendiente.isEmpty()) {
            int ancho=0, limite=0, espacio=-1;
            while(limite<pendiente.length()) {
                int siguiente=anchoCaracter(pendiente.charAt(limite));
                if((ancho+siguiente)*9>510000) break;
                ancho+=siguiente;
                if(pendiente.charAt(limite)==' ') espacio=limite;
                limite++;
            }
            if(limite==pendiente.length()) { lineas.add(pendiente); return; }
            int corte=espacio>0?espacio:limite;
            lineas.add(pendiente.substring(0,corte));
            pendiente=pendiente.substring(corte).stripLeading();
        }
        if(texto.isEmpty()) lineas.add("");
    }
    private int anchoCaracter(char c) {
        if(c>=32 && c<=126) return ANCHOS[c-32];
        String normal=Normalizer.normalize(String.valueOf(c),Normalizer.Form.NFD);
        char base=normal.charAt(0);
        return base>=32 && base<=126?ANCHOS[base-32]:1050;
    }
    private byte[] bytes(String s) { return s.getBytes(StandardCharsets.ISO_8859_1); }
    private String esc(String s) {
        StringBuilder b=new StringBuilder();
        for(byte raw:s.getBytes(WIN)) {
            int c=raw&255;
            if(c<32 || c>=127) b.append(String.format(Locale.ROOT,"\\%03o",c));
            else { if(c=='(' || c==')' || c=='\\') b.append('\\'); b.append((char)c); }
        }
        return b.toString();
    }
}
