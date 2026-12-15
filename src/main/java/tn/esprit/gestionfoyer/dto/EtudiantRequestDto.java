package tn.esprit.gestionfoyer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record EtudiantRequestDto(
        @NotBlank(message = "Le nom est obligatoire")
        String nomEt,
        @NotBlank(message = "Le prénom est obligatoire")
        String prenomEt,
        @NotNull(message = "Le CIN est obligatoire")
        @Positive(message = "Le CIN doit être un nombre positif")
        Long cin,
        String ecole,
        @Past(message = "La date de naissance doit être dans le passé")
        LocalDate dateNaissance
) {
}
