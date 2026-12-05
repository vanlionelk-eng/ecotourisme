package com.inptic.ecotourisme.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Entity
@Table(name = "depart")
public class Depart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Circuit circuit;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    private int capacite;

    @ManyToOne
    private Guide guide;

    @OneToMany(mappedBy = "depart")
    private List<Reservation> reservations = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Circuit getCircuit() { return circuit; }
    public void setCircuit(Circuit circuit) { this.circuit = circuit; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }
    public Guide getGuide() { return guide; }
    public void setGuide(Guide guide) { this.guide = guide; }
    public List<Reservation> getReservations() { return reservations; }
    public void setReservations(List<Reservation> reservations) { this.reservations = reservations; }

    private static final DateTimeFormatter FR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public String getLibelle() { return circuit.getNom() + " — " + dateDebut.format(FR); }
    public String getDateDebutFr() { return dateDebut.format(FR); }
    public String getDateFinFr() { return dateFin.format(FR); }
    public String getSaison() {
        int m = dateDebut.getMonthValue();
        if (m >= 6 && m <= 9) return "Grande saison sèche";
        if (m == 12 || m <= 2) return "Petite saison sèche";
        return "Saison des pluies";
    }
}
