package com.inptic.ecotourisme.service;

import com.inptic.ecotourisme.dto.DepartForm;
import com.inptic.ecotourisme.entity.Circuit;
import com.inptic.ecotourisme.entity.Depart;
import com.inptic.ecotourisme.entity.Guide;
import com.inptic.ecotourisme.exception.BusinessException;
import com.inptic.ecotourisme.repository.DepartRepository;
import com.inptic.ecotourisme.repository.GuideRepository;
import com.inptic.ecotourisme.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** F2 (planification des départs / calendrier) et F6 (affectation des guides, règle R2). */
@Service
@Transactional
public class DepartService {

    private final DepartRepository departRepository;
    private final CircuitService circuitService;
    private final GuideRepository guideRepository;
    private final ReservationRepository reservationRepository;

    public DepartService(DepartRepository departRepository, CircuitService circuitService,
                         GuideRepository guideRepository, ReservationRepository reservationRepository) {
        this.departRepository = departRepository;
        this.circuitService = circuitService;
        this.guideRepository = guideRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional(readOnly = true)
    public Depart trouver(Long id) {
        return departRepository.findById(id).orElseThrow(() -> new BusinessException("Départ introuvable."));
    }

    @Transactional(readOnly = true)
    public List<Depart> lister(YearMonth mois) {
        if (mois == null) return departRepository.findAllByOrderByDateDebutAsc();
        return departRepository.findByDateDebutBetweenOrderByDateDebutAsc(mois.atDay(1), mois.atEndOfMonth());
    }

    @Transactional(readOnly = true)
    public List<Depart> prochains() {
        return departRepository.findByDateDebutGreaterThanOrderByDateDebutAsc(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<Depart> prochainsDuCircuit(Long circuitId) {
        return departRepository.findByCircuitIdAndDateDebutGreaterThanOrderByDateDebutAsc(circuitId, LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<Depart> duGuide(Long guideId) {
        return departRepository.findByGuideIdOrderByDateDebutAsc(guideId);
    }

    @Transactional(readOnly = true)
    public long placesRestantes(Depart d) {
        return d.getCapacite() - reservationRepository.countParticipantsActifs(d.getId());
    }

    @Transactional(readOnly = true)
    public Map<Long, Long> placesRestantes(List<Depart> departs) {
        Map<Long, Long> map = new HashMap<>();
        for (Depart d : departs) map.put(d.getId(), placesRestantes(d));
        return map;
    }

    @Transactional(readOnly = true)
    public Map<Long, Long> inscrits(List<Depart> departs) {
        Map<Long, Long> map = new HashMap<>();
        for (Depart d : departs) map.put(d.getId(), reservationRepository.countParticipantsActifs(d.getId()));
        return map;
    }

    public Depart enregistrer(DepartForm f) {
        Circuit circuit = circuitService.trouver(f.getCircuitId());
        if (f.getCapacite() > circuit.getCapaciteMax()) {
            throw new BusinessException("La capacité du départ ne peut pas dépasser celle du circuit ("
                    + circuit.getCapaciteMax() + " places).");
        }
        Depart d;
        if (f.getId() == null) {
            if (!f.getDateDebut().isAfter(LocalDate.now())) {
                throw new BusinessException("La date de départ doit être dans le futur.");
            }
            d = new Depart();
        } else {
            d = trouver(f.getId());
            long inscrits = reservationRepository.countParticipantsActifs(d.getId());
            if (f.getCapacite() < inscrits) {
                throw new BusinessException("Impossible : " + inscrits
                        + " participants sont déjà inscrits sur ce départ.");
            }
        }
        LocalDate fin = f.getDateDebut().plusDays(circuit.getDureeJours() - 1L);

        Guide guide = null;
        if (f.getGuideId() != null) {
            guide = guideRepository.findById(f.getGuideId())
                    .orElseThrow(() -> new BusinessException("Guide introuvable."));
            long conflits = departRepository.countChevauchements(guide.getId(),
                    d.getId() == null ? -1L : d.getId(), f.getDateDebut(), fin);
            if (conflits > 0) {
                throw new BusinessException("Le guide " + guide.getNomComplet()
                        + " est déjà affecté à un autre départ sur ces dates (règle R2).");
            }
        }
        d.setCircuit(circuit);
        d.setDateDebut(f.getDateDebut());
        d.setDateFin(fin);
        d.setCapacite(f.getCapacite());
        d.setGuide(guide);
        return departRepository.save(d);
    }

    public void supprimer(Long id) {
        Depart d = trouver(id);
        if (!d.getReservations().isEmpty()) {
            throw new BusinessException("Impossible de supprimer un départ qui a des réservations.");
        }
        departRepository.delete(d);
    }

    @Transactional(readOnly = true)
    public DepartForm versForm(Depart d) {
        DepartForm f = new DepartForm();
        f.setId(d.getId());
        f.setCircuitId(d.getCircuit().getId());
        f.setDateDebut(d.getDateDebut());
        f.setCapacite(d.getCapacite());
        f.setGuideId(d.getGuide() == null ? null : d.getGuide().getId());
        return f;
    }
}
