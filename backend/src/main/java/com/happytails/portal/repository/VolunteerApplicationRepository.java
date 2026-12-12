package com.happytails.portal.repository;

import com.happytails.portal.entity.VolunteerApplication;
import com.happytails.portal.entity.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VolunteerApplicationRepository extends JpaRepository<VolunteerApplication, Long> {
    boolean existsByOpportunityIdAndVolunteerId(Long opportunityId, Long volunteerId);

    long countByOpportunityIdAndStatus(Long opportunityId, ApplicationStatus status);

    List<VolunteerApplication> findByOpportunityIdAndStatus(Long opportunityId, ApplicationStatus status);

    Page<VolunteerApplication> findByVolunteerId(Long volunteerId, Pageable pageable);

    Page<VolunteerApplication> findByOpportunityId(Long opportunityId, Pageable pageable);

    Page<VolunteerApplication> findByOpportunityNgoId(Long ngoId, Pageable pageable);

    long countByVolunteerIdAndStatus(Long volunteerId, ApplicationStatus status);

    boolean existsByOpportunityId(Long opportunityId);
}
