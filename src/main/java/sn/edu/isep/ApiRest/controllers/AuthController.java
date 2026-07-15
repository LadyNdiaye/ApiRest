package sn.edu.isep.ApiRest.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.edu.isep.ApiRest.dto.AuthResponseDto;
import sn.edu.isep.ApiRest.dto.LoginRequestDto;
import sn.edu.isep.ApiRest.dto.RegisterRequestDto;
import sn.edu.isep.ApiRest.service.AuthService;

@Slf4j
@Tag(name = "Authentification", description = "Inscription et connexion des utilisateurs")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Inscrire un nouvel utilisateur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Utilisateur créé avec succès"),
            @ApiResponse(responseCode = "409", description = "Email déjà existant")
    })
    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody RegisterRequestDto dto) {
        log.info("Requête d'inscription reçue pour email='{}'", dto.getEmail());
        authService.inscrire(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "Authentifier un utilisateur et récupérer un token JWT")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Authentification réussie"),
            @ApiResponse(responseCode = "401", description = "Email ou mot de passe incorrect")
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@RequestBody LoginRequestDto dto) {
        log.info("Requête de connexion reçue pour email='{}'", dto.getEmail());
        return ResponseEntity.ok(authService.authentifier(dto));
    }
}