package com.inptic.ecotourisme.config;

import com.inptic.ecotourisme.entity.*;
import com.inptic.ecotourisme.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Données de démonstration, insérées uniquement si la base est vide.
 * Comptes de test (à changer en production) : admin / agent / guide1 / guide2 / client1 / client2.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final GuideRepository guideRepository;
    private final CircuitRepository circuitRepository;
    private final DepartRepository departRepository;
    private final ReservationRepository reservationRepository;
    private final PasswordEncoder encoder;

    public DataInitializer(UtilisateurRepository utilisateurRepository, GuideRepository guideRepository,
                           CircuitRepository circuitRepository, DepartRepository departRepository,
                           ReservationRepository reservationRepository, PasswordEncoder encoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.guideRepository = guideRepository;
        this.circuitRepository = circuitRepository;
        this.departRepository = departRepository;
        this.reservationRepository = reservationRepository;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (utilisateurRepository.count() > 0) return;

        Guide g1 = guide("Ndong", "Pierre", "+241 060 00 00 01");
        Guide g2 = guide("Mboumba", "Sandrine", "+241 060 00 00 02");

        utilisateur("admin", "admin123", "Administrateur", Role.ADMIN, null);
        utilisateur("agent", "agent123", "Agent de l'agence", Role.AGENT, null);
        utilisateur("guide1", "guide123", g1.getNomComplet(), Role.GUIDE, g1);
        utilisateur("guide2", "guide123", g2.getNomComplet(), Role.GUIDE, g2);
        Utilisateur client1 = utilisateur("client1", "client123", "Marie Obame", Role.CLIENT, null);
        utilisateur("client2", "client123", "Jean Ondo", Role.CLIENT, null);

        Circuit loango = circuit("Loango : lagune et plage",
                "Safari en pirogue sur la lagune, observation des hippopotames de mer et des éléphants sur la plage.",
                3, Parc.LOANGO, 12, "35000", "90000");
        Circuit lope = circuit("Lopé : savane et forêt",
                "Randonnées en savane, observation des mandrills et visite des sites archéologiques.",
                4, Parc.LOPE, 10, "45000", "120000");
        Circuit ivindo = circuit("Ivindo : chutes et forêt primaire",
                "Expédition vers les chutes de Kongou et immersion en forêt primaire.",
                5, Parc.IVINDO, 8, "50000", "150000");

        LocalDate today = LocalDate.now();
        depart(loango, today.plusDays(21), 12, g1);
        depart(loango, today.plusDays(60), 12, null);
        depart(lope, today.plusDays(35), 10, g2);
        depart(lope, today.plusDays(90), 10, null);
        depart(ivindo, today.plusDays(45), 8, g1);
        Depart passe = depart(lope, today.minusDays(15), 10, g2);

        // Réservation d'un départ déjà terminé : permet de tester l'avis (F7 / R3) avec client1
        Reservation r = new Reservation();
        r.setClient(client1);
        r.setDepart(passe);
        r.setDateReservation(LocalDateTime.now().minusDays(40));
        r.setStatut(StatutReservation.CONFIRMEE);
        r.setAcomptePaye(true);
        r.getParticipants().add(participant(r, "Obame", "Marie", true, lope.getPrixResident()));
        r.getParticipants().add(participant(r, "Obame", "Paul", false, lope.getPrixNonResident()));
        BigDecimal total = lope.getPrixResident().add(lope.getPrixNonResident());
        r.setMontantTotal(total);
        r.setAcompte(total.multiply(new BigDecimal("0.30")).setScale(2, java.math.RoundingMode.HALF_UP));
        reservationRepository.save(r);
    }

    private Participant participant(Reservation r, String nom, String prenom, boolean resident, BigDecimal prix) {
        Participant p = new Participant();
        p.setNom(nom);
        p.setPrenom(prenom);
        p.setResident(resident);
        p.setPrixApplique(prix);
        p.setReservation(r);
        return p;
    }

    private Guide guide(String nom, String prenom, String tel) {
        Guide g = new Guide();
        g.setNom(nom);
        g.setPrenom(prenom);
        g.setTelephone(tel);
        return guideRepository.save(g);
    }

    private Utilisateur utilisateur(String username, String password, String nom, Role role, Guide guide) {
        Utilisateur u = new Utilisateur();
        u.setUsername(username);
        u.setPassword(encoder.encode(password));
        u.setNom(nom);
        u.setRole(role);
        u.setGuide(guide);
        return utilisateurRepository.save(u);
    }

    private Circuit circuit(String nom, String description, int duree, Parc parc, int capacite,
                            String prixResident, String prixNonResident) {
        Circuit c = new Circuit();
        c.setNom(nom);
        c.setDescription(description);
        c.setDureeJours(duree);
        c.setParc(parc);
        c.setCapaciteMax(capacite);
        c.getTarifs().add(tarif(c, CategorieTarif.RESIDENT, prixResident));
        c.getTarifs().add(tarif(c, CategorieTarif.NON_RESIDENT, prixNonResident));
        return circuitRepository.save(c);
    }

    private Tarif tarif(Circuit c, CategorieTarif categorie, String prix) {
        Tarif t = new Tarif();
        t.setCircuit(c);
        t.setCategorie(categorie);
        t.setPrix(new BigDecimal(prix));
        return t;
    }

    private Depart depart(Circuit c, LocalDate debut, int capacite, Guide guide) {
        Depart d = new Depart();
        d.setCircuit(c);
        d.setDateDebut(debut);
        d.setDateFin(debut.plusDays(c.getDureeJours() - 1L));
        d.setCapacite(capacite);
        d.setGuide(guide);
        return departRepository.save(d);
    }
}
