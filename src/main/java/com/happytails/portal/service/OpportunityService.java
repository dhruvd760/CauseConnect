package com.happytails.portal.service;

import com.happytails.portal.dto.opportunity.CompleteOpportunityRequest;
import com.happytails.portal.dto.opportunity.CompletedInitiativeResponse;
import com.happytails.portal.dto.opportunity.CreateOpportunityRequest;
import com.happytails.portal.dto.opportunity.OpportunityResponse;
import com.happytails.portal.dto.opportunity.UpdateOpportunityRequest;
import com.happytails.portal.entity.NgoProfile;
import com.happytails.portal.entity.Opportunity;
import com.happytails.portal.entity.ParticipationRecord;
import com.happytails.portal.entity.VolunteerApplication;
import com.happytails.portal.entity.enums.ApplicationStatus;
import com.happytails.portal.entity.enums.AttendanceStatus;
import com.happytails.portal.entity.enums.OpportunityCategory;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.entity.enums.UrgencyLevel;
import com.happytails.portal.exception.BusinessRuleException;
import com.happytails.portal.exception.ResourceNotFoundException;
import com.happytails.portal.exception.UnauthorizedAccessException;
import com.happytails.portal.repository.NgoProfileRepository;
import com.happytails.portal.repository.OpportunityRepository;
import com.happytails.portal.repository.ParticipationRecordRepository;
import com.happytails.portal.repository.VolunteerApplicationRepository;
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
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OpportunityService {

    private final OpportunityRepository opportunityRepository;
    private final NgoProfileRepository ngoProfileRepository;
    private final VolunteerApplicationRepository applicationRepository;
    private final ParticipationRecordRepository participationRecordRepository;
    private final DtoMapper dtoMapper;

    @Transactional
    public OpportunityResponse createOpportunity(Long adminUserId, CreateOpportunityRequest request) {
        NgoProfile ngo = ngoProfileRepository.findByAdminUserId(adminUserId)
            .orElseThrow(() -> new ResourceNotFoundException("NGO profile not found for current admin."));

        validateDates(request.startDateTime(), request.endDateTime(), request.applicationDeadline());

        Opportunity opportunity = Opportunity.builder()
            .ngo(ngo)
            .title(request.title().trim())
            .description(request.description().trim())
            .category(request.category())
            .urgency(request.urgency())
            .locationAddress(request.locationAddress().trim())
            .city(request.city().trim())
            .latitude(request.latitude())
            .longitude(request.longitude())
            .startDateTime(request.startDateTime())
            .endDateTime(request.endDateTime())
            .applicationDeadline(request.applicationDeadline())
            .maxVolunteers(request.maxVolunteers())
            .creditedHours(request.creditedHours())
            .status(OpportunityStatus.UPCOMING)
            .bannerImageUrl(request.bannerImageUrl())
            .build();

        Opportunity saved = opportunityRepository.save(opportunity);
        return dtoMapper.toOpportunityResponse(saved, 0L);
    }

    @Transactional
    public OpportunityResponse updateOpportunity(
        Long opportunityId,
        Long adminUserId,
        UpdateOpportunityRequest request
    ) {
        Opportunity opportunity = opportunityRepository.findByIdWithNgo(opportunityId)
            .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + opportunityId));

        verifyOwnership(opportunity, adminUserId);

        if (opportunity.getStatus() == OpportunityStatus.COMPLETED
            || opportunity.getStatus() == OpportunityStatus.CANCELLED) {
            throw new BusinessRuleException("Completed or cancelled opportunities cannot be edited.");
        }

        validateDates(request.startDateTime(), request.endDateTime(), request.applicationDeadline());

        opportunity.setTitle(request.title().trim());
        opportunity.setDescription(request.description().trim());
        opportunity.setCategory(request.category());
        opportunity.setUrgency(request.urgency());
        opportunity.setLocationAddress(request.locationAddress().trim());
        opportunity.setCity(request.city().trim());
        opportunity.setLatitude(request.latitude());
        opportunity.setLongitude(request.longitude());
        opportunity.setStartDateTime(request.startDateTime());
        opportunity.setEndDateTime(request.endDateTime());
        opportunity.setApplicationDeadline(request.applicationDeadline());
        opportunity.setMaxVolunteers(request.maxVolunteers());
        opportunity.setCreditedHours(request.creditedHours());
        opportunity.setBannerImageUrl(request.bannerImageUrl());

        if (request.status() == OpportunityStatus.COMPLETED) {
            opportunityRepository.save(opportunity);
            return completeOpportunity(opportunityId, adminUserId, null);
        }
        if (request.status() != null) {
            opportunity.setStatus(request.status());
        }

        Opportunity updated = opportunityRepository.save(opportunity);
        long acceptedCount = applicationRepository.countByOpportunityIdAndStatus(
            opportunityId, ApplicationStatus.ACCEPTED
        );
        return dtoMapper.toOpportunityResponse(updated, acceptedCount);
    }

    @Transactional
    public OpportunityResponse completeOpportunity(
        Long opportunityId,
        Long adminUserId,
        CompleteOpportunityRequest request
    ) {
        Opportunity opportunity = opportunityRepository.findByIdWithNgo(opportunityId)
            .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + opportunityId));

        verifyOwnership(opportunity, adminUserId);

        if (opportunity.getStatus() == OpportunityStatus.COMPLETED) {
            throw new BusinessRuleException("Opportunity is already marked as COMPLETED.");
        }
        if (opportunity.getStatus() == OpportunityStatus.CANCELLED) {
            throw new BusinessRuleException("A cancelled opportunity cannot be marked as COMPLETED.");
        }

        LocalDateTime completedAt = LocalDateTime.now();
        opportunity.setStatus(OpportunityStatus.COMPLETED);
        Opportunity savedOpportunity = opportunityRepository.save(opportunity);

        List<VolunteerApplication> acceptedApplications = applicationRepository.findByOpportunityIdAndStatus(
            opportunityId, ApplicationStatus.ACCEPTED
        );

        Map<Long, ParticipationRecord> recordsByApplicationId = participationRecordRepository
            .findByOpportunityId(opportunityId)
            .stream()
            .collect(Collectors.toMap(r -> r.getApplication().getId(), Function.identity()));

        List<ParticipationRecord> recordsToSave = new ArrayList<>();
        for (VolunteerApplication application : acceptedApplications) {
            ParticipationRecord record = recordsByApplicationId.get(application.getId());
            if (record == null) {
                record = ParticipationRecord.builder()
                    .application(application)
                    .volunteer(application.getVolunteer())
                    .opportunity(savedOpportunity)
                    .ngo(savedOpportunity.getNgo())
                    .hoursLogged(0.0)
                    .attendanceStatus(AttendanceStatus.REGISTERED)
                    .build();
            }

            if (record.getAttendanceStatus() == AttendanceStatus.NO_SHOW) {
                continue;
            }

            double creditedHours = resolveCreditedHours(savedOpportunity, record, application.getVolunteer().getId(), request);
            record.setHoursLogged(creditedHours);
            record.setAttendanceStatus(AttendanceStatus.COMPLETED);
            record.setCompletedAt(completedAt);

            if (request != null
                && request.completionNotes() != null
                && !request.completionNotes().isBlank()
                && (record.getNgoFeedback() == null || record.getNgoFeedback().isBlank())) {
                record.setNgoFeedback(request.completionNotes().trim());
            }

            recordsToSave.add(record);
        }

        if (!recordsToSave.isEmpty()) {
            participationRecordRepository.saveAll(recordsToSave);
        }

        return dtoMapper.toOpportunityResponse(savedOpportunity, acceptedApplications.size());
    }

    @Transactional(readOnly = true)
    public Page<OpportunityResponse> browseOpportunities(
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
            }
            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (city != null && !city.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("city")), city.trim().toLowerCase()));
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
                    cb.like(cb.lower(root.get("locationAddress")), pattern),
                    cb.like(cb.lower(root.get("city")), pattern)
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        return opportunityRepository.findAll(spec, pageable).map(this::toResponseWithCount);
    }

    @Transactional(readOnly = true)
    public Page<OpportunityResponse> getUpcomingActivities(Pageable pageable) {
        return opportunityRepository
            .findByStatusAndStartDateTimeAfter(OpportunityStatus.UPCOMING, LocalDateTime.now(), pageable)
            .map(this::toResponseWithCount);
    }

    @Transactional(readOnly = true)
    public Page<CompletedInitiativeResponse> getCompletedInitiatives(Pageable pageable) {
        return opportunityRepository.findByStatus(OpportunityStatus.COMPLETED, pageable)
            .map(opp -> {
                long volunteerCount = participationRecordRepository.countByOpportunityIdAndAttendanceStatus(
                    opp.getId(), AttendanceStatus.COMPLETED
                );
                Double totalHours = participationRecordRepository.sumHoursByOpportunityIdAndStatus(
                    opp.getId(), AttendanceStatus.COMPLETED
                );
                return dtoMapper.toCompletedInitiativeResponse(
                    opp,
                    volunteerCount,
                    totalHours != null ? totalHours : 0.0
                );
            });
    }

    @Transactional(readOnly = true)
    public OpportunityResponse getOpportunityById(Long opportunityId) {
        Opportunity opp = opportunityRepository.findByIdWithNgo(opportunityId)
            .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + opportunityId));
        return toResponseWithCount(opp);
    }

    @Transactional(readOnly = true)
    public Page<OpportunityResponse> getMyNgoOpportunities(Long adminUserId, Pageable pageable) {
        NgoProfile ngo = ngoProfileRepository.findByAdminUserId(adminUserId)
            .orElseThrow(() -> new ResourceNotFoundException("NGO profile not found for current admin."));
        return opportunityRepository.findByNgoId(ngo.getId(), pageable).map(this::toResponseWithCount);
    }

    private OpportunityResponse toResponseWithCount(Opportunity opp) {
        long acceptedCount = applicationRepository.countByOpportunityIdAndStatus(
            opp.getId(), ApplicationStatus.ACCEPTED
        );
        return dtoMapper.toOpportunityResponse(opp, acceptedCount);
    }

    private double resolveCreditedHours(
        Opportunity opportunity,
        ParticipationRecord record,
        Long volunteerId,
        CompleteOpportunityRequest request
    ) {
        if (request != null
            && request.volunteerHoursOverrides() != null
            && request.volunteerHoursOverrides().containsKey(volunteerId)) {
            Double override = request.volunteerHoursOverrides().get(volunteerId);
            if (override != null && override >= 0.0) {
                return override;
            }
        }
        if (request != null && request.customCreditedHours() != null) {
            return request.customCreditedHours();
        }
        if (record.getHoursLogged() != null && record.getHoursLogged() > 0.0) {
            return record.getHoursLogged();
        }
        return opportunity.getCreditedHours();
    }

    private void verifyOwnership(Opportunity opportunity, Long adminUserId) {
        if (!opportunity.getNgo().getAdminUser().getId().equals(adminUserId)) {
            throw new UnauthorizedAccessException("You do not own the NGO associated with this opportunity.");
        }
    }

    private void validateDates(
        LocalDateTime startDateTime,
        LocalDateTime endDateTime,
        LocalDateTime applicationDeadline
    ) {
        if (!endDateTime.isAfter(startDateTime)) {
            throw new BusinessRuleException("End date/time must be after start date/time.");
        }
        if (applicationDeadline.isAfter(endDateTime)) {
            throw new BusinessRuleException("Application deadline cannot be after the opportunity end date/time.");
        }
    }
}
