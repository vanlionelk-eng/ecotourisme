package com.inptic.ecotourisme.service;

import com.inptic.ecotourisme.dto.CircuitForm;
import com.inptic.ecotourisme.entity.CategorieTarif;
import com.inptic.ecotourisme.entity.Circuit;
import com.inptic.ecotourisme.entity.Tarif;
import com.inptic.ecotourisme.exception.BusinessException;
import com.inptic.ecotourisme.repository.CircuitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** F1 (gestion des circuits) et F4 (tarifs résident / non résident). */
@Service
@Transactional
public class CircuitService {

    private final CircuitRepository circuitRepository;

    public CircuitService(CircuitRepository circuitRepository) {
        this.circuitRepository = circuitRepository;
    }

    @Transactional(readOnly = true)
    public List<Circuit> lister() {
        return circuitRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Circuit trouver(Long id) {
        return circuitRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Circuit introuvable."));
    }

    public Circuit enregistrer(CircuitForm f) {
        Circuit c = f.getId() == null ? new Circuit() : trouver(f.getId());
        c.setNom(f.getNom());
        c.setDescription(f.getDescription());
        c.setDureeJours(f.getDureeJours());
        c.setParc(f.getParc());
        c.setCapaciteMax(f.getCapaciteMax());
        majTarif(c, CategorieTarif.RESIDENT, f.getPrixResident());
        majTarif(c, CategorieTarif.NON_RESIDENT, f.getPrixNonResident());
        return circuitRepository.save(c);
    }

    private void majTarif(Circuit c, CategorieTarif categorie, BigDecimal prix) {
        Tarif t = c.getTarifs().stream().filter(x -> x.getCategorie() == categorie).findFirst().orElse(null);
        if (t == null) {
            t = new Tarif();
            t.setCategorie(categorie);
            t.setCircuit(c);
            c.getTarifs().add(t);
        }
        t.setPrix(prix);
    }

    public void supprimer(Long id) {
        Circuit c = trouver(id);
        if (!c.getDeparts().isEmpty()) {
            throw new BusinessException("Impossible de supprimer un circuit qui possède des départs.");
        }
        circuitRepository.delete(c);
    }

    @Transactional(readOnly = true)
    public CircuitForm versForm(Circuit c) {
        CircuitForm f = new CircuitForm();
        f.setId(c.getId());
        f.setNom(c.getNom());
        f.setDescription(c.getDescription());
        f.setDureeJours(c.getDureeJours());
        f.setParc(c.getParc());
        f.setCapaciteMax(c.getCapaciteMax());
        f.setPrixResident(c.getPrixResident());
        f.setPrixNonResident(c.getPrixNonResident());
        return f;
    }
}
