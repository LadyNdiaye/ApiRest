package sn.edu.isep.ApiRest.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.isep.ApiRest.entities.Etudiant;

import java.util.List;
import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
    boolean existsByMatricule(String matricule);
    boolean existsByEmail(String email);

    Optional<Etudiant> findByMatricule(String matricule);

    List<Etudiant> findAllByOrderByNomAsc();
}