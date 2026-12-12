package com.happytails.portal.dto.participation;

import com.happytails.portal.entity.enums.AttendanceStatus;
import com.happytails.portal.entity.enums.OpportunityCategory;

import java.time.LocalDateTime;

public record ParticipationRecordResponse(
    Long id,
    Long applicationId,
    Long opportunityId,
    String opportunityTitle,
    OpportunityCategory category,
    Long ngoId,
    String ngoName,
    Long volunteerId,
    String volunteerName,
    String volunteerEmail,
    Double hoursLogged,
    AttendanceStatus attendanceStatus,
    String ngoFeedback,
    LocalDateTime completedAt,
    LocalDateTime createdAt
) {
}
