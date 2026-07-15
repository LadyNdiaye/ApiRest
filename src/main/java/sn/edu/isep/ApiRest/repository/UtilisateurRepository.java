package sn.edu.isep.ApiRest.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.isep.ApiRest.entities.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByEmail(String email);
    boolean existsByEmail(String email);

}
