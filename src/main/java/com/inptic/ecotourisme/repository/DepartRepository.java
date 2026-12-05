package com.inptic.ecotourisme.repository;

import com.inptic.ecotourisme.entity.Depart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DepartRepository extends JpaRepository<Depart, Long> {

    List<Depart> findAllByOrderByDateDebutAsc();

    List<Depart> findByDateDebutBetweenOrderByDateDebutAsc(LocalDate debut, LocalDate fin);

    List<Depart> findByDateDebutGreaterThanOrderByDateDebutAsc(LocalDate date);

    List<Depart> findByCircuitIdAndDateDebutGreaterThanOrderByDateDebutAsc(Long circuitId, LocalDate date);

    List<Depart> findByGuideIdOrderByDateDebutAsc(Long guideId);

    long countByGuideId(Long guideId);

    /** Règle R2 : nombre d'autres départs du même guide dont les dates chevauchent [debut, fin]. */
    @Query("select count(d) from Depart d where d.guide.id = :guideId and d.id <> :departId "
            + "and d.dateDebut <= :fin and d.dateFin >= :debut")
    long countChevauchements(@Param("guideId") Long guideId, @Param("departId") Long departId,
                             @Param("debut") LocalDate debut, @Param("fin") LocalDate fin);
}
