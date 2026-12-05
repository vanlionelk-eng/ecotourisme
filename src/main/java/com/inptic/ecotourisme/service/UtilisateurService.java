package com.inptic.ecotourisme.service;

import com.inptic.ecotourisme.dto.InscriptionForm;
import com.inptic.ecotourisme.entity.Role;
import com.inptic.ecotourisme.entity.Utilisateur;
import com.inptic.ecotourisme.exception.BusinessException;
import com.inptic.ecotourisme.repository.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Utilisateur parUsername(String username) {
        return utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable."));
    }

    @Transactional(readOnly = true)
    public Utilisateur parId(Long id) {
        if (id == null) throw new BusinessException("Choisissez le client.");
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Client introuvable."));
    }

    @Transactional(readOnly = true)
    public List<Utilisateur> clients() {
        return utilisateurRepository.findByRoleOrderByNom(Role.CLIENT);
    }

    public Utilisateur inscrire(InscriptionForm form) {
        if (utilisateurRepository.existsByUsername(form.getUsername())) {
            throw new BusinessException("Ce nom d'utilisateur est déjà utilisé.");
        }
        Utilisateur u = new Utilisateur();
        u.setNom(form.getNom());
        u.setUsername(form.getUsername());
        u.setPassword(passwordEncoder.encode(form.getPassword()));
        u.setRole(Role.CLIENT);
        return utilisateurRepository.save(u);
    }
}
