package ec.edu.ups.gestioneducativa.api.service;

import ec.edu.ups.gestioneducativa.api.model.RegistroConsultaApi;
import ec.edu.ups.gestioneducativa.api.repository.RegistroConsultaApiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Service
public class RegistroConsultaApiService {
    private final RegistroConsultaApiRepository repository;

    public RegistroConsultaApiService(RegistroConsultaApiRepository repository) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(String idSolicitud, Integer idConsumidor, int codigoRespuesta) {
        RegistroConsultaApi registro = new RegistroConsultaApi();
        registro.setIdSolicitud(idSolicitud);
        registro.setIdConsumidor(idConsumidor);
        registro.setFechaHora(OffsetDateTime.now(ZoneOffset.UTC));
        registro.setCodigoRespuesta((short) codigoRespuesta);
        repository.saveAndFlush(registro);
    }
}
