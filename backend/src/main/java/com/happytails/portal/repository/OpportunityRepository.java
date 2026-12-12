package com.happytails.portal.repository;

import com.happytails.portal.entity.Opportunity;
import com.happytails.portal.entity.enums.OpportunityStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface OpportunityRepository extends JpaRepository<Opportunity, Long>, JpaSpecificationExecutor<Opportunity> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Opportunity o WHERE o.id = :id")
    Optional<Opportunity> findByIdWithLock(@Param("id") Long id);

    Page<Opportunity> findByStatusAndStartDateTimeAfter(OpportunityStatus status, LocalDateTime now, Pageable pageable);

    Page<Opportunity> findByStatus(OpportunityStatus status, Pageable pageable);

    Page<Opportunity> findByNgoId(Long ngoId, Pageable pageable);

    long countByStatus(OpportunityStatus status);
}
