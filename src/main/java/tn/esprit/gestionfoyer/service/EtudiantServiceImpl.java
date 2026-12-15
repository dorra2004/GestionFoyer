package tn.esprit.gestionfoyer.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.gestionfoyer.dto.EtudiantRequestDto;
import tn.esprit.gestionfoyer.dto.EtudiantResponseDto;
import tn.esprit.gestionfoyer.entity.Etudiant;
import tn.esprit.gestionfoyer.mapper.EtudiantMapper;
import tn.esprit.gestionfoyer.repository.EtudiantRepository;

import java.util.List;

@Service
@AllArgsConstructor
public class EtudiantServiceImpl implements IEtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final EtudiantMapper etudiantMapper;

    @Override
    public List<Etudiant> retrieveAllEtudiants() {
        return etudiantRepository.findAll();
    }

    @Override
    public EtudiantResponseDto retrieveEtudiant(Long id) {
        Etudiant etudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Etudiant introuvable avec l'id : " + id
                ));
        return etudiantMapper.toResponseDto(etudiant);
    }

    @Override
    public EtudiantResponseDto addEtudiant(EtudiantRequestDto dto) {
        Etudiant etudiant = etudiantMapper.toEntity(dto);
        return etudiantMapper.toResponseDto(etudiantRepository.save(etudiant));
    }

    @Override
    public void removeEtudiant(Long id) {
        etudiantRepository.deleteById(id);
    }

    @Override
    public Etudiant modifyEtudiant(Etudiant etudiant) {
        return etudiantRepository.save(etudiant);
    }
}