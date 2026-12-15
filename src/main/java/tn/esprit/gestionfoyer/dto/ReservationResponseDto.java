package tn.esprit.gestionfoyer.dto;

import tn.esprit.gestionfoyer.entity.TypeChambre;

import java.util.Date;
import java.util.List;

public record ReservationResponseDto(
        String idReservation,
        Date anneeUniversitaire,
        boolean estValide,
        Long numeroChambre,
        TypeChambre typeChambre,
        String nomBloc,
        List<String> etudiants
) {
}
