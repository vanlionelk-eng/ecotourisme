package com.inptic.ecotourisme.dto;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import com.inptic.ecotourisme.entity.Parc;

public class DepartForm {

    private Long id;

    @NotNull(message = "Choisissez un circuit.")
    private Long circuitId;

    @NotNull(message = "La date de départ est obligatoire.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private java.time.LocalDate dateDebut;

    @Min(value = 1, message = "La capacité doit être d'au moins 1.")
    private int capacite = 10;

    private Long guideId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCircuitId() { return circuitId; }
    public void setCircuitId(Long circuitId) { this.circuitId = circuitId; }
    public java.time.LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(java.time.LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }
    public Long getGuideId() { return guideId; }
    public void setGuideId(Long guideId) { this.guideId = guideId; }

}
