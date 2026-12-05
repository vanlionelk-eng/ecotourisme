package com.inptic.ecotourisme.service;

import com.inptic.ecotourisme.dto.ParticipantForm;
import com.inptic.ecotourisme.dto.ReservationForm;
import com.inptic.ecotourisme.entity.*;
import com.inptic.ecotourisme.exception.BusinessException;
import com.inptic.ecotourisme.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** F3 (réservation de groupe), F4 (calcul des tarifs) et F5 (acompte). Applique la règle R1. */
@Service
@Transactional
public class ReservationService {

    /** Acompte = 30 % du montant total. */
    private static final BigDecimal TAUX_ACOMPTE = new BigDecimal("0.30");

    private final ReservationRepository reservationRepository;
    private final DepartService departService;

    public ReservationService(ReservationRepository reservationRepository, DepartService departService) {
        this.reservationRepository = reservationRepository;
        this.departService = departService;
    }

    @Transactional(readOnly = true)
    public List<Reservation> lister(Utilisateur u) {
        if (u.getRole() == Role.CLIENT) {
            return reservationRepository.findByClientIdOrderByDateReservationDesc(u.getId());
        }
        return reservationRepository.findAllByOrderByDateReservationDesc();
    }

    @Transactional(readOnly = true)
    public Reservation trouverPourUtilisateur(Long id, Utilisateur u) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Réservation introuvable."));
        if (u.getRole() == Role.CLIENT && !r.getClient().getId().equals(u.getId())) {
            throw new BusinessException("Accès refusé à cette réservation.");
        }
        return r;
    }

    public Reservation creer(Utilisateur client, ReservationForm f) {
        Depart depart = departService.trouver(f.getDepartId());
        if (!depart.getDateDebut().isAfter(LocalDate.now())) {
            throw new BusinessException("Ce départ n'est plus ouvert à la réservation.");
        }
        List<ParticipantForm> parts = f.getParticipants();
        if (parts == null || parts.isEmpty()) {
            throw new BusinessException("Ajoutez au moins un participant.");
        }
        // R1 : le nombre de participants ne dépasse pas la capacité du départ
        long restantes = departService.placesRestantes(depart);
        if (parts.size() > restantes) {
            throw new BusinessException("Il ne reste que " + restantes + " place(s) sur ce départ (règle R1).");
        }
        Circuit circuit = depart.getCircuit();
        BigDecimal prixResident = circuit.getPrixResident();
        BigDecimal prixNonResident = circuit.getPrixNonResident();
        if (prixResident == null || prixNonResident == null) {
            throw new BusinessException("Les tarifs de ce circuit ne sont pas définis.");
        }

        Reservation r = new Reservation();
        r.setClient(client);
        r.setDepart(depart);
        r.setDateReservation(LocalDateTime.now());
        r.setStatut(StatutReservation.EN_ATTENTE);
        r.setAcomptePaye(false);

        BigDecimal total = BigDecimal.ZERO;
        for (ParticipantForm pf : parts) {
            Participant p = new Participant();
            p.setNom(pf.getNom());
            p.setPrenom(pf.getPrenom());
            p.setResident(pf.isResident());
            p.setPrixApplique(pf.isResident() ? prixResident : prixNonResident);
            p.setReservation(r);
            r.getParticipants().add(p);
            total = total.add(p.getPrixApplique());
        }
        r.setMontantTotal(total);
        r.setAcompte(total.multiply(TAUX_ACOMPTE).setScale(2, RoundingMode.HALF_UP));
        return reservationRepository.save(r);
    }

    /** F5 : enregistre le paiement (simulé) de l'acompte et confirme la réservation. */
    public Reservation payerAcompte(Long id, Utilisateur u) {
        Reservation r = trouverPourUtilisateur(id, u);
        if (r.getStatut() == StatutReservation.ANNULEE) {
            throw new BusinessException("Cette réservation est annulée.");
        }
        if (r.isAcomptePaye()) {
            throw new BusinessException("L'acompte est déjà payé.");
        }
        r.setAcomptePaye(true);
        r.setStatut(StatutReservation.CONFIRMEE);
        return reservationRepository.save(r);
    }

    public Reservation annuler(Long id, Utilisateur u) {
        Reservation r = trouverPourUtilisateur(id, u);
        if (r.getStatut() == StatutReservation.ANNULEE) {
            throw new BusinessException("Cette réservation est déjà annulée.");
        }
        if (!r.isAnnulable()) {
            throw new BusinessException("Une réservation ne peut plus être annulée une fois le départ commencé.");
        }
        r.setStatut(StatutReservation.ANNULEE);
        return reservationRepository.save(r);
    }
}
