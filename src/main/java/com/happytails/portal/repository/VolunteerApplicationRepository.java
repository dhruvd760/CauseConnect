package com.happytails.portal.repository;

import com.happytails.portal.entity.VolunteerApplication;
import com.happytails.portal.entity.enums.ApplicationStatus;
import com.happytails.portal.entity.enums.OpportunityStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VolunteerApplicationRepository extends JpaRepository<VolunteerApplication, Long> {

    boolean existsByOpportunityIdAndVolunteerId(Long opportunityId, Long volunteerId);

    Optional<VolunteerApplication> findByOpportunityIdAndVolunteerId(Long opportunityId, Long volunteerId);

    long countByOpportunityIdAndStatus(Long opportunityId, ApplicationStatus status);

    long countByVolunteerIdAndStatus(Long volunteerId, ApplicationStatus status);

    long countByVolunteerIdAndStatusAndOpportunityStatus(
        Long volunteerId,
        ApplicationStatus status,
        OpportunityStatus opportunityStatus
    );

    List<VolunteerApplication> findByOpportunityIdAndStatus(Long opportunityId, ApplicationStatus status);

    @EntityGraph(attributePaths = {"volunteer", "opportunity", "opportunity.ngo"})
    Page<VolunteerApplication> findByOpportunityId(Long opportunityId, Pageable pageable);

    @EntityGraph(attributePaths = {"volunteer", "opportunity", "opportunity.ngo"})
    Page<VolunteerApplication> findByVolunteerIdOrderByAppliedAtDesc(Long volunteerId, Pageable pageable);

    @Query("""
        SELECT a FROM VolunteerApplication a
        JOIN FETCH a.opportunity o
        JOIN FETCH o.ngo n
        JOIN FETCH n.adminUser
        JOIN FETCH a.volunteer
        WHERE a.id = :id
        """)
    Optional<VolunteerApplication> findByIdWithDetails(@Param("id") Long id);
}
