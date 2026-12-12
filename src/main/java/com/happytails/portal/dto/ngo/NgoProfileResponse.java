package com.happytails.portal.dto.ngo;

import java.time.LocalDateTime;

public record NgoProfileResponse(
    Long id,
    String organizationName,
    String registrationNumber,
    String missionStatement,
    String description,
    String contactEmail,
    String contactPhone,
    String websiteUrl,
    String logoUrl,
    String address,
    String city,
    Double latitude,
    Double longitude,
    boolean verified,
    Long adminUserId,
    String adminFullName,
    long upcomingOpportunitiesCount,
    long completedInitiativesCount,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
