package tn.esprit.gestionfoyer.scheduler;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.service.IReservationService;

import java.util.List;

@Component
@AllArgsConstructor
@Slf4j
public class ReservationScheduler {

    private final IReservationService reservationService;

    @Scheduled(cron = "${reservation.scheduler.cron:0 0 0 * * *}")
    public void afficherChambresNonReservees() {
        List<Chambre> chambres = reservationService.getChambresNonReserveesAnneeUniversitaireActuelle();
        log.info("Chambres non réservées pour l'année universitaire actuelle (toutes universités) : {}",
                chambres.stream()
                        .map(chambre -> "id=" + chambre.getIdChambre()
                                + ", numéro=" + chambre.getNumeroChambre())
                        .toList());
    }
}
