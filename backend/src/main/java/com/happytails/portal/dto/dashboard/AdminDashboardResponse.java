package com.happytails.portal.dto.dashboard;

public record AdminDashboardResponse(
        long totalUsers,
        long totalNgos,
        long pendingNgos,
        long verifiedNgos,
        long rejectedNgos,
        long totalVolunteers,
        long totalEvents,
        long totalApplications,
        long totalParticipations
) {
}
