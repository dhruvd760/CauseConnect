package com.happytails.portal.service;

import com.happytails.portal.dto.dashboard.AdminDashboardResponse;
import com.happytails.portal.dto.request.RejectNgoRequest;
import com.happytails.portal.dto.request.UpdateUserStatusRequest;
import com.happytails.portal.dto.response.NgoProfileResponse;
import com.happytails.portal.dto.response.OpportunityResponse;
import com.happytails.portal.dto.response.UserResponse;
import com.happytails.portal.entity.NgoProfile;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.enums.ApplicationStatus;
import com.happytails.portal.entity.enums.NgoVerificationStatus;
import com.happytails.portal.entity.enums.Role;
import com.happytails.portal.exception.InvalidOperationException;
import com.happytails.portal.exception.ResourceNotFoundException;
import com.happytails.portal.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final NgoProfileRepository ngoProfileRepository;
    private final OpportunityRepository opportunityRepository;
    private final VolunteerApplicationRepository applicationRepository;
    private final ParticipationRecordRepository participationRecordRepository;

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard() {
        return new AdminDashboardResponse(
                userRepository.count(),
                ngoProfileRepository.count(),
                ngoProfileRepository.countByVerificationStatus(NgoVerificationStatus.PENDING),
                ngoProfileRepository.countByVerificationStatus(NgoVerificationStatus.VERIFIED),
                ngoProfileRepository.countByVerificationStatus(NgoVerificationStatus.REJECTED),
                userRepository.countByRole(Role.VOLUNTEER),
                opportunityRepository.count(),
                applicationRepository.count(),
                participationRecordRepository.count()
        );
    }

    @Transactional(readOnly = true)
    public Page<NgoProfileResponse> getNgos(NgoVerificationStatus status, Pageable pageable) {
        if (status != null) {
            return ngoProfileRepository.findByVerificationStatus(status, pageable)
                    .map(NgoProfileResponse::from);
        }
        return ngoProfileRepository.findAll(pageable).map(NgoProfileResponse::from);
    }

    @Transactional
    public NgoProfileResponse verifyNgo(Long ngoId) {
        NgoProfile ngo = ngoProfileRepository.findById(ngoId)
                .orElseThrow(() -> new ResourceNotFoundException("NGO not found with id: " + ngoId));
        ngo.setVerificationStatus(NgoVerificationStatus.VERIFIED);
        ngo.setVerified(true);
        ngo.setRejectionReason(null);
        return NgoProfileResponse.from(ngoProfileRepository.save(ngo));
    }

    @Transactional
    public NgoProfileResponse rejectNgo(Long ngoId, RejectNgoRequest request) {
        NgoProfile ngo = ngoProfileRepository.findById(ngoId)
                .orElseThrow(() -> new ResourceNotFoundException("NGO not found with id: " + ngoId));
        ngo.setVerificationStatus(NgoVerificationStatus.REJECTED);
        ngo.setVerified(false);
        ngo.setRejectionReason(request.reason().trim());
        return NgoProfileResponse.from(ngoProfileRepository.save(ngo));
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserResponse::from);
    }

    @Transactional
    public UserResponse updateUserStatus(Long userId, UpdateUserStatusRequest request, Long currentAdminId) {
        if (userId.equals(currentAdminId) && Boolean.FALSE.equals(request.active())) {
            throw new InvalidOperationException("You cannot deactivate your own admin account.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        user.setActive(request.active());
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public Page<OpportunityResponse> getAllEvents(Pageable pageable) {
        return opportunityRepository.findAll(pageable)
                .map(opp -> OpportunityResponse.from(opp,
                        applicationRepository.countByOpportunityIdAndStatus(opp.getId(), ApplicationStatus.ACCEPTED)));
    }
}
