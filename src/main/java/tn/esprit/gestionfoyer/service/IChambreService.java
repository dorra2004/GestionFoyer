package tn.esprit.gestionfoyer.service;

import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.TypeChambre;

import java.util.List;

public interface IChambreService {

    public List<Chambre> retrieveAllChambres();
    public Chambre retrieveChambre(Long id);
    public Chambre addChambre(Chambre c);
    public void removeChambre(Long id);
    public Chambre modifyChambre(Chambre c);

    public Chambre assignChambreToBloc(Long chambreId, Long blocId);

    List<Chambre> getChambresParNomUniversite(String nomUniversite);

    List<Chambre> getChambresParBlocEtType(long idBloc, TypeChambre typeC);

    List<Chambre> getChambresParBlocEtTypeJPQL(long idBloc, TypeChambre typeC);

    void listeChambresParBloc();

    void pourcentageChambreParTypeChambre();

    void nbPlacesDisponibleParChambreAnneeEnCours();
}
