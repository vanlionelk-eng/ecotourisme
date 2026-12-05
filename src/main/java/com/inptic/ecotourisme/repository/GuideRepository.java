package com.inptic.ecotourisme.repository;

import com.inptic.ecotourisme.entity.Guide;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GuideRepository extends JpaRepository<Guide, Long> {
    List<Guide> findAllByOrderByNomAsc();
}
