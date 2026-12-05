package com.inptic.ecotourisme.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Entity
@Table(name = "tarif")
public class Tarif {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Circuit circuit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategorieTarif categorie;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal prix;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Circuit getCircuit() { return circuit; }
    public void setCircuit(Circuit circuit) { this.circuit = circuit; }
    public CategorieTarif getCategorie() { return categorie; }
    public void setCategorie(CategorieTarif categorie) { this.categorie = categorie; }
    public BigDecimal getPrix() { return prix; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }

}
