package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

public record NivelResponse(
        Integer idNivel,
        Integer idPlan,
        Short numero,
        String nombre
) {}