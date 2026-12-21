package ec.edu.ups.gestioneducativa.seguridad.service;

import ec.edu.ups.gestioneducativa.seguridad.dto.PerfilResponse;
import ec.edu.ups.gestioneducativa.seguridad.repository.PerfilRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PerfilService {

    private final PerfilRepository perfilRepository;

    public PerfilService(PerfilRepository perfilRepository) {
        this.perfilRepository = perfilRepository;
    }

    @Transactional(readOnly = true)
    public List<PerfilResponse> listar() {

        return perfilRepository
                .findAll(Sort.by("idPerfil"))
                .stream()
                .map(perfil -> new PerfilResponse(
                        perfil.getIdPerfil(),
                        perfil.getNombre()
                ))
                .toList();
    }
}