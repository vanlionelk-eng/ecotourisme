package com.inptic.ecotourisme.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Entity
@Table(name = "circuit")
public class Circuit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(length = 1000)
    private String description;

    private int dureeJours;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Parc parc;

    private int capaciteMax;

    @OneToMany(mappedBy = "circuit", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Tarif> tarifs = new ArrayList<>();

    @OneToMany(mappedBy = "circuit")
    private List<Depart> departs = new ArrayList<>();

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
    public List<Tarif> getTarifs() { return tarifs; }
    public void setTarifs(List<Tarif> tarifs) { this.tarifs = tarifs; }
    public List<Depart> getDeparts() { return departs; }
    public void setDeparts(List<Depart> departs) { this.departs = departs; }

    public BigDecimal getPrixResident() { return prixPour(CategorieTarif.RESIDENT); }
    public BigDecimal getPrixNonResident() { return prixPour(CategorieTarif.NON_RESIDENT); }
    public BigDecimal prixPour(CategorieTarif categorie) {
        for (Tarif t : tarifs) {
            if (t.getCategorie() == categorie) return t.getPrix();
        }
        return null;
    }
}
