package com.happytails.portal.dto.participation;

import com.happytails.portal.entity.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record UpdateParticipationHoursRequest(
    @NotNull(message = "Hours logged is required")
    @PositiveOrZero(message = "Hours logged cannot be negative")
    Double hoursLogged,

    AttendanceStatus attendanceStatus,

    @Size(max = 2000, message = "Feedback must not exceed 2000 characters")
    String ngoFeedback
) {
}
