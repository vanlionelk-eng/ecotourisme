package com.inptic.ecotourisme.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Entity
@Table(name = "participant")
public class Participant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    private boolean resident;

    @Column(precision = 12, scale = 2)
    private BigDecimal prixApplique;

    @ManyToOne(optional = false)
    private Reservation reservation;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public boolean isResident() { return resident; }
    public void setResident(boolean resident) { this.resident = resident; }
    public BigDecimal getPrixApplique() { return prixApplique; }
    public void setPrixApplique(BigDecimal prixApplique) { this.prixApplique = prixApplique; }
    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }

}
