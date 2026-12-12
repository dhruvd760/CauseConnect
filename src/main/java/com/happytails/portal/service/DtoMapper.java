package com.happytails.portal.service;

import com.happytails.portal.dto.application.VolunteerApplicationResponse;
import com.happytails.portal.dto.auth.UserResponse;
import com.happytails.portal.dto.emergency.EmergencyCaseResponse;
import com.happytails.portal.dto.ngo.NgoProfileResponse;
import com.happytails.portal.dto.ngo.NgoSummaryDto;
import com.happytails.portal.dto.opportunity.CompletedInitiativeResponse;
import com.happytails.portal.dto.opportunity.OpportunityResponse;
import com.happytails.portal.dto.participation.ParticipationRecordResponse;
import com.happytails.portal.entity.EmergencyCase;
import com.happytails.portal.entity.NgoProfile;
import com.happytails.portal.entity.Opportunity;
import com.happytails.portal.entity.ParticipationRecord;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.VolunteerApplication;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Set;

@Component
public class DtoMapper {

    public UserResponse toUserResponse(User user) {
        Set<String> skillsCopy = user.getSkills() != null
            ? new LinkedHashSet<>(user.getSkills())
            : Set.of();

        return new UserResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getPhone(),
            user.getProvider(),
            user.getRole(),
            skillsCopy,
            user.getCity(),
            user.getLatitude(),
            user.getLongitude(),
            user.isAvailableForRescue(),
            user.getCreatedAt()
        );
    }

    public NgoSummaryDto toNgoSummary(NgoProfile ngo) {
        return new NgoSummaryDto(
            ngo.getId(),
            ngo.getOrganizationName(),
            ngo.getCity(),
            ngo.getLogoUrl(),
            ngo.isVerified()
        );
    }

    public NgoProfileResponse toNgoProfileResponse(
        NgoProfile ngo,
        long upcomingOpportunitiesCount,
        long completedInitiativesCount
    ) {
        return new NgoProfileResponse(
            ngo.getId(),
            ngo.getOrganizationName(),
            ngo.getRegistrationNumber(),
            ngo.getMissionStatement(),
            ngo.getDescription(),
            ngo.getContactEmail(),
            ngo.getContactPhone(),
            ngo.getWebsiteUrl(),
            ngo.getLogoUrl(),
            ngo.getAddress(),
            ngo.getCity(),
            ngo.getLatitude(),
            ngo.getLongitude(),
            ngo.isVerified(),
            ngo.getAdminUser().getId(),
            ngo.getAdminUser().getFullName(),
            upcomingOpportunitiesCount,
            completedInitiativesCount,
            ngo.getCreatedAt(),
            ngo.getUpdatedAt()
        );
    }

    public OpportunityResponse toOpportunityResponse(Opportunity opp, long acceptedVolunteersCount) {
        long remaining = Math.max(0L, (long) opp.getMaxVolunteers() - acceptedVolunteersCount);
        return new OpportunityResponse(
            opp.getId(),
            toNgoSummary(opp.getNgo()),
            opp.getTitle(),
            opp.getDescription(),
            opp.getCategory(),
            opp.getUrgency(),
            opp.getLocationAddress(),
            opp.getCity(),
            opp.getLatitude(),
            opp.getLongitude(),
            opp.getStartDateTime(),
            opp.getEndDateTime(),
            opp.getApplicationDeadline(),
            opp.getMaxVolunteers(),
            acceptedVolunteersCount,
            remaining,
            opp.getCreditedHours(),
            opp.getStatus(),
            opp.getBannerImageUrl(),
            opp.getCreatedAt(),
            opp.getUpdatedAt()
        );
    }

    public CompletedInitiativeResponse toCompletedInitiativeResponse(
        Opportunity opp,
        long volunteerCount,
        double totalHoursLogged
    ) {
        String impactSummary = String.format(
            "%d volunteers contributed %.1f total hours with %s in %s.",
            volunteerCount,
            totalHoursLogged,
            opp.getNgo().getOrganizationName(),
            opp.getCity()
        );
        return new CompletedInitiativeResponse(
            opp.getId(),
            opp.getTitle(),
            opp.getDescription(),
            opp.getCategory(),
            opp.getCity(),
            opp.getStartDateTime(),
            opp.getEndDateTime(),
            opp.getCreditedHours(),
            opp.getBannerImageUrl(),
            toNgoSummary(opp.getNgo()),
            volunteerCount,
            totalHoursLogged,
            impactSummary
        );
    }

    public VolunteerApplicationResponse toApplicationResponse(VolunteerApplication app) {
        return new VolunteerApplicationResponse(
            app.getId(),
            app.getOpportunity().getId(),
            app.getOpportunity().getTitle(),
            app.getOpportunity().getStatus(),
            app.getOpportunity().getStartDateTime(),
            app.getOpportunity().getNgo().getId(),
            app.getOpportunity().getNgo().getOrganizationName(),
            app.getVolunteer().getId(),
            app.getVolunteer().getFullName(),
            app.getVolunteer().getEmail(),
            app.getVolunteer().getCity(),
            app.getStatus(),
            app.getMotivationNote(),
            app.getAppliedAt(),
            app.getReviewedAt(),
            app.getReviewedByNgoNotes()
        );
    }

    public ParticipationRecordResponse toParticipationResponse(ParticipationRecord record) {
        return new ParticipationRecordResponse(
            record.getId(),
            record.getApplication().getId(),
            record.getOpportunity().getId(),
            record.getOpportunity().getTitle(),
            record.getOpportunity().getCategory(),
            record.getNgo().getId(),
            record.getNgo().getOrganizationName(),
            record.getVolunteer().getId(),
            record.getVolunteer().getFullName(),
            record.getVolunteer().getEmail(),
            record.getHoursLogged(),
            record.getAttendanceStatus(),
            record.getNgoFeedback(),
            record.getCompletedAt(),
            record.getCreatedAt()
        );
    }

    public EmergencyCaseResponse toEmergencyCaseResponse(EmergencyCase emergency) {
        return new EmergencyCaseResponse(
            emergency.getId(),
            emergency.getReporterName(),
            emergency.getReporterPhone(),
            emergency.getReporterEmail(),
            emergency.getReportedBy() != null ? emergency.getReportedBy().getId() : null,
            emergency.getAnimalType(),
            emergency.getTitle(),
            emergency.getDescription(),
            emergency.getLocationAddress(),
            emergency.getCity(),
            emergency.getLatitude(),
            emergency.getLongitude(),
            emergency.getUrgency(),
            emergency.getStatus(),
            emergency.getPhotoUrl(),
            emergency.getAssignedNgo() != null ? emergency.getAssignedNgo().getId() : null,
            emergency.getAssignedNgo() != null ? emergency.getAssignedNgo().getOrganizationName() : null,
            emergency.getLinkedOpportunity() != null ? emergency.getLinkedOpportunity().getId() : null,
            emergency.getCreatedAt(),
            emergency.getUpdatedAt()
        );
    }
}
