package com.inptic.ecotourisme.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Entity
@Table(name = "reservation")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Utilisateur client;

    @ManyToOne(optional = false)
    private Depart depart;

    private LocalDateTime dateReservation;

    @Column(precision = 12, scale = 2)
    private BigDecimal montantTotal;

    @Column(precision = 12, scale = 2)
    private BigDecimal acompte;

    private boolean acomptePaye;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutReservation statut;

    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Participant> participants = new ArrayList<>();

    @OneToOne(mappedBy = "reservation")
    private Avis avis;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Utilisateur getClient() { return client; }
    public void setClient(Utilisateur client) { this.client = client; }
    public Depart getDepart() { return depart; }
    public void setDepart(Depart depart) { this.depart = depart; }
    public LocalDateTime getDateReservation() { return dateReservation; }
    public void setDateReservation(LocalDateTime dateReservation) { this.dateReservation = dateReservation; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }
    public BigDecimal getAcompte() { return acompte; }
    public void setAcompte(BigDecimal acompte) { this.acompte = acompte; }
    public boolean isAcomptePaye() { return acomptePaye; }
    public void setAcomptePaye(boolean acomptePaye) { this.acomptePaye = acomptePaye; }
    public StatutReservation getStatut() { return statut; }
    public void setStatut(StatutReservation statut) { this.statut = statut; }
    public List<Participant> getParticipants() { return participants; }
    public void setParticipants(List<Participant> participants) { this.participants = participants; }
    public Avis getAvis() { return avis; }
    public void setAvis(Avis avis) { this.avis = avis; }

    public String getDateReservationFr() { return dateReservation.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")); }
    public int getNombreParticipants() { return participants.size(); }
    public BigDecimal getResteAPayer() { return acomptePaye ? montantTotal.subtract(acompte) : montantTotal; }
    public boolean isTermine() { return LocalDate.now().isAfter(depart.getDateFin()); }
    public boolean isAnnulable() { return statut != StatutReservation.ANNULEE && depart.getDateDebut().isAfter(LocalDate.now()); }
    public boolean isAcompteDu() { return statut == StatutReservation.EN_ATTENTE && !acomptePaye; }
    public boolean isAvisPossible() { return statut == StatutReservation.CONFIRMEE && isTermine() && avis == null; }
}
