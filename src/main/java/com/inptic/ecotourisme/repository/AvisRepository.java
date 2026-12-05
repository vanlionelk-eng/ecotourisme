package com.inptic.ecotourisme.repository;

import com.inptic.ecotourisme.entity.Avis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AvisRepository extends JpaRepository<Avis, Long> {
    boolean existsByReservationId(Long reservationId);
    List<Avis> findByReservationDepartCircuitIdOrderByIdDesc(Long circuitId);
}
