package tn.esprit.gestionfoyer.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.gestionfoyer.dto.ReservationResponseDto;
import tn.esprit.gestionfoyer.entity.Etudiant;
import tn.esprit.gestionfoyer.entity.Reservation;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    @Mapping(target = "numeroChambre", source = "chambre.numeroChambre")
    @Mapping(target = "typeChambre", source = "chambre.typeC")
    @Mapping(target = "nomBloc", source = "chambre.bloc.nomBloc")
    @Mapping(target = "etudiants", source = "etudiants")
    ReservationResponseDto toResponseDto(Reservation reservation);

    default List<String> toStudentNames(Set<Etudiant> etudiants) {
        if (etudiants == null) {
            return List.of();
        }
        return etudiants.stream()
                .map(etudiant -> etudiant.getNomEt() + " " + etudiant.getPrenomEt())
                .toList();
    }
}
