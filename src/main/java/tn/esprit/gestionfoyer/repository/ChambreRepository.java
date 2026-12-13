package tn.esprit.gestionfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.TypeChambre;

import java.util.List;

@Repository
public interface ChambreRepository extends JpaRepository<Chambre, Long> {
    List<Chambre> findByBloc_Foyer_Universite_NomUniversite(String nomUniversite);

    List<Chambre> findByBloc_Foyer_Universite_NomUniversiteAndTypeC(
            String nomUniversite,
            TypeChambre type);
}
