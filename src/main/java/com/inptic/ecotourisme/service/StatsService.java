package com.inptic.ecotourisme.service;

import com.inptic.ecotourisme.dto.StatParc;
import com.inptic.ecotourisme.entity.Parc;
import com.inptic.ecotourisme.entity.StatutReservation;
import com.inptic.ecotourisme.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** E2 : statistiques de fréquentation par parc. */
@Service
@Transactional(readOnly = true)
public class StatsService {

    private final ReservationRepository reservationRepository;

    public StatsService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public List<StatParc> parParc() {
        Map<Parc, StatParc> map = new LinkedHashMap<>();
        for (Parc p : Parc.values()) {
            StatParc s = new StatParc();
            s.setParc(p);
            map.put(p, s);
        }
        for (Object[] row : reservationRepository.participantsParParc(StatutReservation.ANNULEE)) {
            map.get((Parc) row[0]).setParticipants((Long) row[1]);
        }
        for (Object[] row : reservationRepository.reservationsParParc(StatutReservation.ANNULEE)) {
            map.get((Parc) row[0]).setReservations((Long) row[1]);
        }
        return new ArrayList<>(map.values());
    }
}
