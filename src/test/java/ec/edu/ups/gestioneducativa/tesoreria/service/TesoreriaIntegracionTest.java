package ec.edu.ups.gestioneducativa.tesoreria.service;
import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.tesoreria.dto.*;
import ec.edu.ups.gestioneducativa.reportes.service.ReporteService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TesoreriaIntegracionTest.AuditoriaPrueba.class)
@Transactional
class TesoreriaIntegracionTest {
    @TestConfiguration static class AuditoriaPrueba {
        @Bean @Primary AuditoriaContract auditoriaDePrueba(JdbcTemplate jdbc) {
            return (operacion,entidad,id)->jdbc.update("insert into auditoria(operacion,entidad,id_registro) values (?,?,?)",operacion,entidad,id);
        }
    }
    @Autowired CuentaService cuentas;
    @Autowired RubroService rubros;
    @Autowired EmisionComprobanteService emision;
    @Autowired ReporteService reportes;
    @Autowired JdbcTemplate jdbc;
    @LocalServerPort int puerto;

    @Test void openApiIncluyeRutasDeMateo() throws Exception {
        var cliente=java.net.http.HttpClient.newHttpClient();
        var solicitud=java.net.http.HttpRequest.newBuilder(java.net.URI.create("http://127.0.0.1:"+puerto+"/v3/api-docs")).GET().build();
        var respuesta=cliente.send(solicitud,java.net.http.HttpResponse.BodyHandlers.ofString());
        assertThat(respuesta.statusCode()).isEqualTo(200);
        assertThat(respuesta.body()).contains("/api/v1/rubros/{id}","/api/v1/certificados","/api/v1/reportes/libro-diario/pdf","/api/v1/reportes/record-academico","/api/v1/reportes/comprobantes");
        var rutas=new com.fasterxml.jackson.databind.ObjectMapper().readTree(respuesta.body()).path("paths");
        assertThat(rutas.path("/api/v1/reportes/comprobantes").path("get").path("responses").path("200").isMissingNode()).isFalse();
        assertThat(rutas.path("/api/v1/rubros/{id}").path("get").path("responses").path("200").isMissingNode()).isFalse();
        assertThat(rutas.path("/api/v1/certificados").path("post").path("responses").path("201").isMissingNode()).isFalse();
    }

    @Test void rubroRespetaVigenciaYCuentaActiva() {
        String sufijo=UUID.randomUUID().toString().substring(0,8);
        int periodo=jdbc.queryForObject("insert into periodo_lectivo(codigo,fecha_inicio,fecha_fin,estado) values (?,date '2026-01-01',date '2026-12-31','ACTIVO') returning id_periodo",Integer.class,"P-"+sufijo);
        var cuenta=cuentas.crear(new CuentaDto.Solicitud("C-"+sufijo,"Caja",true));
        var rubro=rubros.crear(new RubroDto.Solicitud(periodo,cuenta.idCuenta(),"MAT","Matrícula",new BigDecimal("25.00"),
            LocalDate.of(2026,2,1),LocalDate.of(2026,3,1)));
        assertThat(rubros.obtener(rubro.idRubro())).isEqualTo(rubro);
        assertThat(rubros.buscarRubrosAplicables(periodo,LocalDate.of(2026,2,1))).extracting(RubroRef::idRubro).containsExactly(rubro.idRubro());
        assertThat(rubros.buscarRubrosAplicables(periodo,LocalDate.of(2026,3,2))).isEmpty();
        cuentas.actualizar(cuenta.idCuenta(),new CuentaDto.Solicitud(cuenta.codigo(),"Caja",false));
        assertThat(rubros.buscarRubrosAplicables(periodo,LocalDate.of(2026,2,1))).isEmpty();
        assertThat(rubros.listar(periodo)).hasSize(1);
    }
    @Test void emiteComprobanteEnTransaccionDeCajaYConsultaReportes() {
        String s=UUID.randomUUID().toString().substring(0,8);
        int perfil=jdbc.queryForObject("insert into perfil(nombre) values (?) returning id_perfil",Integer.class,"P-"+s);
        int usuario=jdbc.queryForObject("insert into usuario(id_perfil,identificador,nombre,correo,hash_contrasena) values (?,?,'Prueba',?,'prueba') returning id_usuario",Integer.class,perfil,"U-"+s,s+"@example.test");
        UUID id=UUID.randomUUID();
        jdbc.update("insert into transaccion_caja(id_transaccion,id_usuario,tipo,importe,concepto,respaldo) values (?,?,'INGRESO',10,'Servicio','Prueba')",id,usuario);
        assertThat(emision.emitir(id,new ComandoComprobante("F-"+s,null,"Prueba",List.of(
            new ComandoComprobante.Linea(null,"Servicio",new BigDecimal("10.00"))),new BigDecimal("10.00")))).isEqualTo("F-"+s);
        var cuenta=cuentas.crear(new CuentaDto.Solicitud("C-"+s,"Caja",true));
        int asiento=jdbc.queryForObject("insert into asiento(numero,id_transaccion,referencia) values (?,?,'Prueba') returning id_asiento",Integer.class,"A-"+s,id);
        jdbc.update("insert into linea_asiento(id_asiento,id_cuenta,debito,credito) values (?,?,10,0)",asiento,cuenta.idCuenta());
        var hoy=LocalDate.now(java.time.ZoneOffset.UTC);
        assertThat(reportes.diario(hoy,hoy,0,50).datos()).anyMatch(a->a.numero().equals("A-"+s));
        assertThat(reportes.comprobantes(hoy,hoy,0,50).datos()).anyMatch(c->c.numero().equals("F-"+s));
    }
}
