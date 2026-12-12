package com.happytails.portal.repository;

import com.happytails.portal.entity.EmergencyCase;
import com.happytails.portal.entity.enums.EmergencyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EmergencyCaseRepository extends JpaRepository<EmergencyCase, Long>, JpaSpecificationExecutor<EmergencyCase> {

    Page<EmergencyCase> findByStatusOrderByCreatedAtDesc(EmergencyStatus status, Pageable pageable);
}
