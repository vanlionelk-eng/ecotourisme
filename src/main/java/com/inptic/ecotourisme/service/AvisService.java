package com.inptic.ecotourisme.service;

import com.inptic.ecotourisme.dto.AvisForm;
import com.inptic.ecotourisme.entity.Avis;
import com.inptic.ecotourisme.entity.Reservation;
import com.inptic.ecotourisme.entity.StatutReservation;
import com.inptic.ecotourisme.entity.Utilisateur;
import com.inptic.ecotourisme.exception.BusinessException;
import com.inptic.ecotourisme.repository.AvisRepository;
import com.inptic.ecotourisme.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** F7 : avis des clients après le circuit (règle R3). */
@Service
@Transactional
public class AvisService {

    private final AvisRepository avisRepository;
    private final ReservationRepository reservationRepository;

    public AvisService(AvisRepository avisRepository, ReservationRepository reservationRepository) {
        this.avisRepository = avisRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional(readOnly = true)
    public List<Avis> listerParCircuit(Long circuitId) {
        return avisRepository.findByReservationDepartCircuitIdOrderByIdDesc(circuitId);
    }

    @Transactional(readOnly = true)
    public Double moyenne(List<Avis> avis) {
        return avis.isEmpty() ? null : avis.stream().mapToInt(Avis::getNote).average().orElse(0);
    }

    @Transactional(readOnly = true)
    public Reservation reservationPourAvis(Utilisateur client, Long reservationId) {
        Reservation r = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new BusinessException("Réservation introuvable."));
        verifierPossible(client, r);
        return r;
    }

    public Avis ajouter(Utilisateur client, AvisForm f) {
        Reservation r = reservationPourAvis(client, f.getReservationId());
        Avis a = new Avis();
        a.setReservation(r);
        a.setNote(f.getNote());
        a.setCommentaire(f.getCommentaire());
        a.setDateAvis(LocalDate.now());
        return avisRepository.save(a);
    }

    private void verifierPossible(Utilisateur client, Reservation r) {
        if (!r.getClient().getId().equals(client.getId())) {
            throw new BusinessException("Vous ne pouvez donner un avis que sur vos propres réservations.");
        }
        if (r.getStatut() != StatutReservation.CONFIRMEE) {
            throw new BusinessException("Seules les réservations confirmées peuvent recevoir un avis.");
        }
        if (!r.isTermine()) {
            throw new BusinessException("Un avis n'est possible qu'après la date du circuit (règle R3).");
        }
        if (avisRepository.existsByReservationId(r.getId())) {
            throw new BusinessException("Vous avez déjà donné un avis pour cette réservation.");
        }
    }
}
