package tn.esprit.gestionfoyer.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.gestionfoyer.dto.EtudiantRequestDto;
import tn.esprit.gestionfoyer.dto.EtudiantResponseDto;
import tn.esprit.gestionfoyer.entity.Etudiant;

import java.time.LocalDate;

@Mapper(componentModel = "spring")
public interface EtudiantMapper {

    @Mapping(target = "idEtudiant", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    Etudiant toEntity(EtudiantRequestDto dto);

    EtudiantResponseDto toResponseDto(Etudiant etudiant);

    default java.sql.Date toSqlDate(LocalDate date) {
        return date == null ? null : java.sql.Date.valueOf(date);
    }
}
