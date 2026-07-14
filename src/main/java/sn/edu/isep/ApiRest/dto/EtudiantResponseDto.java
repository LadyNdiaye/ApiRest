package sn.edu.isep.ApiRest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EtudiantResponseDto {

    private Long id;
    private String matricule;
    private String prenom;
    private String nom;
    private String email;
    private LocalDate dateNaissance;
    private String lieuNaissance;
    private String nationalite;
}