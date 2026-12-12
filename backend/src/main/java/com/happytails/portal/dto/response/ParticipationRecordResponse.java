package com.happytails.portal.dto.response;

import com.happytails.portal.entity.ParticipationRecord;
import com.happytails.portal.entity.enums.AttendanceStatus;
import com.happytails.portal.entity.enums.OpportunityCategory;

import java.time.LocalDateTime;

public record ParticipationRecordResponse(
        Long id,
        Long applicationId,
        Long volunteerId,
        String volunteerName,
        String volunteerEmail,
        Long opportunityId,
        String opportunityTitle,
        OpportunityCategory opportunityCategory,
        Long ngoId,
        String ngoName,
        Double hoursLogged,
        AttendanceStatus attendanceStatus,
        String ngoFeedback,
        LocalDateTime completedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ParticipationRecordResponse from(ParticipationRecord record) {
        return new ParticipationRecordResponse(
                record.getId(),
                record.getApplication().getId(),
                record.getVolunteer().getId(),
                record.getVolunteer().getFullName(),
                record.getVolunteer().getEmail(),
                record.getOpportunity().getId(),
                record.getOpportunity().getTitle(),
                record.getOpportunity().getCategory(),
                record.getNgo().getId(),
                record.getNgo().getOrganizationName(),
                record.getHoursLogged(),
                record.getAttendanceStatus(),
                record.getNgoFeedback(),
                record.getCompletedAt(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }
}
