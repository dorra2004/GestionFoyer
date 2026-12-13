package tn.esprit.gestionfoyer.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import tn.esprit.gestionfoyer.entity.Bloc;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.Etudiant;
import tn.esprit.gestionfoyer.entity.Foyer;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.entity.TypeChambre;
import tn.esprit.gestionfoyer.entity.Universite;
import tn.esprit.gestionfoyer.repository.BlocRepository;
import tn.esprit.gestionfoyer.repository.EtudiantRepository;
import tn.esprit.gestionfoyer.repository.ReservationRepository;
import tn.esprit.gestionfoyer.repository.ChambreRepository;
import tn.esprit.gestionfoyer.repository.FoyerRepository;
import tn.esprit.gestionfoyer.repository.UniversiteRepository;

import java.time.LocalDate;
import java.sql.Date;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:gestionfoyer;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class ReservationServiceImplTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private IReservationService reservationService;

    @Autowired
    private BlocRepository blocRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private ChambreRepository chambreRepository;

    @Autowired
    private FoyerRepository foyerRepository;

    @Autowired
    private UniversiteRepository universiteRepository;

    @Test
    void createsReservationWithRequiredFormatAndEnforcesRoomCapacity() {
        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(12L);
        chambre.setTypeC(TypeChambre.DOUBLE);

        Bloc bloc = new Bloc();
        bloc.setNomBloc("BlocA");
        bloc.setCapaciteBloc(20L);
        chambre.setBloc(bloc);
        bloc.setChambres(Set.of(chambre));
        bloc = blocRepository.save(bloc);
        long blocId = bloc.getIdBloc();

        Etudiant firstStudent = new Etudiant();
        firstStudent.setCin(12345678L);
        firstStudent = etudiantRepository.save(firstStudent);
        Etudiant secondStudent = new Etudiant();
        secondStudent.setCin(87654321L);
        etudiantRepository.save(secondStudent);
        Etudiant thirdStudent = new Etudiant();
        thirdStudent.setCin(11223344L);
        etudiantRepository.save(thirdStudent);

        Reservation firstReservation = reservationService.ajouterReservation(
                blocId, firstStudent.getCin());

        int academicYearStart = LocalDate.now().getMonthValue() >= 9
                ? LocalDate.now().getYear()
                : LocalDate.now().getYear() - 1;
        assertEquals("12-BlocA-" + academicYearStart + "-" + (academicYearStart + 1),
                firstReservation.getIdReservation());
        assertTrue(firstReservation.isEstValide());
        assertEquals(TypeChambre.DOUBLE, firstReservation.getChambre().getTypeC());
        assertEquals(1, firstReservation.getEtudiants().size());

        Reservation secondReservation = reservationService.ajouterReservation(
                blocId, secondStudent.getCin());
        assertEquals(firstReservation.getIdReservation(), secondReservation.getIdReservation());
        assertEquals(2, secondReservation.getEtudiants().size());
        assertThrows(IllegalStateException.class, () -> reservationService.ajouterReservation(
                blocId, thirdStudent.getCin()));
        assertEquals(1, reservationRepository.count());
    }

    @Test
    void cancellationRemovesOnlyRequestedStudentAndPreservesSharedReservation() {
        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(21L);
        chambre.setTypeC(TypeChambre.DOUBLE);

        Bloc bloc = new Bloc();
        bloc.setNomBloc("BlocB");
        bloc.setCapaciteBloc(20L);
        chambre.setBloc(bloc);
        bloc.setChambres(Set.of(chambre));
        bloc = blocRepository.save(bloc);
        long blocId = bloc.getIdBloc();

        Etudiant firstStudent = new Etudiant();
        firstStudent.setCin(22334455L);
        firstStudent = etudiantRepository.save(firstStudent);
        Etudiant secondStudent = new Etudiant();
        secondStudent.setCin(55443322L);
        etudiantRepository.save(secondStudent);
        Etudiant thirdStudent = new Etudiant();
        thirdStudent.setCin(99887766L);
        etudiantRepository.save(thirdStudent);

        Reservation reservation = reservationService.ajouterReservation(blocId, firstStudent.getCin());
        reservationService.ajouterReservation(blocId, secondStudent.getCin());
        long roomId = reservation.getChambre().getIdChambre();

        Reservation cancelled = reservationService.annulerReservation(firstStudent.getCin());

        assertTrue(cancelled.isEstValide());
        assertEquals(roomId, cancelled.getChambre().getIdChambre());
        assertEquals(Set.of(secondStudent.getIdEtudiant()),
                cancelled.getEtudiants().stream().map(Etudiant::getIdEtudiant)
                        .collect(java.util.stream.Collectors.toSet()));
        assertTrue(etudiantRepository.findByCin(firstStudent.getCin())
                .orElseThrow().getReservations().isEmpty());
        assertEquals(1, etudiantRepository.findByCin(secondStudent.getCin())
                .orElseThrow().getReservations().size());
        assertEquals(1, chambreRepository.findById(roomId)
                .orElseThrow().getReservations().size());
        assertTrue(reservationRepository.findById(reservation.getIdReservation())
                .orElseThrow().isEstValide());

        Reservation afterFreedCapacity = reservationService.ajouterReservation(
                blocId, thirdStudent.getCin());
        assertEquals(reservation.getIdReservation(), afterFreedCapacity.getIdReservation());
        assertEquals(2, afterFreedCapacity.getEtudiants().size());
    }

    @Test
    void cancellingLastStudentInvalidatesReservationAndReleasesRoom() {
        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(22L);
        chambre.setTypeC(TypeChambre.SIMPLE);

        Bloc bloc = new Bloc();
        bloc.setNomBloc("BlocD");
        bloc.setCapaciteBloc(20L);
        chambre.setBloc(bloc);
        bloc.setChambres(Set.of(chambre));
        bloc = blocRepository.save(bloc);

        Etudiant student = new Etudiant();
        student.setCin(66778899L);
        student = etudiantRepository.save(student);

        Reservation reservation = reservationService.ajouterReservation(
                bloc.getIdBloc(), student.getCin());
        long roomId = reservation.getChambre().getIdChambre();

        Reservation cancelled = reservationService.annulerReservation(student.getCin());

        assertTrue(!cancelled.isEstValide());
        assertNull(cancelled.getChambre());
        assertTrue(cancelled.getEtudiants().isEmpty());
        assertTrue(etudiantRepository.findByCin(student.getCin())
                .orElseThrow().getReservations().isEmpty());
        assertTrue(chambreRepository.findById(roomId)
                .orElseThrow().getReservations().isEmpty());
    }

    @Test
    void searchesReservationsByAcademicYearAndUniversityAndFindsUnreservedRooms() {
        Universite universite = new Universite();
        universite.setNomUniversite("Université de test");
        universite = universiteRepository.save(universite);

        Foyer foyer = new Foyer();
        foyer.setNomFoyer("Foyer test");
        foyer.setUniversite(universite);
        foyer = foyerRepository.save(foyer);

        Chambre reservedRoom = new Chambre();
        reservedRoom.setNumeroChambre(31L);
        reservedRoom.setTypeC(TypeChambre.SIMPLE);
        Chambre availableRoom = new Chambre();
        availableRoom.setNumeroChambre(32L);
        availableRoom.setTypeC(TypeChambre.SIMPLE);

        Bloc bloc = new Bloc();
        bloc.setNomBloc("BlocC");
        bloc.setCapaciteBloc(20L);
        bloc.setFoyer(foyer);
        reservedRoom.setBloc(bloc);
        availableRoom.setBloc(bloc);
        bloc.setChambres(Set.of(reservedRoom, availableRoom));
        bloc = blocRepository.save(bloc);

        LocalDate academicYearStart = LocalDate.now().getMonthValue() >= 9
                ? LocalDate.of(LocalDate.now().getYear(), 9, 1)
                : LocalDate.of(LocalDate.now().getYear() - 1, 9, 1);
        Reservation reservation = new Reservation();
        reservation.setIdReservation("31-BlocC-" + academicYearStart.getYear()
                + "-" + (academicYearStart.getYear() + 1));
        reservation.setAnneeUniversitaire(Date.valueOf(academicYearStart));
        reservation.setEstValide(true);
        reservation.setChambre(reservedRoom);
        reservation = reservationRepository.save(reservation);
        entityManager.flush();
        entityManager.clear();

        List<Reservation> reservationsForUniversity =
                reservationService.getReservationParAnneeUniversitaireEtNomUniversite(
                        Date.valueOf(academicYearStart),
                        "Université de test");
        List<Chambre> availableRooms =
                reservationService.getChambresNonReserveParNomUniversiteEtTypeChambre(
                        "Université de test",
                        TypeChambre.SIMPLE);
        List<Chambre> availableRoomsAcrossUniversities =
                reservationService.getChambresNonReserveesAnneeUniversitaireActuelle();

        assertEquals(1, reservationsForUniversity.size());
        assertEquals(reservation.getIdReservation(), reservationsForUniversity.get(0).getIdReservation());
        assertEquals(1, availableRooms.size());
        assertEquals(availableRoom.getNumeroChambre(), availableRooms.get(0).getNumeroChambre());
        assertEquals(1, availableRoomsAcrossUniversities.size());
        assertEquals(availableRoom.getNumeroChambre(),
                availableRoomsAcrossUniversities.get(0).getNumeroChambre());
    }
}
