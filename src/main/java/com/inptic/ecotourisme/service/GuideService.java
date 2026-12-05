package com.inptic.ecotourisme.service;

import com.inptic.ecotourisme.dto.GuideForm;
import com.inptic.ecotourisme.entity.Guide;
import com.inptic.ecotourisme.entity.Role;
import com.inptic.ecotourisme.entity.Utilisateur;
import com.inptic.ecotourisme.exception.BusinessException;
import com.inptic.ecotourisme.repository.DepartRepository;
import com.inptic.ecotourisme.repository.GuideRepository;
import com.inptic.ecotourisme.repository.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GuideService {

    private final GuideRepository guideRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final DepartRepository departRepository;
    private final PasswordEncoder passwordEncoder;

    public GuideService(GuideRepository guideRepository, UtilisateurRepository utilisateurRepository,
                        DepartRepository departRepository, PasswordEncoder passwordEncoder) {
        this.guideRepository = guideRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.departRepository = departRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Guide> lister() {
        return guideRepository.findAllByOrderByNomAsc();
    }

    /** Crée le guide et son compte de connexion (rôle GUIDE). */
    public Guide creer(GuideForm f) {
        if (utilisateurRepository.existsByUsername(f.getUsername())) {
            throw new BusinessException("Ce nom d'utilisateur est déjà utilisé.");
        }
        Guide g = new Guide();
        g.setNom(f.getNom());
        g.setPrenom(f.getPrenom());
        g.setTelephone(f.getTelephone());
        g = guideRepository.save(g);

        Utilisateur u = new Utilisateur();
        u.setUsername(f.getUsername());
        u.setPassword(passwordEncoder.encode(f.getPassword()));
        u.setNom(g.getNomComplet());
        u.setRole(Role.GUIDE);
        u.setGuide(g);
        utilisateurRepository.save(u);
        return g;
    }

    public void supprimer(Long id) {
        Guide g = guideRepository.findById(id).orElseThrow(() -> new BusinessException("Guide introuvable."));
        if (departRepository.countByGuideId(id) > 0) {
            throw new BusinessException("Impossible de supprimer un guide affecté à des départs.");
        }
        utilisateurRepository.findByGuideId(id).ifPresent(utilisateurRepository::delete);
        guideRepository.delete(g);
    }
}
