package tn.esprit.gestionfoyer.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.gestionfoyer.entity.Bloc;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.entity.TypeChambre;
import tn.esprit.gestionfoyer.repository.BlocRepository;
import tn.esprit.gestionfoyer.repository.ChambreRepository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class ChambreServiceImpl implements tn.esprit.gestionfoyer.service.IChambreService {

    private final ChambreRepository chambreRepository;
    private final BlocRepository blocRepository;

    @Override
    public List<Chambre> retrieveAllChambres() {
        return chambreRepository.findAll();
    }

    @Override
    public Chambre retrieveChambre(Long id) {
        return chambreRepository.findById(id).get();
    }

    @Override
    public Chambre addChambre(Chambre c) {
        return chambreRepository.save(c);
    }

    @Override
    public void removeChambre(Long id) {
        chambreRepository.deleteById(id);
    }

    @Override
    public Chambre modifyChambre(Chambre c) {
        return chambreRepository.save(c);
    }

    @Override
    public Chambre assignChambreToBloc(Long chambreId, Long blocId) {
        Bloc bloc = blocRepository.findById(blocId).get();
        Chambre chambre = chambreRepository.findById(chambreId).get();
        chambre.setBloc(bloc);
        return chambreRepository.save(chambre);
    }

    @Override
    public List<Chambre> getChambresParNomUniversite(String nomUniversite) {
        return chambreRepository.findByBloc_Foyer_Universite_NomUniversite(nomUniversite);
    }

    @Override
    public List<Chambre> getChambresParBlocEtType(long idBloc, TypeChambre typeC) {
        return chambreRepository.findByBloc_IdBlocAndTypeC(idBloc, typeC);
    }

    @Override
    public List<Chambre> getChambresParBlocEtTypeJPQL(long idBloc, TypeChambre typeC) {
        return chambreRepository.findByBlocAndTypeJpql(idBloc, typeC);
    }

    @Override
    @Scheduled(fixedRate = 60_000)
    @Transactional(readOnly = true)
    public void listeChambresParBloc() {
        blocRepository.findAll().forEach(bloc -> {
            log.info("Bloc => {} ayant une capacite {}", bloc.getNomBloc(), bloc.getCapaciteBloc());
            List<Chambre> chambres = bloc.getChambres() == null
                    ? List.of()
                    : bloc.getChambres().stream()
                    .sorted(Comparator.comparing(
                            Chambre::getNumeroChambre,
                            Comparator.nullsFirst(Comparator.naturalOrder())))
                    .toList();

            if (chambres.isEmpty()) {
                log.info("Pas de chambre disponible dans ce bloc");
                return;
            }

            log.info("La liste des chambres pour ce bloc:");
            chambres.forEach(chambre -> log.info(
                    "NumChambre: {} type: {}",
                    chambre.getNumeroChambre(),
                    chambre.getTypeC()));
        });
    }

    @Override
    @Scheduled(fixedRate = 300_000)
    @Transactional(readOnly = true)
    public void pourcentageChambreParTypeChambre() {
        List<Chambre> chambres = chambreRepository.findAll();
        int total = chambres.size();
        log.info("Nombre total des chambre: {}", total);

        for (TypeChambre type : TypeChambre.values()) {
            long nombreParType = chambres.stream()
                    .filter(chambre -> chambre.getTypeC() == type)
                    .count();
            double pourcentage = total == 0 ? 0.0 : nombreParType * 100.0 / total;
            log.info(
                    "Le pourcentage des chambres pour le type {} est égale à {}",
                    type,
                    pourcentage);
        }
    }

    @Override
    @Scheduled(fixedRate = 300_000)
    @Transactional(readOnly = true)
    public void nbPlacesDisponibleParChambreAnneeEnCours() {
        LocalDate anneeEnCours = AcademicYearUtils.currentStart();
        chambreRepository.findAll().forEach(chambre -> {
            int capacite = capacitePour(chambre.getTypeC());
            long placesOccupees = chambre.getReservations() == null
                    ? 0
                    : chambre.getReservations().stream()
                    .filter(reservation -> estReservationValidePourAnnee(reservation, anneeEnCours))
                    .mapToLong(reservation -> reservation.getEtudiants() == null
                            ? 0
                            : reservation.getEtudiants().size())
                    .sum();
            long placesDisponibles = Math.max(0, capacite - placesOccupees);

            if (placesDisponibles == 0) {
                log.info(
                        "La chambre {} {} est complete",
                        chambre.getTypeC(),
                        chambre.getNumeroChambre());
            } else {
                log.info(
                        "Le nombre de place disponible pour la chambre {} {} est {}",
                        chambre.getTypeC(),
                        chambre.getNumeroChambre(),
                        placesDisponibles);
            }
        });
    }

    private boolean estReservationValidePourAnnee(Reservation reservation, LocalDate anneeEnCours) {
        Date anneeUniversitaire = reservation.getAnneeUniversitaire();
        return reservation.isEstValide()
                && anneeUniversitaire != null
                && AcademicYearUtils.toLocalDate(anneeUniversitaire).equals(anneeEnCours);
    }

    private int capacitePour(TypeChambre type) {
        if (type == null) {
            throw new IllegalStateException("Le type de chambre doit être renseigné");
        }
        return switch (type) {
            case SIMPLE -> 1;
            case DOUBLE -> 2;
            case TRIPLE -> 3;
        };
    }
}
