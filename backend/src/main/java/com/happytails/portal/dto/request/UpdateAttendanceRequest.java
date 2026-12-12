package com.happytails.portal.dto.request;

import com.happytails.portal.entity.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateAttendanceRequest(
        @NotNull(message = "Attendance status is required")
        AttendanceStatus attendanceStatus,
        String feedback
) {
}
