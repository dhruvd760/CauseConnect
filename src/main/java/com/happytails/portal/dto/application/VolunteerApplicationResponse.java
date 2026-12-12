package com.happytails.portal.dto.application;

import com.happytails.portal.entity.enums.ApplicationStatus;
import com.happytails.portal.entity.enums.OpportunityStatus;

import java.time.LocalDateTime;

public record VolunteerApplicationResponse(
    Long id,
    Long opportunityId,
    String opportunityTitle,
    OpportunityStatus opportunityStatus,
    LocalDateTime opportunityStartDateTime,
    Long ngoId,
    String ngoName,
    Long volunteerId,
    String volunteerName,
    String volunteerEmail,
    String volunteerCity,
    ApplicationStatus status,
    String motivationNote,
    LocalDateTime appliedAt,
    LocalDateTime reviewedAt,
    String reviewedByNgoNotes
) {
}
