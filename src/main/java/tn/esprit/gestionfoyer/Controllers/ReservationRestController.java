package tn.esprit.gestionfoyer.Controllers;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.gestionfoyer.dto.ReservationResponseDto;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.entity.TypeChambre;
import tn.esprit.gestionfoyer.service.IReservationService;

import java.util.Date;
import java.util.List;

@RestController

@RequestMapping({"/Reservation", ""})
public class ReservationRestController {
    @Autowired

    private final IReservationService reservationService;

    public ReservationRestController(IReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/retrieve-all-reservations")
    public List<ReservationResponseDto> retrieveAllReservations() {
        return reservationService.retrieveAllReservations();
    }

    @GetMapping("/reservations/etudiant/{cinEtudiant}")
    public List<ReservationResponseDto> getReservationsByEtudiantCin(
            @PathVariable("cinEtudiant") Long cinEtudiant) {
        return reservationService.getReservationsByEtudiantCin(cinEtudiant);
    }

    @GetMapping("/retrieve-reservation/{id}")
    public Reservation retrieveReservation(@PathVariable("id") String id) {
        return reservationService.retrieveReservation(id);
    }

    @PostMapping("/add-reservation")
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation addReservation(@RequestBody Reservation reservation) {
        return reservationService.addReservation(reservation);
    }

    @PostMapping("/ajouter-reservation/{idBloc}/{cinEtudiant}")
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation ajouterReservation(
            @PathVariable("idBloc") Long idBloc,
            @PathVariable("cinEtudiant") Long cinEtudiant) {
        return reservationService.ajouterReservation(idBloc, cinEtudiant);
    }

    @PutMapping("/annuler-reservation/{cinEtudiant}")
    public Reservation annulerReservation(@PathVariable("cinEtudiant") Long cinEtudiant) {
        return reservationService.annulerReservation(cinEtudiant);
    }

    @GetMapping("/get-reservations-par-annee-universitaire-et-nom-universite")
    public List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(
            @RequestParam("anneeUniversite")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date anneeUniversite,
            @RequestParam("nomUniversite") String nomUniversite) {
        return reservationService.getReservationParAnneeUniversitaireEtNomUniversite(
                anneeUniversite,
                nomUniversite);
    }

    @GetMapping("/get-chambres-non-reservees-par-nom-universite-et-type-chambre")
    public List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(
            @RequestParam("nomUniversite") String nomUniversite,
            @RequestParam("type") TypeChambre type) {
        return reservationService.getChambresNonReserveParNomUniversiteEtTypeChambre(
                nomUniversite,
                type);
    }

    @DeleteMapping("/remove-reservation/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeReservation(@PathVariable("id") String id) {
        reservationService.removeReservation(id);
    }

    @PutMapping("/modify-reservation")
    public Reservation modifyReservation(
            @RequestBody Reservation reservation) {
        return reservationService.modifyReservation(reservation);
    }
}