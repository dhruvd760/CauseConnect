package com.happytails.portal.dto.response;

import com.happytails.portal.entity.VolunteerApplication;
import com.happytails.portal.entity.enums.ApplicationStatus;

import java.time.LocalDateTime;

public record VolunteerApplicationResponse(
        Long id,
        Long opportunityId,
        String opportunityTitle,
        Long ngoId,
        String ngoName,
        Long volunteerId,
        String volunteerName,
        String volunteerEmail,
        ApplicationStatus status,
        String motivationNote,
        LocalDateTime appliedAt,
        LocalDateTime reviewedAt,
        String reviewedByNgoNotes
) {
    public static VolunteerApplicationResponse from(VolunteerApplication app) {
        return new VolunteerApplicationResponse(
                app.getId(),
                app.getOpportunity().getId(),
                app.getOpportunity().getTitle(),
                app.getOpportunity().getNgo().getId(),
                app.getOpportunity().getNgo().getOrganizationName(),
                app.getVolunteer().getId(),
                app.getVolunteer().getFullName(),
                app.getVolunteer().getEmail(),
                app.getStatus(),
                app.getMotivationNote(),
                app.getAppliedAt(),
                app.getReviewedAt(),
                app.getReviewedByNgoNotes()
        );
    }
}
