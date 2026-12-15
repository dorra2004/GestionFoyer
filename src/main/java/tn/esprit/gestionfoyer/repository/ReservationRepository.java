package tn.esprit.gestionfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.gestionfoyer.entity.Reservation;

import java.util.Date;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, String> {
    List<Reservation> findDistinctByEtudiants_Cin(Long cin);

    List<Reservation> findByAnneeUniversitaireAndChambre_Bloc_Foyer_Universite_NomUniversite(
            Date anneeUniversitaire,
            String nomUniversite);
}
