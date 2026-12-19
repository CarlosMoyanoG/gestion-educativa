package ec.edu.ups.gestioneducativa.seguridad.service;

import ec.edu.ups.gestioneducativa.common.contract.*;
import ec.edu.ups.gestioneducativa.seguridad.repository.ConsumidorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import static ec.edu.ups.gestioneducativa.common.contract.AutorizacionConsumidorApi.*;

@Service
public class ConsumidoresApiService implements ConsumidoresApiContract {
    public static final String CONSULTA = "consulta_academica";
    private final ConsumidorRepository consumidores;
    private final PasswordEncoder encoder;
    private final String hashAlternativo;

    public ConsumidoresApiService(ConsumidorRepository consumidores, PasswordEncoder encoder) {
        this.consumidores = consumidores;
        this.encoder = encoder;
        hashAlternativo = encoder.encode(UUID.randomUUID().toString());
    }

    @Override
    @Transactional(readOnly = true)
    public ConsumidorApiContexto autenticarYAutorizar(String id, String clave, String permiso) {
        var rechazo = new ConsumidorApiContexto(null, null, false, false, NO_AUTENTICADO);
        if (id == null || id.isBlank() || id.length() > 40 || clave == null || clave.isBlank()
                || clave.getBytes(StandardCharsets.UTF_8).length > 72) {
            return rechazo;
        }
        var consumidor = consumidores.findByIdentificador(id).orElse(null);
        String hash = consumidor == null ? hashAlternativo : consumidor.getHashCredencial();
        if (!encoder.matches(clave, hash) || consumidor == null) {
            return rechazo;
        }
        boolean activo = Boolean.TRUE.equals(consumidor.getActivo());
        boolean autorizado = activo && Boolean.TRUE.equals(consumidor.getPermiteConsultaAcademica())
                && (CONSULTA.equals(permiso) || "permite_consulta_academica".equals(permiso));
        return new ConsumidorApiContexto(consumidor.getIdConsumidor(), id, activo, autorizado,
                !activo ? INACTIVO : autorizado ? AUTENTICADO_AUTORIZADO : SIN_PERMISO);
    }
}
