package com.inptic.ecotourisme.dto;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import com.inptic.ecotourisme.entity.Parc;

public class ParticipantForm {

    @NotBlank(message = "Le nom du participant est obligatoire.")
    private String nom;

    @NotBlank(message = "Le prénom du participant est obligatoire.")
    private String prenom;

    private boolean resident;

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public boolean isResident() { return resident; }
    public void setResident(boolean resident) { this.resident = resident; }

}
