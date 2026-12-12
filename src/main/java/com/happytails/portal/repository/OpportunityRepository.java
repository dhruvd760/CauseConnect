package com.happytails.portal.repository;

import com.happytails.portal.entity.Opportunity;
import com.happytails.portal.entity.enums.OpportunityStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface OpportunityRepository extends JpaRepository<Opportunity, Long>, JpaSpecificationExecutor<Opportunity> {

    Page<Opportunity> findByStatusAndStartDateTimeAfter(
        OpportunityStatus status,
        LocalDateTime startDateTime,
        Pageable pageable
    );

    Page<Opportunity> findByStatus(OpportunityStatus status, Pageable pageable);

    Page<Opportunity> findByNgoId(Long ngoId, Pageable pageable);

    long countByNgoId(Long ngoId);

    long countByNgoIdAndStatus(Long ngoId, OpportunityStatus status);

    long countByStatus(OpportunityStatus status);

    @Query("SELECT o FROM Opportunity o JOIN FETCH o.ngo WHERE o.id = :id")
    Optional<Opportunity> findByIdWithNgo(@Param("id") Long id);
}
