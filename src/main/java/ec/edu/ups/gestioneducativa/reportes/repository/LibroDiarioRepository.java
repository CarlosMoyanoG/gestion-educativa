package ec.edu.ups.gestioneducativa.reportes.repository;
import ec.edu.ups.gestioneducativa.reportes.dto.ReporteDto;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
@Repository
public class LibroDiarioRepository {
    private final JdbcTemplate jdbc;
    public LibroDiarioRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    private static final String BASE=" from asiento a join linea_asiento l on l.id_asiento=a.id_asiento join cuenta_contable c on c.id_cuenta=l.id_cuenta where a.fecha>=? and a.fecha<? ";
    public long contar(OffsetDateTime inicio,OffsetDateTime fin) {
        Long n=jdbc.queryForObject("select count(*)"+BASE,Long.class,inicio,fin); return n==null?0:n;
    }
    public List<ReporteDto.Asiento> consultar(OffsetDateTime inicio,OffsetDateTime fin,int tamano,long offset) {
        return jdbc.query("select a.numero,a.fecha,a.referencia,c.codigo,c.nombre,l.debito,l.credito"+BASE+
            " order by a.fecha,a.id_asiento,l.id_linea limit ? offset ?",
            (rs,n)->new ReporteDto.Asiento(rs.getString(1),rs.getObject(2,OffsetDateTime.class),rs.getString(3),rs.getString(4),rs.getString(5),rs.getBigDecimal(6),rs.getBigDecimal(7)),
            inicio,fin,tamano,offset);
    }
}
