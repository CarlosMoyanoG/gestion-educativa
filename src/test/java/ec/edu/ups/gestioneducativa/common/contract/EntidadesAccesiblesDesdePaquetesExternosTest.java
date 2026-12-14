package ec.edu.ups.gestioneducativa.common.contract;

import org.junit.jupiter.api.Test;
import java.lang.reflect.Modifier;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class EntidadesAccesiblesDesdePaquetesExternosTest {
    @Test void lasEntidadesJPAExponenConstructorPublicoSinArgumentos() throws Exception {
        List<Class<?>> entidades = List.of(
            ec.edu.ups.gestioneducativa.seguridad.model.Usuario.class,
            ec.edu.ups.gestioneducativa.seguridad.model.Perfil.class,
            ec.edu.ups.gestioneducativa.seguridad.model.PermisoPerfil.class,
            ec.edu.ups.gestioneducativa.seguridad.model.Auditoria.class,
            ec.edu.ups.gestioneducativa.configuracion.model.ParametroSistema.class,
            ec.edu.ups.gestioneducativa.personas.model.Estudiante.class,
            ec.edu.ups.gestioneducativa.personas.model.Docente.class,
            ec.edu.ups.gestioneducativa.configuracion.model.PeriodoLectivo.class,
            ec.edu.ups.gestioneducativa.ofertaacademica.model.PlanEstudio.class,
            ec.edu.ups.gestioneducativa.ofertaacademica.model.Nivel.class,
            ec.edu.ups.gestioneducativa.ofertaacademica.model.Asignatura.class,
            ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo.class,
            ec.edu.ups.gestioneducativa.ofertaacademica.model.AsignacionDocente.class,
            ec.edu.ups.gestioneducativa.ofertaacademica.model.Espacio.class,
            ec.edu.ups.gestioneducativa.ofertaacademica.model.Sesion.class,
            ec.edu.ups.gestioneducativa.matricula.model.Matricula.class,
            ec.edu.ups.gestioneducativa.matricula.model.DetalleMatricula.class,
            ec.edu.ups.gestioneducativa.tesoreria.model.CuentaContable.class,
            ec.edu.ups.gestioneducativa.tesoreria.model.Rubro.class,
            ec.edu.ups.gestioneducativa.matricula.model.MatriculaRubro.class,
            ec.edu.ups.gestioneducativa.calificaciones.model.ConfiguracionEvaluacion.class,
            ec.edu.ups.gestioneducativa.calificaciones.model.ComponenteEvaluacion.class,
            ec.edu.ups.gestioneducativa.calificaciones.model.Calificacion.class,
            ec.edu.ups.gestioneducativa.calificaciones.model.NotaFinal.class,
            ec.edu.ups.gestioneducativa.calificaciones.model.Acta.class,
            ec.edu.ups.gestioneducativa.calificaciones.model.Rectificacion.class,
            ec.edu.ups.gestioneducativa.certificacion.model.Certificado.class,
            ec.edu.ups.gestioneducativa.contabilidad.model.MapeoContable.class,
            ec.edu.ups.gestioneducativa.contabilidad.model.TransaccionCaja.class,
            ec.edu.ups.gestioneducativa.tesoreria.model.Comprobante.class,
            ec.edu.ups.gestioneducativa.tesoreria.model.LineaComprobante.class,
            ec.edu.ups.gestioneducativa.contabilidad.model.Asiento.class,
            ec.edu.ups.gestioneducativa.contabilidad.model.LineaAsiento.class,
            ec.edu.ups.gestioneducativa.api.model.ConsumidorApi.class,
            ec.edu.ups.gestioneducativa.api.model.RegistroConsultaApi.class);
        assertThat(entidades).hasSize(35);
        for (Class<?> entidad : entidades) {
            var constructor = entidad.getConstructor();
            assertThat(Modifier.isPublic(constructor.getModifiers())).isTrue();
            assertThat(constructor.newInstance()).isNotNull();
        }
    }

    @Test void clavesCompuestasSePuedenConstruirDesdeOtroPaquete() {
        assertThat(new ec.edu.ups.gestioneducativa.seguridad.model.PermisoPerfil.Key()).isNotNull();
        assertThat(new ec.edu.ups.gestioneducativa.matricula.model.MatriculaRubro.Key()).isNotNull();
        assertThat(new ec.edu.ups.gestioneducativa.seguridad.model.PermisoPerfil.Key(2, "notas").idPerfil).isEqualTo(2);
        assertThat(new ec.edu.ups.gestioneducativa.matricula.model.MatriculaRubro.Key(3, 4).idRubro).isEqualTo(4);
    }

    @Test void valoresJavaNoConfianEnDefaultDePostgresCuandoOrmEnviaNull() {
        assertThat(new ec.edu.ups.gestioneducativa.seguridad.model.Usuario().getActivo()).isTrue();
        assertThat(new ec.edu.ups.gestioneducativa.tesoreria.model.CuentaContable().getActiva()).isTrue();
        assertThat(new ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo().getVersionEvaluacion()).isZero();
        assertThat(new ec.edu.ups.gestioneducativa.api.model.ConsumidorApi().getPermiteConsultaAcademica()).isFalse();
    }

    @Test void contratosAcademicosDistinguenCeroDeAusenciaONoPublicacion() {
        assertThat(new ComponenteAcademicoRef(1, "Examen", EstadoNotaConsulta.publicada,
                java.math.BigDecimal.ZERO).valorVisible()).isEqualByComparingTo("0");
        assertThat(new ComponenteAcademicoRef(2, "Proyecto", EstadoNotaConsulta.no_registrada,
                null).valorVisible()).isNull();
        org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                new ComponenteAcademicoRef(3, "Tarea", EstadoNotaConsulta.registrada_no_publicada,
                        new java.math.BigDecimal("8.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
