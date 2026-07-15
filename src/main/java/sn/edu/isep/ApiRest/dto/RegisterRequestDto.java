package sn.edu.isep.ApiRest.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequestDto {
    private String nom;
    private String email;
    private String motDePasse;
}