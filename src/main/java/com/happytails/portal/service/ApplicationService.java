package com.happytails.portal.service;

import com.happytails.portal.dto.application.ApplicationDecisionRequest;
import com.happytails.portal.dto.application.ApplyOpportunityRequest;
import com.happytails.portal.dto.application.VolunteerApplicationResponse;
import com.happytails.portal.entity.Opportunity;
import com.happytails.portal.entity.ParticipationRecord;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.VolunteerApplication;
import com.happytails.portal.entity.enums.ApplicationStatus;
import com.happytails.portal.entity.enums.AttendanceStatus;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.exception.BusinessRuleException;
import com.happytails.portal.exception.DuplicateApplicationException;
import com.happytails.portal.exception.OpportunityCapacityFullException;
import com.happytails.portal.exception.OpportunityExpiredException;
import com.happytails.portal.exception.ResourceNotFoundException;
import com.happytails.portal.exception.UnauthorizedAccessException;
import com.happytails.portal.repository.OpportunityRepository;
import com.happytails.portal.repository.ParticipationRecordRepository;
import com.happytails.portal.repository.UserRepository;
import com.happytails.portal.repository.VolunteerApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final VolunteerApplicationRepository applicationRepository;
    private final OpportunityRepository opportunityRepository;
    private final UserRepository userRepository;
    private final ParticipationRecordRepository participationRecordRepository;
    private final DtoMapper dtoMapper;

    @Transactional
    public VolunteerApplicationResponse applyToOpportunity(
        Long opportunityId,
        Long volunteerId,
        ApplyOpportunityRequest request
    ) {
        Opportunity opportunity = opportunityRepository.findByIdWithNgo(opportunityId)
            .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + opportunityId));

        User volunteer = userRepository.findById(volunteerId)
            .orElseThrow(() -> new ResourceNotFoundException("Volunteer user not found with id: " + volunteerId));

        LocalDateTime now = LocalDateTime.now();

        // Rule 1: Expired / Non-UPCOMING opportunity check
        if (opportunity.getStatus() != OpportunityStatus.UPCOMING
            || (opportunity.getApplicationDeadline() != null && now.isAfter(opportunity.getApplicationDeadline()))
            || (opportunity.getEndDateTime() != null && now.isAfter(opportunity.getEndDateTime()))) {
            throw new OpportunityExpiredException(
                "Applications are closed because this opportunity has expired or is no longer upcoming."
            );
        }

        // Rule 2: Duplicate application prevention
        if (applicationRepository.existsByOpportunityIdAndVolunteerId(opportunityId, volunteerId)) {
            throw new DuplicateApplicationException(
                "You have already submitted an application for this volunteering opportunity."
            );
        }

        // Rule 3: Capacity check
        long acceptedCount = applicationRepository.countByOpportunityIdAndStatus(
            opportunityId, ApplicationStatus.ACCEPTED
        );
        if (acceptedCount >= opportunity.getMaxVolunteers()) {
            throw new OpportunityCapacityFullException(
                "This opportunity has already reached its maximum volunteer capacity."
            );
        }

        VolunteerApplication application = VolunteerApplication.builder()
            .opportunity(opportunity)
            .volunteer(volunteer)
            .status(ApplicationStatus.PENDING)
            .motivationNote(request != null ? request.motivationNote() : null)
            .appliedAt(now)
            .build();

        VolunteerApplication saved = applicationRepository.save(application);
        return dtoMapper.toApplicationResponse(saved);
    }

    @Transactional
    public VolunteerApplicationResponse reviewApplication(
        Long applicationId,
        Long adminUserId,
        ApplicationDecisionRequest request
    ) {
        if (request.decision() != ApplicationStatus.ACCEPTED
            && request.decision() != ApplicationStatus.REJECTED) {
            throw new BusinessRuleException("Decision must be either ACCEPTED or REJECTED.");
        }

        VolunteerApplication application = applicationRepository.findByIdWithDetails(applicationId)
            .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        Opportunity opportunity = application.getOpportunity();
        if (!opportunity.getNgo().getAdminUser().getId().equals(adminUserId)) {
            throw new UnauthorizedAccessException(
                "You do not have permission to review applications for this NGO."
            );
        }

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new BusinessRuleException("Only PENDING applications can be reviewed.");
        }

        if (request.decision() == ApplicationStatus.ACCEPTED) {
            long acceptedCount = applicationRepository.countByOpportunityIdAndStatus(
                opportunity.getId(), ApplicationStatus.ACCEPTED
            );
            if (acceptedCount >= opportunity.getMaxVolunteers()) {
                throw new OpportunityCapacityFullException(
                    "Cannot accept volunteer because maximum capacity has been reached."
                );
            }
        }

        application.setStatus(request.decision());
        application.setReviewedAt(LocalDateTime.now());
        application.setReviewedByNgoNotes(request.notes());

        VolunteerApplication saved = applicationRepository.save(application);

        if (request.decision() == ApplicationStatus.ACCEPTED
            && participationRecordRepository.findByApplicationId(saved.getId()).isEmpty()) {
            ParticipationRecord record = ParticipationRecord.builder()
                .application(saved)
                .volunteer(saved.getVolunteer())
                .opportunity(opportunity)
                .ngo(opportunity.getNgo())
                .hoursLogged(0.0)
                .attendanceStatus(AttendanceStatus.REGISTERED)
                .build();
            participationRecordRepository.save(record);
        }

        return dtoMapper.toApplicationResponse(saved);
    }

    @Transactional
    public VolunteerApplicationResponse withdrawApplication(Long applicationId, Long volunteerId) {
        VolunteerApplication application = applicationRepository.findByIdWithDetails(applicationId)
            .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        if (!application.getVolunteer().getId().equals(volunteerId)) {
            throw new UnauthorizedAccessException("You can only withdraw your own applications.");
        }

        if (application.getStatus() == ApplicationStatus.REJECTED
            || application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new BusinessRuleException("Application cannot be withdrawn from its current state.");
        }
        if (application.getOpportunity().getStatus() == OpportunityStatus.COMPLETED) {
            throw new BusinessRuleException("Cannot withdraw from an already completed opportunity.");
        }

        participationRecordRepository.findByApplicationId(applicationId).ifPresent(record -> {
            if (record.getAttendanceStatus() == AttendanceStatus.COMPLETED) {
                throw new BusinessRuleException("Cannot withdraw after participation has been completed.");
            }
            participationRecordRepository.delete(record);
        });

        application.setStatus(ApplicationStatus.WITHDRAWN);
        VolunteerApplication saved = applicationRepository.save(application);
        return dtoMapper.toApplicationResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<VolunteerApplicationResponse> getApplicationsForOpportunity(
        Long opportunityId,
        Long adminUserId,
        Pageable pageable
    ) {
        Opportunity opportunity = opportunityRepository.findByIdWithNgo(opportunityId)
            .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + opportunityId));

        if (!opportunity.getNgo().getAdminUser().getId().equals(adminUserId)) {
            throw new UnauthorizedAccessException("You do not own the NGO for this opportunity.");
        }

        return applicationRepository.findByOpportunityId(opportunityId, pageable)
            .map(dtoMapper::toApplicationResponse);
    }

    @Transactional(readOnly = true)
    public Page<VolunteerApplicationResponse> getMyApplications(Long volunteerId, Pageable pageable) {
        return applicationRepository.findByVolunteerIdOrderByAppliedAtDesc(volunteerId, pageable)
            .map(dtoMapper::toApplicationResponse);
    }
}
