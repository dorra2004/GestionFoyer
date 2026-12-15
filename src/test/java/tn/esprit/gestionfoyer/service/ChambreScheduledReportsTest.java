package tn.esprit.gestionfoyer.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.scheduling.annotation.Scheduled;
import tn.esprit.gestionfoyer.entity.Bloc;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.Etudiant;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.entity.TypeChambre;
import tn.esprit.gestionfoyer.repository.BlocRepository;
import tn.esprit.gestionfoyer.repository.ChambreRepository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(OutputCaptureExtension.class)
class ChambreScheduledReportsTest {

    private ChambreRepository chambreRepository;
    private BlocRepository blocRepository;
    private ChambreServiceImpl chambreService;

    @BeforeEach
    void setUp() {
        chambreRepository = mock(ChambreRepository.class);
        blocRepository = mock(BlocRepository.class);
        chambreService = new ChambreServiceImpl(chambreRepository, blocRepository);
    }

    @Test
    void listsRoomsForEachBlock(CapturedOutput output) {
        Chambre chambre = chambre(1L, TypeChambre.SIMPLE);
        Bloc blocAvecChambre = new Bloc();
        blocAvecChambre.setNomBloc("A");
        blocAvecChambre.setCapaciteBloc(30L);
        blocAvecChambre.setChambres(Set.of(chambre));

        Bloc blocVide = new Bloc();
        blocVide.setNomBloc("B");
        blocVide.setCapaciteBloc(30L);

        when(blocRepository.findAll()).thenReturn(List.of(blocAvecChambre, blocVide));

        chambreService.listeChambresParBloc();

        assertTrue(output.toString().contains("Bloc => A ayant une capacite 30"));
        assertTrue(output.toString().contains("NumChambre: 1 type: SIMPLE"));
        assertTrue(output.toString().contains("Bloc => B ayant une capacite 30"));
        assertTrue(output.toString().contains("Pas de chambre disponible dans ce bloc"));
    }

    @Test
    void reportsRoomTypePercentages(CapturedOutput output) {
        when(chambreRepository.findAll()).thenReturn(List.of(
                chambre(1L, TypeChambre.SIMPLE),
                chambre(2L, TypeChambre.SIMPLE),
                chambre(3L, TypeChambre.SIMPLE)
        ));

        chambreService.pourcentageChambreParTypeChambre();

        assertTrue(output.toString().contains("Nombre total des chambre: 3"));
        assertTrue(output.toString().contains("type SIMPLE est égale à 100.0"));
        assertTrue(output.toString().contains("type DOUBLE est égale à 0.0"));
        assertTrue(output.toString().contains("type TRIPLE est égale à 0.0"));
    }

    @Test
    void reportsAvailablePlacesForCurrentYear(CapturedOutput output) {
        Chambre completeRoom = chambre(1L, TypeChambre.SIMPLE);
        Reservation reservation = new Reservation();
        reservation.setEstValide(true);
        reservation.setAnneeUniversitaire(Date.valueOf(currentAcademicYearStart()));
        reservation.setEtudiants(Set.of(new Etudiant()));
        completeRoom.setReservations(Set.of(reservation));

        Chambre availableRoom = chambre(6L, TypeChambre.SIMPLE);
        when(chambreRepository.findAll()).thenReturn(List.of(completeRoom, availableRoom));

        chambreService.nbPlacesDisponibleParChambreAnneeEnCours();

        assertTrue(output.toString().contains("La chambre SIMPLE 1 est complete"));
        assertTrue(output.toString().contains(
                "Le nombre de place disponible pour la chambre SIMPLE 6 est 1"));
    }

    @Test
    void schedulesReportsAtRequestedIntervals() throws NoSuchMethodException {
        assertEquals(60_000L, scheduledRate("listeChambresParBloc"));
        assertEquals(300_000L, scheduledRate("pourcentageChambreParTypeChambre"));
        assertEquals(300_000L, scheduledRate("nbPlacesDisponibleParChambreAnneeEnCours"));
    }

    private long scheduledRate(String methodName) throws NoSuchMethodException {
        return ChambreServiceImpl.class.getMethod(methodName)
                .getAnnotation(Scheduled.class)
                .fixedRate();
    }

    private Chambre chambre(Long numero, TypeChambre type) {
        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(numero);
        chambre.setTypeC(type);
        return chambre;
    }

    private LocalDate currentAcademicYearStart() {
        LocalDate today = LocalDate.now();
        int year = today.getMonthValue() >= 9 ? today.getYear() : today.getYear() - 1;
        return LocalDate.of(year, 9, 1);
    }
}
