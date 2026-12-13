package tn.esprit.gestionfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    List<Chambre> findByBloc_IdBlocAndTypeC(Long idBloc, TypeChambre typeC);

    @Query("SELECT c FROM Chambre c WHERE c.bloc.idBloc = :idBloc AND c.typeC = :typeC")
    List<Chambre> findByBlocAndTypeJpql(
            @Param("idBloc") Long idBloc,
            @Param("typeC") TypeChambre typeC);
}
