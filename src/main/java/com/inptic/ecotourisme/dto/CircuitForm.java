package com.inptic.ecotourisme.dto;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import com.inptic.ecotourisme.entity.Parc;

public class CircuitForm {

    private Long id;

    @NotBlank(message = "Le nom du circuit est obligatoire.")
    private String nom;

    private String description;

    @Min(value = 1, message = "La durée doit être d'au moins 1 jour.")
    private int dureeJours = 1;

    @NotNull(message = "Choisissez un parc.")
    private Parc parc;

    @Min(value = 1, message = "La capacité doit être d'au moins 1 personne.")
    private int capaciteMax = 10;

    @NotNull(message = "Le tarif résident est obligatoire.")
    @DecimalMin(value = "0.0", message = "Le tarif résident doit être positif.")
    private BigDecimal prixResident;

    @NotNull(message = "Le tarif non résident est obligatoire.")
    @DecimalMin(value = "0.0", message = "Le tarif non résident doit être positif.")
    private BigDecimal prixNonResident;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getDureeJours() { return dureeJours; }
    public void setDureeJours(int dureeJours) { this.dureeJours = dureeJours; }
    public Parc getParc() { return parc; }
    public void setParc(Parc parc) { this.parc = parc; }
    public int getCapaciteMax() { return capaciteMax; }
    public void setCapaciteMax(int capaciteMax) { this.capaciteMax = capaciteMax; }
    public BigDecimal getPrixResident() { return prixResident; }
    public void setPrixResident(BigDecimal prixResident) { this.prixResident = prixResident; }
    public BigDecimal getPrixNonResident() { return prixNonResident; }
    public void setPrixNonResident(BigDecimal prixNonResident) { this.prixNonResident = prixNonResident; }

}
