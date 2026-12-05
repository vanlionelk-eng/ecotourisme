package com.inptic.ecotourisme.repository;

import com.inptic.ecotourisme.entity.Role;
import com.inptic.ecotourisme.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByUsername(String username);
    boolean existsByUsername(String username);
    List<Utilisateur> findByRoleOrderByNom(Role role);
    Optional<Utilisateur> findByGuideId(Long guideId);
}
