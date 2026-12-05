package com.inptic.ecotourisme.repository;

import com.inptic.ecotourisme.entity.Reservation;
import com.inptic.ecotourisme.entity.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByClientIdOrderByDateReservationDesc(Long clientId);

    List<Reservation> findAllByOrderByDateReservationDesc();

    @Query("select count(p) from Participant p where p.reservation.depart.id = :departId "
            + "and p.reservation.statut <> :statut")
    long compterParticipants(@Param("departId") Long departId, @Param("statut") StatutReservation statut);

    /** Participants inscrits sur un départ (réservations annulées exclues). */
    default long countParticipantsActifs(Long departId) {
        return compterParticipants(departId, StatutReservation.ANNULEE);
    }

    @Query("select c.parc, count(p) from Participant p join p.reservation r join r.depart d join d.circuit c "
            + "where r.statut <> :statut group by c.parc")
    List<Object[]> participantsParParc(@Param("statut") StatutReservation statut);

    @Query("select c.parc, count(r) from Reservation r join r.depart d join d.circuit c "
            + "where r.statut <> :statut group by c.parc")
    List<Object[]> reservationsParParc(@Param("statut") StatutReservation statut);
}
