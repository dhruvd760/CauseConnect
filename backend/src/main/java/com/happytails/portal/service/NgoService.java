package com.happytails.portal.service;

import com.happytails.portal.dto.request.NgoRegisterRequest;
import com.happytails.portal.dto.request.NgoUpdateRequest;
import com.happytails.portal.dto.response.AuthResponse;
import com.happytails.portal.dto.response.NgoProfileResponse;
import com.happytails.portal.dto.response.NgoRegistrationResponse;
import com.happytails.portal.entity.NgoProfile;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.enums.AuthProvider;
import com.happytails.portal.entity.enums.NgoVerificationStatus;
import com.happytails.portal.entity.enums.Role;
import com.happytails.portal.exception.ResourceNotFoundException;
import com.happytails.portal.exception.UnauthorizedResourceAccessException;
import com.happytails.portal.repository.NgoProfileRepository;
import com.happytails.portal.repository.UserRepository;
import com.happytails.portal.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NgoService {

    private final NgoProfileRepository ngoProfileRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;

    @Transactional
    public NgoRegistrationResponse registerNgo(NgoRegisterRequest request) {
        String normalizedEmail = request.adminEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DataIntegrityViolationException("Email is already registered: " + normalizedEmail);
        }
        if (ngoProfileRepository.existsByRegistrationNumber(request.registrationNumber().trim())) {
            throw new DataIntegrityViolationException("Registration number is already registered.");
        }

        User adminUser = User.builder()
                .fullName(request.adminFullName().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.password()))
                .securityQuestion(request.securityQuestion() != null && !request.securityQuestion().isBlank()
                        ? request.securityQuestion().trim() : null)
                .securityAnswerHash(request.securityAnswer() != null && !request.securityAnswer().isBlank()
                        ? passwordEncoder.encode(request.securityAnswer().trim().toLowerCase()) : null)
                .phone(request.adminPhone())
                .provider(AuthProvider.LOCAL)
                .role(Role.NGO_ADMIN)
                .city(request.city())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .availableForRescue(false)
                .build();
        adminUser = userRepository.save(adminUser);

        NgoProfile ngoProfile = NgoProfile.builder()
                .organizationName(request.organizationName().trim())
                .registrationNumber(request.registrationNumber().trim())
                .missionStatement(request.missionStatement())
                .description(request.description())
                .contactEmail(request.contactEmail().trim().toLowerCase())
                .contactPhone(request.contactPhone())
                .websiteUrl(request.websiteUrl())
                .logoUrl(request.logoUrl())
                .address(request.address())
                .city(request.city())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .verified(false)
                .verificationStatus(NgoVerificationStatus.PENDING)
                .adminUser(adminUser)
                .build();
        ngoProfile = ngoProfileRepository.save(ngoProfile);

        AuthResponse authResponse = authService.issueTokens(adminUser);
        return NgoRegistrationResponse.of(authResponse, NgoProfileResponse.from(ngoProfile));
    }

    @Transactional(readOnly = true)
    public Page<NgoProfileResponse> getVerifiedNgos(Pageable pageable) {
        return ngoProfileRepository.findByVerifiedTrue(pageable)
                .map(NgoProfileResponse::from);
    }

    @Transactional(readOnly = true)
    public NgoProfileResponse getNgoById(Long id, UserPrincipal currentUser) {
        NgoProfile ngo = ngoProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NGO not found with id: " + id));
        if (!Boolean.TRUE.equals(ngo.getVerified())) {
            boolean isOwnerOrAdmin = currentUser != null && (
                    currentUser.getRole() == Role.ADMIN ||
                            ngo.getAdminUser().getId().equals(currentUser.getId())
            );
            if (!isOwnerOrAdmin) {
                throw new UnauthorizedResourceAccessException("This NGO profile is pending verification.");
            }
        }
        return NgoProfileResponse.from(ngo);
    }

    @Transactional(readOnly = true)
    public NgoProfileResponse getMyNgo(Long adminUserId) {
        NgoProfile ngo = ngoProfileRepository.findByAdminUserId(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("NGO profile not found for current user."));
        return NgoProfileResponse.from(ngo);
    }

    @Transactional
    public NgoProfileResponse updateNgo(Long id, NgoUpdateRequest request, UserPrincipal currentUser) {
        NgoProfile ngo = ngoProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NGO not found with id: " + id));

        if (currentUser.getRole() != Role.ADMIN && !ngo.getAdminUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedResourceAccessException("You do not have permission to update this NGO profile.");
        }

        ngo.setOrganizationName(request.organizationName().trim());
        ngo.setMissionStatement(request.missionStatement());
        ngo.setDescription(request.description());
        ngo.setContactEmail(request.contactEmail().trim().toLowerCase());
        ngo.setContactPhone(request.contactPhone());
        ngo.setWebsiteUrl(request.websiteUrl());
        ngo.setLogoUrl(request.logoUrl());
        ngo.setAddress(request.address());
        ngo.setCity(request.city());
        ngo.setLatitude(request.latitude());
        ngo.setLongitude(request.longitude());

        return NgoProfileResponse.from(ngoProfileRepository.save(ngo));
    }
}
