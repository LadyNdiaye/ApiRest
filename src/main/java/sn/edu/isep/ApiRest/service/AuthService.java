package sn.edu.isep.ApiRest.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import sn.edu.isep.ApiRest.dto.AuthResponseDto;
import sn.edu.isep.ApiRest.dto.LoginRequestDto;
import sn.edu.isep.ApiRest.dto.RegisterRequestDto;
import sn.edu.isep.ApiRest.entities.Role;
import sn.edu.isep.ApiRest.entities.Utilisateur;
import sn.edu.isep.ApiRest.exception.ApiException;
import sn.edu.isep.ApiRest.exception.ErrorCode;
import sn.edu.isep.ApiRest.repository.UtilisateurRepository;
import sn.edu.isep.ApiRest.security.JwtUtil;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public void inscrire(RegisterRequestDto dto) {

        if (utilisateurRepository.existsByEmail(dto.getEmail())) {
            log.warn("Tentative d'inscription avec un email déjà existant : {}", dto.getEmail());
            throw new ApiException(409, ErrorCode.UTILISATEUR_EMAIL_EXISTS.getCode(),
                    "Cet email existe déjà.");
        }

        String motDePasseEncode = passwordEncoder.encode(dto.getMotDePasse());

        Utilisateur utilisateur = Utilisateur.builder()
                .nom(dto.getNom())
                .email(dto.getEmail())
                .motDePasse(motDePasseEncode) // bien le mot de passe encodé, pas dto.getMotDePasse()
                .role(Role.USER)
                .build();

        utilisateurRepository.save(utilisateur);
        log.info("Utilisateur inscrit avec succès, email='{}'", dto.getEmail());
    }

    public AuthResponseDto authentifier(LoginRequestDto dto) {

        Utilisateur utilisateur = utilisateurRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> {
                    log.error("Échec d'authentification : email introuvable '{}'", dto.getEmail());
                    return new ApiException(401, ErrorCode.AUTHENTIFICATION_INVALID.getCode(),
                            "Email ou mot de passe incorrect.");
                });

        if (!passwordEncoder.matches(dto.getMotDePasse(), utilisateur.getMotDePasse())) {
            log.error("Échec d'authentification : mot de passe incorrect pour '{}'", dto.getEmail());
            throw new ApiException(401, ErrorCode.AUTHENTIFICATION_INVALID.getCode(),
                    "Email ou mot de passe incorrect.");
        }

        String token = jwtUtil.generateToken(utilisateur.getEmail());
        log.info("Authentification réussie pour email='{}'", dto.getEmail());

        return AuthResponseDto.builder().token(token).build();
    }
}