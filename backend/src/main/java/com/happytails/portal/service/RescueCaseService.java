package com.happytails.portal.service;

import com.happytails.portal.dto.request.RescueCaseRequest;
import com.happytails.portal.dto.request.UpdateCaseStatusRequest;
import com.happytails.portal.dto.response.RescueCaseResponse;
import com.happytails.portal.entity.NgoProfile;
import com.happytails.portal.entity.RescueCase;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.enums.RescueCaseStatus;
import com.happytails.portal.entity.enums.Role;
import com.happytails.portal.entity.enums.UrgencyLevel;
import com.happytails.portal.exception.ResourceNotFoundException;
import com.happytails.portal.exception.UnauthorizedResourceAccessException;
import com.happytails.portal.repository.NgoProfileRepository;
import com.happytails.portal.repository.RescueCaseRepository;
import com.happytails.portal.repository.UserRepository;
import com.happytails.portal.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RescueCaseService {

    private final RescueCaseRepository rescueCaseRepository;
    private final UserRepository userRepository;
    private final NgoProfileRepository ngoProfileRepository;

    @Transactional
    public RescueCaseResponse createCase(RescueCaseRequest request, UserPrincipal currentUser) {
        User reporter = null;
        if (currentUser != null) {
            reporter = userRepository.findById(currentUser.getId()).orElse(null);
        }

        RescueCase rescueCase = RescueCase.builder()
                .reporter(reporter)
                .animalType(request.animalType().trim())
                .description(request.description())
                .locationAddress(request.locationAddress().trim())
                .city(request.city().trim())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .contactName(request.contactName().trim())
                .contactPhone(request.contactPhone().trim())
                .urgency(request.urgency() != null ? request.urgency() : UrgencyLevel.HIGH)
                .status(RescueCaseStatus.REPORTED)
                .imageUrl(request.imageUrl())
                .build();

        return RescueCaseResponse.from(rescueCaseRepository.save(rescueCase));
    }

    @Transactional(readOnly = true)
    public RescueCaseResponse getCaseById(Long id, UserPrincipal currentUser) {
        RescueCase rescueCase = rescueCaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue case not found with id: " + id));

        boolean isPrivileged = currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.NGO_ADMIN;
        boolean isReporter = rescueCase.getReporter() != null && rescueCase.getReporter().getId().equals(currentUser.getId());

        if (!isPrivileged && !isReporter) {
            throw new UnauthorizedResourceAccessException("You do not have permission to view this rescue case.");
        }

        return RescueCaseResponse.from(rescueCase);
    }

    @Transactional(readOnly = true)
    public Page<RescueCaseResponse> getCases(UserPrincipal currentUser, Pageable pageable) {
        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.NGO_ADMIN) {
            return rescueCaseRepository.findAll(pageable).map(RescueCaseResponse::from);
        }
        return rescueCaseRepository.findByReporterId(currentUser.getId(), pageable)
                .map(RescueCaseResponse::from);
    }

    @Transactional
    public RescueCaseResponse updateCaseStatus(Long id, UpdateCaseStatusRequest request, UserPrincipal currentUser) {
        if (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.NGO_ADMIN) {
            throw new UnauthorizedResourceAccessException("Only NGO admins or platform admins can update rescue case status.");
        }

        RescueCase rescueCase = rescueCaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue case not found with id: " + id));

        rescueCase.setStatus(request.status());
        if (request.assignedNgoId() != null) {
            NgoProfile ngo = ngoProfileRepository.findById(request.assignedNgoId())
                    .orElseThrow(() -> new ResourceNotFoundException("NGO not found with id: " + request.assignedNgoId()));
            rescueCase.setAssignedNgo(ngo);
        } else if (request.status() == RescueCaseStatus.ASSIGNED && currentUser.getRole() == Role.NGO_ADMIN && rescueCase.getAssignedNgo() == null) {
            ngoProfileRepository.findByAdminUserId(currentUser.getId()).ifPresent(rescueCase::setAssignedNgo);
        }

        return RescueCaseResponse.from(rescueCaseRepository.save(rescueCase));
    }
}
