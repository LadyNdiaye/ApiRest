package sn.edu.isep.ApiRest.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.edu.isep.ApiRest.dto.EtudiantRequestDto;
import sn.edu.isep.ApiRest.dto.EtudiantResponseDto;
import sn.edu.isep.ApiRest.exception.ApiException;
import sn.edu.isep.ApiRest.exception.ErrorCode;
import sn.edu.isep.ApiRest.service.EtudiantService;

import java.util.List;

@Tag(name = "Étudiants", description = "Gestion des étudiants (CRUD)")
@RestController
@RequestMapping("/etudiants")
@RequiredArgsConstructor
public class EtudiantController {

    private final EtudiantService etudiantService;


    @Operation(
            summary = "Ajouter un nouvel étudiant",
            description = "Crée un étudiant après vérification des champs obligatoires et de l'unicité du matricule/email."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Étudiant créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Champ obligatoire manquant"),
            @ApiResponse(responseCode = "409", description = "Matricule ou email déjà existant")
    })
    @PostMapping("/ajouter")
    public ResponseEntity<EtudiantResponseDto> ajouter(@RequestBody EtudiantRequestDto dto) {

        validerChampsObligatoires(dto);

        if (etudiantService.matriculeExiste(dto.getMatricule())) {
            throw new ApiException(409, ErrorCode.ETUDIANT_MATRICULE_EXISTS.getCode(),
                    "Le matricule '" + dto.getMatricule() + "' existe déjà.");
        }
        if (etudiantService.emailExiste(dto.getEmail())) {
            throw new ApiException(409, ErrorCode.ETUDIANT_EMAIL_EXISTS.getCode(),
                    "L'email '" + dto.getEmail() + "' existe déjà.");
        }

        EtudiantResponseDto created = etudiantService.ajouter(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }


    @Operation(
            summary = "Lister tous les étudiants",
            description = "Retourne la liste complète des étudiants enregistrés."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    })
    @GetMapping("/lister")
    public ResponseEntity<List<EtudiantResponseDto>> lister() {
        return ResponseEntity.ok(etudiantService.lister());
    }


    @Operation(
            summary = "Rechercher un étudiant par son id",
            description = "Retourne les informations d'un étudiant à partir de son identifiant "
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Étudiant trouvé"),
            @ApiResponse(responseCode = "404", description = "Étudiant introuvable")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EtudiantResponseDto> rechercher(
            @Parameter(description = "Identifiant technique de l'étudiant") @PathVariable Long id) {
        return ResponseEntity.ok(etudiantService.rechercher(id));
    }


    @Operation(
            summary = "Modifier un étudiant",
            description = "Met à jour les informations d'un étudiant existant après vérification des champs et de l'unicité du matricule/email."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Étudiant modifié avec succès"),
            @ApiResponse(responseCode = "400", description = "Champ obligatoire manquant"),
            @ApiResponse(responseCode = "404", description = "Étudiant introuvable"),
            @ApiResponse(responseCode = "409", description = "Matricule ou email déjà existant")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EtudiantResponseDto> modifier(
            @Parameter(description = "Identifiant technique de l'étudiant") @PathVariable Long id,
            @RequestBody EtudiantRequestDto dto) {

        validerChampsObligatoires(dto);

        EtudiantResponseDto actuel = etudiantService.rechercher(id); // lève 404 si absent

        if (!actuel.getMatricule().equals(dto.getMatricule())
                && etudiantService.matriculeExiste(dto.getMatricule())) {
            throw new ApiException(409, ErrorCode.ETUDIANT_MATRICULE_EXISTS.getCode(),
                    "Le matricule '" + dto.getMatricule() + "' existe déjà.");
        }
        if (!actuel.getEmail().equals(dto.getEmail())
                && etudiantService.emailExiste(dto.getEmail())) {
            throw new ApiException(409, ErrorCode.ETUDIANT_EMAIL_EXISTS.getCode(),
                    "L'email '" + dto.getEmail() + "' existe déjà.");
        }

        EtudiantResponseDto updated = etudiantService.modifier(id, dto);
        return ResponseEntity.ok(updated);
    }


    @Operation(
            summary = "Supprimer un étudiant",
            description = "Supprime un étudiant à partir de son identifiant technique."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Étudiant supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Étudiant introuvable")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(
            @Parameter(description = "Identifiant technique de l'étudiant") @PathVariable Long id) {
        etudiantService.supprimer(id); // lève 404 si absent
        return ResponseEntity.noContent().build();
    }


    @Operation(
            summary = "Rechercher un étudiant par matricule (bonus)",
            description = "Retourne les informations d'un étudiant à partir de son matricule."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Étudiant trouvé"),
            @ApiResponse(responseCode = "404", description = "Étudiant introuvable")
    })
    @GetMapping("/matricule/{matricule}")
    public ResponseEntity<EtudiantResponseDto> rechercherParMatricule(
            @Parameter(description = "Matricule de l'étudiant") @PathVariable String matricule) {
        return ResponseEntity.ok(etudiantService.rechercherParMatricule(matricule));
    }


    @Operation(
            summary = "Lister les étudiants triés par nom (bonus)",
            description = "Retourne la liste des étudiants triée par nom en ordre alphabétique."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste triée récupérée avec succès")
    })
    @GetMapping("/tri")
    public ResponseEntity<List<EtudiantResponseDto>> listerTrie() {
        return ResponseEntity.ok(etudiantService.listerTriParNom());
    }


    private void validerChampsObligatoires(EtudiantRequestDto dto) {
        if (dto.getMatricule() == null || dto.getMatricule().isBlank()) {
            throw new ApiException(400, ErrorCode.ETUDIANT_INVALID_DATA.getCode(),
                    "Le matricule est obligatoire.");
        }
        if (dto.getPrenom() == null || dto.getPrenom().isBlank()) {
            throw new ApiException(400, ErrorCode.ETUDIANT_INVALID_DATA.getCode(),
                    "Le prénom est obligatoire.");
        }
        if (dto.getNom() == null || dto.getNom().isBlank()) {
            throw new ApiException(400, ErrorCode.ETUDIANT_INVALID_DATA.getCode(),
                    "Le nom est obligatoire.");
        }
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new ApiException(400, ErrorCode.ETUDIANT_INVALID_DATA.getCode(),
                    "L'email est obligatoire.");
        }
        if (dto.getDateNaissance() == null) {
            throw new ApiException(400, ErrorCode.ETUDIANT_INVALID_DATA.getCode(),
                    "La date de naissance est obligatoire.");
        }
        if (dto.getLieuNaissance() == null || dto.getLieuNaissance().isBlank()) {
            throw new ApiException(400, ErrorCode.ETUDIANT_INVALID_DATA.getCode(),
                    "Le lieu de naissance est obligatoire.");
        }
        if (dto.getNationalite() == null || dto.getNationalite().isBlank()) {
            throw new ApiException(400, ErrorCode.ETUDIANT_INVALID_DATA.getCode(),
                    "La nationalité est obligatoire.");
        }
    }
}