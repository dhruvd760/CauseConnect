package com.happytails.portal.service;

import com.happytails.portal.dto.request.ApplicationDecisionRequest;
import com.happytails.portal.dto.request.ApplyOpportunityRequest;
import com.happytails.portal.dto.response.VolunteerApplicationResponse;
import com.happytails.portal.entity.Opportunity;
import com.happytails.portal.entity.ParticipationRecord;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.VolunteerApplication;
import com.happytails.portal.entity.enums.ApplicationStatus;
import com.happytails.portal.entity.enums.AttendanceStatus;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.entity.enums.Role;
import com.happytails.portal.exception.*;
import com.happytails.portal.repository.OpportunityRepository;
import com.happytails.portal.repository.ParticipationRecordRepository;
import com.happytails.portal.repository.UserRepository;
import com.happytails.portal.repository.VolunteerApplicationRepository;
import com.happytails.portal.security.UserPrincipal;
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
    private final com.happytails.portal.repository.NgoProfileRepository ngoProfileRepository;

    @Transactional
    public VolunteerApplicationResponse apply(Long opportunityId, ApplyOpportunityRequest request, Long volunteerId) {
        Opportunity opportunity = opportunityRepository.findByIdWithLock(opportunityId)
                .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + opportunityId));

        LocalDateTime now = LocalDateTime.now();
        if (opportunity.getStatus() != OpportunityStatus.UPCOMING
                || now.isAfter(opportunity.getApplicationDeadline())
                || now.isAfter(opportunity.getEndDateTime())) {
            throw new OpportunityExpiredException("This opportunity is no longer accepting applications.");
        }

        if (applicationRepository.existsByOpportunityIdAndVolunteerId(opportunityId, volunteerId)) {
            throw new DuplicateApplicationException("You have already applied to this opportunity.");
        }

        long acceptedCount = applicationRepository.countByOpportunityIdAndStatus(opportunityId, ApplicationStatus.ACCEPTED);
        if (acceptedCount >= opportunity.getMaxVolunteers()) {
            throw new CapacityFullException("This opportunity has reached its maximum volunteer capacity.");
        }

        User volunteer = userRepository.findById(volunteerId)
                .orElseThrow(() -> new ResourceNotFoundException("Volunteer user not found."));

        VolunteerApplication application = VolunteerApplication.builder()
                .opportunity(opportunity)
                .volunteer(volunteer)
                .status(ApplicationStatus.PENDING)
                .motivationNote(request != null ? request.motivationNote() : null)
                .build();

        return VolunteerApplicationResponse.from(applicationRepository.save(application));
    }

    @Transactional
    public VolunteerApplicationResponse decide(Long applicationId, ApplicationDecisionRequest request, UserPrincipal currentUser) {
        if (request.decision() != ApplicationStatus.ACCEPTED && request.decision() != ApplicationStatus.REJECTED) {
            throw new InvalidOperationException("Decision must be ACCEPTED or REJECTED.");
        }

        VolunteerApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        Opportunity opportunity = opportunityRepository.findByIdWithLock(application.getOpportunity().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found."));

        if (currentUser.getRole() != Role.ADMIN
                && !opportunity.getNgo().getAdminUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedResourceAccessException("You do not own the opportunity for this application.");
        }

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new InvalidOperationException("Only PENDING applications can be reviewed.");
        }

        if (request.decision() == ApplicationStatus.ACCEPTED) {
            long acceptedCount = applicationRepository.countByOpportunityIdAndStatus(opportunity.getId(), ApplicationStatus.ACCEPTED);
            if (acceptedCount >= opportunity.getMaxVolunteers()) {
                throw new CapacityFullException("Cannot accept application: opportunity capacity is full.");
            }
        }

        application.setStatus(request.decision());
        application.setReviewedAt(LocalDateTime.now());
        application.setReviewedByNgoNotes(request.notes());
        application = applicationRepository.save(application);

        if (request.decision() == ApplicationStatus.ACCEPTED
                && !participationRecordRepository.existsByApplicationId(application.getId())) {
            ParticipationRecord record = ParticipationRecord.builder()
                    .application(application)
                    .volunteer(application.getVolunteer())
                    .opportunity(opportunity)
                    .ngo(opportunity.getNgo())
                    .hoursLogged(0.0)
                    .attendanceStatus(AttendanceStatus.REGISTERED)
                    .build();
            participationRecordRepository.save(record);
        }

        return VolunteerApplicationResponse.from(application);
    }

    @Transactional
    public VolunteerApplicationResponse withdraw(Long applicationId, Long volunteerId) {
        VolunteerApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        if (!application.getVolunteer().getId().equals(volunteerId)) {
            throw new UnauthorizedResourceAccessException("You can only withdraw your own applications.");
        }
        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new InvalidOperationException("Only PENDING applications can be withdrawn.");
        }

        application.setStatus(ApplicationStatus.WITHDRAWN);
        return VolunteerApplicationResponse.from(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public Page<VolunteerApplicationResponse> getMyApplications(Long volunteerId, Pageable pageable) {
        return applicationRepository.findByVolunteerId(volunteerId, pageable)
                .map(VolunteerApplicationResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<VolunteerApplicationResponse> getOpportunityApplications(Long opportunityId, UserPrincipal currentUser, Pageable pageable) {
        Opportunity opportunity = opportunityRepository.findById(opportunityId)
                .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + opportunityId));

        if (currentUser.getRole() != Role.ADMIN
                && !opportunity.getNgo().getAdminUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedResourceAccessException("You do not own this opportunity.");
        }

        return applicationRepository.findByOpportunityId(opportunityId, pageable)
                .map(VolunteerApplicationResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<VolunteerApplicationResponse> getNgoApplications(Long adminUserId, Pageable pageable) {
        var ngo = ngoProfileRepository.findByAdminUserId(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("NGO profile not found for current user."));
        return applicationRepository.findByOpportunityNgoId(ngo.getId(), pageable)
                .map(VolunteerApplicationResponse::from);
    }
}
