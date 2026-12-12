package com.happytails.portal.repository;

import com.happytails.portal.entity.RescueCase;
import com.happytails.portal.entity.enums.RescueCaseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RescueCaseRepository extends JpaRepository<RescueCase, Long> {
    Page<RescueCase> findByReporterId(Long reporterId, Pageable pageable);

    Page<RescueCase> findByStatus(RescueCaseStatus status, Pageable pageable);
}
