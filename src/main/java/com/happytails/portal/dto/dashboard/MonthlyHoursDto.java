package com.happytails.portal.dto.dashboard;

public record MonthlyHoursDto(
    String yearMonth,
    String label,
    double hours
) {
}
