package tn.esprit.gestionfoyer.service;

import tn.esprit.gestionfoyer.entity.Etudiant;
import tn.esprit.gestionfoyer.dto.EtudiantRequestDto;
import tn.esprit.gestionfoyer.dto.EtudiantResponseDto;

import java.util.List;

public interface IEtudiantService {

    List<Etudiant> retrieveAllEtudiants();

    EtudiantResponseDto retrieveEtudiant(Long id);

    EtudiantResponseDto addEtudiant(EtudiantRequestDto dto);

    void removeEtudiant(Long id);

    Etudiant modifyEtudiant(Etudiant etudiant);
}