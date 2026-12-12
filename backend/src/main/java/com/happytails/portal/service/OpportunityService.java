package com.happytails.portal.service;

import com.happytails.portal.dto.request.CompleteOpportunityRequest;
import com.happytails.portal.dto.request.OpportunityRequest;
import com.happytails.portal.dto.response.CompletedOpportunityResponse;
import com.happytails.portal.dto.response.OpportunityResponse;
import com.happytails.portal.entity.NgoProfile;
import com.happytails.portal.entity.Opportunity;
import com.happytails.portal.entity.ParticipationRecord;
import com.happytails.portal.entity.VolunteerApplication;
import com.happytails.portal.entity.enums.*;
import com.happytails.portal.exception.InvalidOperationException;
import com.happytails.portal.exception.ResourceNotFoundException;
import com.happytails.portal.exception.UnauthorizedResourceAccessException;
import com.happytails.portal.repository.NgoProfileRepository;
import com.happytails.portal.repository.OpportunityRepository;
import com.happytails.portal.repository.ParticipationRecordRepository;
import com.happytails.portal.repository.VolunteerApplicationRepository;
import com.happytails.portal.security.UserPrincipal;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OpportunityService {

    private final OpportunityRepository opportunityRepository;
    private final NgoProfileRepository ngoProfileRepository;
    private final VolunteerApplicationRepository applicationRepository;
    private final ParticipationRecordRepository participationRecordRepository;

    @Transactional
    public OpportunityResponse createOpportunity(OpportunityRequest request, Long adminUserId) {
        NgoProfile ngo = ngoProfileRepository.findByAdminUserId(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("NGO profile not found for current user."));

        verifyNgoApproved(ngo);
        validateDates(request);

        Opportunity opportunity = Opportunity.builder()
                .ngo(ngo)
                .title(request.title().trim())
                .description(request.description())
                .category(request.category())
                .urgency(request.urgency() != null ? request.urgency() : UrgencyLevel.NORMAL)
                .locationAddress(request.locationAddress())
                .city(request.city().trim())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .startDateTime(request.startDateTime())
                .endDateTime(request.endDateTime())
                .applicationDeadline(request.applicationDeadline())
                .maxVolunteers(request.maxVolunteers())
                .creditedHours(request.creditedHours())
                .status(request.status() != null ? request.status() : OpportunityStatus.UPCOMING)
                .bannerImageUrl(request.bannerImageUrl())
                .requirements(request.requirements())
                .build();

        opportunity = opportunityRepository.save(opportunity);
        return OpportunityResponse.from(opportunity, 0L);
    }

    @Transactional
    public OpportunityResponse updateOpportunity(Long id, OpportunityRequest request, UserPrincipal currentUser) {
        Opportunity opportunity = opportunityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + id));

        verifyOwnership(opportunity, currentUser);
        validateDates(request);

        opportunity.setTitle(request.title().trim());
        opportunity.setDescription(request.description());
        opportunity.setCategory(request.category());
        if (request.urgency() != null) {
            opportunity.setUrgency(request.urgency());
        }
        opportunity.setLocationAddress(request.locationAddress());
        opportunity.setCity(request.city().trim());
        opportunity.setLatitude(request.latitude());
        opportunity.setLongitude(request.longitude());
        opportunity.setStartDateTime(request.startDateTime());
        opportunity.setEndDateTime(request.endDateTime());
        opportunity.setApplicationDeadline(request.applicationDeadline());
        opportunity.setMaxVolunteers(request.maxVolunteers());
        opportunity.setCreditedHours(request.creditedHours());
        if (request.status() != null) {
            if (request.status() != OpportunityStatus.DRAFT) {
                verifyNgoApproved(opportunity.getNgo());
            }
            opportunity.setStatus(request.status());
        }
        opportunity.setBannerImageUrl(request.bannerImageUrl());
        opportunity.setRequirements(request.requirements());

        opportunity = opportunityRepository.save(opportunity);
        long acceptedCount = applicationRepository.countByOpportunityIdAndStatus(id, ApplicationStatus.ACCEPTED);
        return OpportunityResponse.from(opportunity, acceptedCount);
    }

    @Transactional
    public OpportunityResponse publishOpportunity(Long id, UserPrincipal currentUser) {
        Opportunity opportunity = opportunityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + id));
        verifyOwnership(opportunity, currentUser);
        verifyNgoApproved(opportunity.getNgo());
        if (opportunity.getStatus() == OpportunityStatus.COMPLETED || opportunity.getStatus() == OpportunityStatus.CANCELLED) {
            throw new InvalidOperationException("Completed or cancelled events cannot be published.");
        }
        opportunity.setStatus(OpportunityStatus.UPCOMING);
        opportunity = opportunityRepository.save(opportunity);
        long acceptedCount = applicationRepository.countByOpportunityIdAndStatus(id, ApplicationStatus.ACCEPTED);
        return OpportunityResponse.from(opportunity, acceptedCount);
    }

    @Transactional
    public void deleteOpportunity(Long id, UserPrincipal currentUser) {
        Opportunity opportunity = opportunityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + id));
        verifyOwnership(opportunity, currentUser);
        if (applicationRepository.existsByOpportunityId(id)) {
            throw new InvalidOperationException("Cannot delete an event that already has volunteer applications. Cancel it instead.");
        }
        opportunityRepository.delete(opportunity);
    }

    @Transactional(readOnly = true)
    public Page<OpportunityResponse> getMyNgoOpportunities(Long adminUserId, Pageable pageable) {
        NgoProfile ngo = ngoProfileRepository.findByAdminUserId(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("NGO profile not found for current user."));
        return opportunityRepository.findByNgoId(ngo.getId(), pageable)
                .map(opp -> OpportunityResponse.from(opp,
                        applicationRepository.countByOpportunityIdAndStatus(opp.getId(), ApplicationStatus.ACCEPTED)));
    }

    @Transactional
    public OpportunityResponse completeOpportunity(Long id, CompleteOpportunityRequest request, UserPrincipal currentUser) {
        Opportunity opportunity = opportunityRepository.findByIdWithLock(id)
                .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + id));

        verifyOwnership(opportunity, currentUser);

        if (opportunity.getStatus() == OpportunityStatus.CANCELLED) {
            throw new InvalidOperationException("Cancelled opportunities cannot be marked as completed.");
        }

        double hoursToCredit = (request != null && request.verifiedHours() != null)
                ? request.verifiedHours()
                : opportunity.getCreditedHours();
        if (hoursToCredit < 0) {
            throw new InvalidOperationException("Credited hours cannot be negative.");
        }

        opportunity.setStatus(OpportunityStatus.COMPLETED);
        opportunityRepository.save(opportunity);

        List<VolunteerApplication> acceptedApps = applicationRepository
                .findByOpportunityIdAndStatus(id, ApplicationStatus.ACCEPTED);

        LocalDateTime now = LocalDateTime.now();
        for (VolunteerApplication app : acceptedApps) {
            participationRecordRepository.findByApplicationId(app.getId()).ifPresent(record -> {
                // Prevent duplicate crediting if endpoint is called repeatedly or volunteer was NO_SHOW
                if (record.getAttendanceStatus() != AttendanceStatus.COMPLETED
                        && record.getAttendanceStatus() != AttendanceStatus.NO_SHOW) {
                    record.setAttendanceStatus(AttendanceStatus.COMPLETED);
                    record.setCompletedAt(now);
                    record.setHoursLogged(hoursToCredit);
                    if (request != null && request.feedback() != null && !request.feedback().isBlank()) {
                        record.setNgoFeedback(request.feedback());
                    }
                    participationRecordRepository.save(record);
                }
            });
        }

        return OpportunityResponse.from(opportunity, acceptedApps.size());
    }

    @Transactional(readOnly = true)
    public Page<OpportunityResponse> searchOpportunities(
            OpportunityStatus status,
            OpportunityCategory category,
            String city,
            UrgencyLevel urgency,
            Long ngoId,
            String keyword,
            Pageable pageable
    ) {
        Specification<Opportunity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            } else {
                predicates.add(cb.notEqual(root.get("status"), OpportunityStatus.DRAFT));
            }
            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (city != null && !city.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("city")), "%" + city.trim().toLowerCase() + "%"));
            }
            if (urgency != null) {
                predicates.add(cb.equal(root.get("urgency"), urgency));
            }
            if (ngoId != null) {
                predicates.add(cb.equal(root.get("ngo").get("id"), ngoId));
            }
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("city")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return opportunityRepository.findAll(spec, pageable)
                .map(opp -> OpportunityResponse.from(opp,
                        applicationRepository.countByOpportunityIdAndStatus(opp.getId(), ApplicationStatus.ACCEPTED)));
    }

    @Transactional(readOnly = true)
    public OpportunityResponse getOpportunityById(Long id) {
        Opportunity opportunity = opportunityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + id));
        long acceptedCount = applicationRepository.countByOpportunityIdAndStatus(id, ApplicationStatus.ACCEPTED);
        return OpportunityResponse.from(opportunity, acceptedCount);
    }

    @Transactional(readOnly = true)
    public Page<OpportunityResponse> getUpcomingOpportunities(Pageable pageable) {
        return opportunityRepository
                .findByStatusAndStartDateTimeAfter(OpportunityStatus.UPCOMING, LocalDateTime.now(), pageable)
                .map(opp -> OpportunityResponse.from(opp,
                        applicationRepository.countByOpportunityIdAndStatus(opp.getId(), ApplicationStatus.ACCEPTED)));
    }

    @Transactional(readOnly = true)
    public Page<CompletedOpportunityResponse> getCompletedOpportunities(Pageable pageable) {
        return opportunityRepository
                .findByStatus(OpportunityStatus.COMPLETED, pageable)
                .map(opp -> CompletedOpportunityResponse.from(opp,
                        applicationRepository.countByOpportunityIdAndStatus(opp.getId(), ApplicationStatus.ACCEPTED)));
    }

    private void verifyNgoApproved(NgoProfile ngo) {
        if (ngo.getVerificationStatus() != NgoVerificationStatus.VERIFIED && !Boolean.TRUE.equals(ngo.getVerified())) {
            throw new UnauthorizedResourceAccessException("Only verified NGOs can create or publish events.");
        }
    }

    private void verifyOwnership(Opportunity opportunity, UserPrincipal currentUser) {
        if (currentUser.getRole() != Role.ADMIN
                && !opportunity.getNgo().getAdminUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedResourceAccessException("You do not own this opportunity.");
        }
    }

    private void validateDates(OpportunityRequest request) {
        if (!request.endDateTime().isAfter(request.startDateTime())) {
            throw new InvalidOperationException("End date/time must be after start date/time.");
        }
        if (request.applicationDeadline().isAfter(request.endDateTime())) {
            throw new InvalidOperationException("Application deadline cannot be after the opportunity end date/time.");
        }
    }
}
