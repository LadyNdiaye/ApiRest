package sn.edu.isep.ApiRest.service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.edu.isep.ApiRest.dto.EtudiantRequestDto;
import sn.edu.isep.ApiRest.dto.EtudiantResponseDto;
import sn.edu.isep.ApiRest.entities.Etudiant;
import sn.edu.isep.ApiRest.exception.ApiException;
import sn.edu.isep.ApiRest.exception.ErrorCode;
import sn.edu.isep.ApiRest.repository.EtudiantRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;

    // ----- AJOUTER -----
    // Les contrôles (champs obligatoires, matricule/email déjà pris) sont faits en amont dans le contrôleur.
    @Transactional
    public EtudiantResponseDto ajouter(EtudiantRequestDto dto) {

        Etudiant etudiant = Etudiant.builder()
                .matricule(dto.getMatricule())
                .prenom(dto.getPrenom())
                .nom(dto.getNom())
                .email(dto.getEmail())
                .dateNaissance(dto.getDateNaissance())
                .lieuNaissance(dto.getLieuNaissance())
                .nationalite(dto.getNationalite())
                .build();

        Etudiant saved = etudiantRepository.save(etudiant);
        log.info("Etudiant créé avec succès, matricule='{}'", saved.getMatricule());

        return toResponseDto(saved);
    }

    // ----- MODIFIER -----
    @Transactional
    public EtudiantResponseDto modifier(Long id, EtudiantRequestDto dto) {

        Etudiant existant = etudiantRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        404,
                        ErrorCode.ETUDIANT_NOT_FOUND.getCode(),
                        "Aucun étudiant trouvé avec l'id " + id
                ));

        existant.setMatricule(dto.getMatricule());
        existant.setPrenom(dto.getPrenom());
        existant.setNom(dto.getNom());
        existant.setEmail(dto.getEmail());
        existant.setDateNaissance(dto.getDateNaissance());
        existant.setLieuNaissance(dto.getLieuNaissance());
        existant.setNationalite(dto.getNationalite());

        Etudiant updated = etudiantRepository.save(existant);
        log.info("Etudiant id={} modifié avec succès.", id);

        return toResponseDto(updated);
    }

    // ----- SUPPRIMER -----
    @Transactional
    public void supprimer(Long id) {
        if (!etudiantRepository.existsById(id)) {
            throw new ApiException(
                    404,
                    ErrorCode.ETUDIANT_NOT_FOUND.getCode(),
                    "Aucun étudiant trouvé avec l'id " + id
            );
        }
        etudiantRepository.deleteById(id);
        log.info("Etudiant id={} supprimé avec succès.", id);
    }

    // ----- RECHERCHER PAR ID -----
    public EtudiantResponseDto rechercher(Long id) {
        Etudiant etudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        404,
                        ErrorCode.ETUDIANT_NOT_FOUND.getCode(),
                        "Aucun étudiant trouvé avec l'id " + id
                ));
        return toResponseDto(etudiant);
    }

    // ----- LISTER -----
    public List<EtudiantResponseDto> lister() {
        return etudiantRepository.findAll()
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    // ----- BONUS : recherche par matricule -----
    public EtudiantResponseDto rechercherParMatricule(String matricule) {
        Etudiant etudiant = etudiantRepository.findByMatricule(matricule)
                .orElseThrow(() -> new ApiException(
                        404,
                        ErrorCode.ETUDIANT_NOT_FOUND.getCode(),
                        "Aucun étudiant trouvé avec le matricule " + matricule
                ));
        return toResponseDto(etudiant);
    }

    // ----- BONUS : tri par nom -----
    public List<EtudiantResponseDto> listerTriParNom() {
        return etudiantRepository.findAllByOrderByNomAsc()
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    // ----- Vérifications exposées pour le contrôleur (section VII du sujet) -----
    public boolean matriculeExiste(String matricule) {
        return etudiantRepository.existsByMatricule(matricule);
    }

    public boolean emailExiste(String email) {
        return etudiantRepository.existsByEmail(email);
    }

    // ----- Conversion Entity -> ResponseDto -----
    private EtudiantResponseDto toResponseDto(Etudiant etudiant) {
        return EtudiantResponseDto.builder()
                .id(etudiant.getId())
                .matricule(etudiant.getMatricule())
                .prenom(etudiant.getPrenom())
                .nom(etudiant.getNom())
                .email(etudiant.getEmail())
                .dateNaissance(etudiant.getDateNaissance())
                .lieuNaissance(etudiant.getLieuNaissance())
                .nationalite(etudiant.getNationalite())
                .build();
    }
}