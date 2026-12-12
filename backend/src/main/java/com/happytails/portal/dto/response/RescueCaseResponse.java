package com.happytails.portal.dto.response;

import com.happytails.portal.entity.RescueCase;
import com.happytails.portal.entity.enums.RescueCaseStatus;
import com.happytails.portal.entity.enums.UrgencyLevel;

import java.time.LocalDateTime;

public record RescueCaseResponse(
        Long id,
        Long reporterId,
        String animalType,
        String description,
        String locationAddress,
        String city,
        Double latitude,
        Double longitude,
        String contactName,
        String contactPhone,
        UrgencyLevel urgency,
        RescueCaseStatus status,
        Long assignedNgoId,
        String assignedNgoName,
        String imageUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static RescueCaseResponse from(RescueCase rescueCase) {
        return new RescueCaseResponse(
                rescueCase.getId(),
                rescueCase.getReporter() != null ? rescueCase.getReporter().getId() : null,
                rescueCase.getAnimalType(),
                rescueCase.getDescription(),
                rescueCase.getLocationAddress(),
                rescueCase.getCity(),
                rescueCase.getLatitude(),
                rescueCase.getLongitude(),
                rescueCase.getContactName(),
                rescueCase.getContactPhone(),
                rescueCase.getUrgency(),
                rescueCase.getStatus(),
                rescueCase.getAssignedNgo() != null ? rescueCase.getAssignedNgo().getId() : null,
                rescueCase.getAssignedNgo() != null ? rescueCase.getAssignedNgo().getOrganizationName() : null,
                rescueCase.getImageUrl(),
                rescueCase.getCreatedAt(),
                rescueCase.getUpdatedAt()
        );
    }
}
