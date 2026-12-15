package tn.esprit.gestionfoyer.service;

import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.entity.TypeChambre;
import tn.esprit.gestionfoyer.dto.ReservationResponseDto;

import java.util.Date;
import java.util.List;

public interface IReservationService {

    List<ReservationResponseDto> retrieveAllReservations();

    List<ReservationResponseDto> getReservationsByEtudiantCin(Long cinEtudiant);

    Reservation retrieveReservation(String id);

    Reservation addReservation(Reservation reservation);

    void removeReservation(String id);

    Reservation modifyReservation(Reservation reservation);

    Reservation ajouterReservation(Long idBloc, Long cinEtudiant);

    Reservation annulerReservation(Long cinEtudiant);

    List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(
            Date anneeUniversite,
            String nomUniversite);

    List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(
            String nomUniversite,
            TypeChambre type);

    List<Chambre> getChambresNonReserveesAnneeUniversitaireActuelle();
}