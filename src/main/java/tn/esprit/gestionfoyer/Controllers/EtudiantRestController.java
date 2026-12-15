package tn.esprit.gestionfoyer.Controllers;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import tn.esprit.gestionfoyer.dto.EtudiantRequestDto;
import tn.esprit.gestionfoyer.dto.EtudiantResponseDto;
import tn.esprit.gestionfoyer.entity.Etudiant;
import tn.esprit.gestionfoyer.service.IEtudiantService;

import java.util.List;

@RestController

@RequestMapping({"/Etudiant", "/etudiant"})
public class EtudiantRestController {
    @Autowired

    private final IEtudiantService etudiantService;

    public EtudiantRestController(IEtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @GetMapping("/retrieve-all-etudiants")
    public List<Etudiant> retrieveAllEtudiants() {
        return etudiantService.retrieveAllEtudiants();
    }

    @GetMapping("/retrieve-etudiant/{id}")
    public EtudiantResponseDto retrieveEtudiant(@PathVariable("id") Long id) {
        return etudiantService.retrieveEtudiant(id);
    }

    @PostMapping("/add-etudiant")
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantResponseDto addEtudiant(@Valid @RequestBody EtudiantRequestDto dto) {
        return etudiantService.addEtudiant(dto);
    }

    @DeleteMapping("/remove-etudiant/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeEtudiant(@PathVariable("id") Long id) {
        etudiantService.removeEtudiant(id);
    }

    @PutMapping("/modify-etudiant")
    public Etudiant modifyEtudiant(@RequestBody Etudiant etudiant) {
        return etudiantService.modifyEtudiant(etudiant);
    }
}