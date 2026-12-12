package com.happytails.portal.service;

import com.happytails.portal.dto.emergency.ClaimEmergencyCaseRequest;
import com.happytails.portal.dto.emergency.CreateEmergencyCaseRequest;
import com.happytails.portal.dto.emergency.EmergencyCaseResponse;
import com.happytails.portal.entity.EmergencyCase;
import com.happytails.portal.entity.NgoProfile;
import com.happytails.portal.entity.Opportunity;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.enums.EmergencyStatus;
import com.happytails.portal.entity.enums.OpportunityCategory;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.entity.enums.UrgencyLevel;
import com.happytails.portal.exception.BusinessRuleException;
import com.happytails.portal.exception.ResourceNotFoundException;
import com.happytails.portal.exception.UnauthorizedAccessException;
import com.happytails.portal.repository.EmergencyCaseRepository;
import com.happytails.portal.repository.NgoProfileRepository;
import com.happytails.portal.repository.OpportunityRepository;
import com.happytails.portal.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmergencyCaseService {

    private final EmergencyCaseRepository emergencyCaseRepository;
    private final UserRepository userRepository;
    private final NgoProfileRepository ngoProfileRepository;
    private final OpportunityRepository opportunityRepository;
    private final DtoMapper dtoMapper;

    @Transactional
    public EmergencyCaseResponse submitEmergencyCase(
        CreateEmergencyCaseRequest request,
        Long optionalReporterUserId
    ) {
        User reporter = optionalReporterUserId != null
            ? userRepository.findById(optionalReporterUserId).orElse(null)
            : null;

        EmergencyCase emergencyCase = EmergencyCase.builder()
            .reporterName(request.reporterName().trim())
            .reporterPhone(request.reporterPhone().trim())
            .reporterEmail(request.reporterEmail())
            .reportedBy(reporter)
            .animalType(request.animalType().trim())
            .title(request.title().trim())
            .description(request.description().trim())
            .locationAddress(request.locationAddress().trim())
            .city(request.city().trim())
            .latitude(request.latitude())
            .longitude(request.longitude())
            .urgency(request.urgency() != null ? request.urgency() : UrgencyLevel.EMERGENCY)
            .status(EmergencyStatus.REPORTED)
            .photoUrl(request.photoUrl())
            .build();

        EmergencyCase saved = emergencyCaseRepository.save(emergencyCase);
        return dtoMapper.toEmergencyCaseResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<EmergencyCaseResponse> listEmergencyCases(
        EmergencyStatus status,
        String city,
        Pageable pageable
    ) {
        Specification<EmergencyCase> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (city != null && !city.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("city")), city.trim().toLowerCase()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        return emergencyCaseRepository.findAll(spec, pageable).map(dtoMapper::toEmergencyCaseResponse);
    }

    @Transactional(readOnly = true)
    public EmergencyCaseResponse getEmergencyCaseById(Long caseId) {
        EmergencyCase emergency = emergencyCaseRepository.findById(caseId)
            .orElseThrow(() -> new ResourceNotFoundException("Emergency case not found with id: " + caseId));
        return dtoMapper.toEmergencyCaseResponse(emergency);
    }

    @Transactional
    public EmergencyCaseResponse claimEmergencyCase(
        Long caseId,
        Long adminUserId,
        ClaimEmergencyCaseRequest request
    ) {
        EmergencyCase emergency = emergencyCaseRepository.findById(caseId)
            .orElseThrow(() -> new ResourceNotFoundException("Emergency case not found with id: " + caseId));

        if (emergency.getStatus() == EmergencyStatus.RESOLVED) {
            throw new BusinessRuleException("Resolved emergency cases cannot be claimed.");
        }

        NgoProfile ngo = ngoProfileRepository.findByAdminUserId(adminUserId)
            .orElseThrow(() -> new ResourceNotFoundException("NGO profile not found for current admin."));

        emergency.setAssignedNgo(ngo);

        if (request != null && request.createRescueOpportunity() && emergency.getLinkedOpportunity() == null) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime start = request.startDateTime() != null ? request.startDateTime() : now.plusHours(1);
            LocalDateTime end = request.endDateTime() != null ? request.endDateTime() : start.plusHours(4);
            if (!end.isAfter(start)) {
                throw new BusinessRuleException("Rescue opportunity end time must be after start time.");
            }

            Opportunity rescueOpp = Opportunity.builder()
                .ngo(ngo)
                .title("[URGENT RESCUE] " + emergency.getTitle())
                .description(emergency.getDescription())
                .category(OpportunityCategory.RESCUE_OPERATION)
                .urgency(emergency.getUrgency())
                .locationAddress(emergency.getLocationAddress())
                .city(emergency.getCity())
                .latitude(emergency.getLatitude())
                .longitude(emergency.getLongitude())
                .startDateTime(start)
                .endDateTime(end)
                .applicationDeadline(end)
                .maxVolunteers(request.maxVolunteers() != null ? request.maxVolunteers() : 5)
                .creditedHours(request.creditedHours() != null ? request.creditedHours() : 4.0)
                .status(OpportunityStatus.UPCOMING)
                .bannerImageUrl(emergency.getPhotoUrl())
                .build();

            Opportunity savedOpp = opportunityRepository.save(rescueOpp);
            emergency.setLinkedOpportunity(savedOpp);
            emergency.setStatus(EmergencyStatus.CONVERTED_TO_OPPORTUNITY);
        } else {
            emergency.setStatus(EmergencyStatus.DISPATCHED);
        }

        EmergencyCase saved = emergencyCaseRepository.save(emergency);
        return dtoMapper.toEmergencyCaseResponse(saved);
    }

    @Transactional
    public EmergencyCaseResponse resolveEmergencyCase(Long caseId, Long adminUserId) {
        EmergencyCase emergency = emergencyCaseRepository.findById(caseId)
            .orElseThrow(() -> new ResourceNotFoundException("Emergency case not found with id: " + caseId));

        NgoProfile ngo = ngoProfileRepository.findByAdminUserId(adminUserId)
            .orElseThrow(() -> new ResourceNotFoundException("NGO profile not found for current admin."));

        if (emergency.getAssignedNgo() != null && !emergency.getAssignedNgo().getId().equals(ngo.getId())) {
            throw new UnauthorizedAccessException("Only the assigned NGO can resolve this emergency case.");
        }

        if (emergency.getAssignedNgo() == null) {
            emergency.setAssignedNgo(ngo);
        }
        emergency.setStatus(EmergencyStatus.RESOLVED);
        return dtoMapper.toEmergencyCaseResponse(emergencyCaseRepository.save(emergency));
    }
}
