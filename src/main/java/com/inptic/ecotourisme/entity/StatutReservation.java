package com.inptic.ecotourisme.entity;

public enum StatutReservation {
    EN_ATTENTE("En attente d'acompte"),
    CONFIRMEE("Confirmée"),
    ANNULEE("Annulée");

    private final String libelle;

    StatutReservation(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }
}
