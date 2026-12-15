package tn.esprit.gestionfoyer.dto;

public record EtudiantResponseDto(
        Long idEtudiant,
        String nomEt,
        String prenomEt,
        String ecole
) {
}
