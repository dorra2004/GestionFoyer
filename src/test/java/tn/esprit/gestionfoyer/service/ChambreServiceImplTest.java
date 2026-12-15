package tn.esprit.gestionfoyer.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.gestionfoyer.entity.Bloc;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.Foyer;
import tn.esprit.gestionfoyer.entity.TypeChambre;
import tn.esprit.gestionfoyer.entity.Universite;
import tn.esprit.gestionfoyer.repository.FoyerRepository;
import tn.esprit.gestionfoyer.repository.UniversiteRepository;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:gestionfoyer;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class ChambreServiceImplTest {

    @Autowired
    private IChambreService chambreService;

    @Autowired
    private UniversiteRepository universiteRepository;

    @Autowired
    private FoyerRepository foyerRepository;

    @Test
    void returnsRoomsAssociatedWithTheNamedUniversity() {
        Universite universite = new Universite();
        universite.setNomUniversite("Université de test");
        universite.setAdresse("Tunis");
        universite = universiteRepository.save(universite);

        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(101L);
        chambre.setTypeC(TypeChambre.SIMPLE);

        Bloc bloc = new Bloc();
        bloc.setNomBloc("Bloc A");
        bloc.setCapaciteBloc(20L);
        bloc.setChambres(Set.of(chambre));
        chambre.setBloc(bloc);

        Foyer foyer = new Foyer();
        foyer.setNomFoyer("Foyer A");
        foyer.setCapaciteFoyer(20L);
        foyer.setUniversite(universite);
        foyer.setBlocs(Set.of(bloc));
        bloc.setFoyer(foyer);
        foyerRepository.save(foyer);

        assertEquals(
                Set.of(chambre.getIdChambre()),
                chambreService.getChambresParBlocEtType(bloc.getIdBloc(), TypeChambre.SIMPLE).stream()
                        .map(Chambre::getIdChambre)
                        .collect(java.util.stream.Collectors.toSet())
        );
        assertEquals(
                Set.of(chambre.getIdChambre()),
                chambreService.getChambresParBlocEtTypeJPQL(bloc.getIdBloc(), TypeChambre.SIMPLE).stream()
                        .map(Chambre::getIdChambre)
                        .collect(java.util.stream.Collectors.toSet())
        );
        assertEquals(
                Set.of(chambre.getIdChambre()),
                chambreService.getChambresParNomUniversite("Université de test").stream()
                        .map(Chambre::getIdChambre)
                        .collect(java.util.stream.Collectors.toSet())
        );
        assertEquals(
                0,
                chambreService.getChambresParNomUniversite("Université inexistante").size()
        );
    }
}
