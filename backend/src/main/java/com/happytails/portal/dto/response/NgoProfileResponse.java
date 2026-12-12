package com.happytails.portal.dto.response;

import com.happytails.portal.entity.NgoProfile;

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
        Boolean verified,
        Long adminUserId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static NgoProfileResponse from(NgoProfile ngo) {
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
                ngo.getVerified(),
                ngo.getAdminUser().getId(),
                ngo.getCreatedAt(),
                ngo.getUpdatedAt()
        );
    }
}
