package com.happytails.portal.service;

import com.happytails.portal.dto.ngo.NgoAuthResponse;
import com.happytails.portal.dto.ngo.NgoProfileResponse;
import com.happytails.portal.dto.ngo.NgoRegistrationRequest;
import com.happytails.portal.dto.ngo.NgoUpdateRequest;
import com.happytails.portal.entity.NgoProfile;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.enums.AuthProvider;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.entity.enums.UserRole;
import com.happytails.portal.exception.DuplicateResourceException;
import com.happytails.portal.exception.ResourceNotFoundException;
import com.happytails.portal.exception.UnauthorizedAccessException;
import com.happytails.portal.repository.NgoProfileRepository;
import com.happytails.portal.repository.OpportunityRepository;
import com.happytails.portal.repository.UserRepository;
import com.happytails.portal.security.JwtService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NgoService {

    private final NgoProfileRepository ngoProfileRepository;
    private final UserRepository userRepository;
    private final OpportunityRepository opportunityRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final DtoMapper dtoMapper;

    @Transactional
    public NgoAuthResponse registerNgo(NgoRegistrationRequest request) {
        String normalizedEmail = request.adminEmail().trim().toLowerCase();
        String normalizedRegNumber = request.registrationNumber().trim();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with email " + normalizedEmail + " already exists.");
        }
        if (ngoProfileRepository.existsByRegistrationNumberIgnoreCase(normalizedRegNumber)) {
            throw new DuplicateResourceException(
                "An NGO with registration number " + normalizedRegNumber + " is already registered."
            );
        }

        User adminUser = User.builder()
            .fullName(request.adminFullName().trim())
            .email(normalizedEmail)
            .passwordHash(passwordEncoder.encode(request.adminPassword()))
            .phone(request.adminPhone())
            .provider(AuthProvider.LOCAL)
            .role(UserRole.NGO_ADMIN)
            .city(request.city().trim())
            .latitude(request.latitude())
            .longitude(request.longitude())
            .availableForRescue(false)
            .build();
        User savedAdmin = userRepository.save(adminUser);

        NgoProfile ngoProfile = NgoProfile.builder()
            .organizationName(request.organizationName().trim())
            .registrationNumber(normalizedRegNumber)
            .missionStatement(request.missionStatement())
            .description(request.description())
            .contactEmail(request.contactEmail().trim().toLowerCase())
            .contactPhone(request.contactPhone())
            .websiteUrl(request.websiteUrl())
            .logoUrl(request.logoUrl())
            .address(request.address())
            .city(request.city().trim())
            .latitude(request.latitude())
            .longitude(request.longitude())
            .verified(true)
            .adminUser(savedAdmin)
            .build();
        NgoProfile savedNgo = ngoProfileRepository.save(ngoProfile);

        String accessToken = jwtService.generateAccessToken(savedAdmin);
        String refreshToken = jwtService.generateRefreshToken(savedAdmin);

        return new NgoAuthResponse(
            accessToken,
            refreshToken,
            "Bearer",
            jwtService.getAccessExpirationSeconds(),
            dtoMapper.toUserResponse(savedAdmin),
            toEnrichedNgoResponse(savedNgo)
        );
    }

    @Transactional(readOnly = true)
    public Page<NgoProfileResponse> listNgos(String city, Boolean verified, String keyword, Pageable pageable) {
        Specification<NgoProfile> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (city != null && !city.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("city")), city.trim().toLowerCase()));
            }
            if (verified != null) {
                predicates.add(cb.equal(root.get("verified"), verified));
            }
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("organizationName")), pattern),
                    cb.like(cb.lower(root.get("missionStatement")), pattern),
                    cb.like(cb.lower(root.get("city")), pattern)
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        return ngoProfileRepository.findAll(spec, pageable).map(this::toEnrichedNgoResponse);
    }

    @Transactional(readOnly = true)
    public NgoProfileResponse getNgoById(Long ngoId) {
        NgoProfile ngo = ngoProfileRepository.findById(ngoId)
            .orElseThrow(() -> new ResourceNotFoundException("NGO not found with id: " + ngoId));
        return toEnrichedNgoResponse(ngo);
    }

    @Transactional(readOnly = true)
    public NgoProfileResponse getMyNgo(Long adminUserId) {
        NgoProfile ngo = ngoProfileRepository.findByAdminUserId(adminUserId)
            .orElseThrow(() -> new ResourceNotFoundException("NGO profile not found for current admin."));
        return toEnrichedNgoResponse(ngo);
    }

    @Transactional
    public NgoProfileResponse updateNgo(Long ngoId, Long currentAdminUserId, NgoUpdateRequest request) {
        NgoProfile ngo = ngoProfileRepository.findById(ngoId)
            .orElseThrow(() -> new ResourceNotFoundException("NGO not found with id: " + ngoId));

        if (!ngo.getAdminUser().getId().equals(currentAdminUserId)) {
            throw new UnauthorizedAccessException("You do not have permission to update this NGO profile.");
        }

        ngo.setOrganizationName(request.organizationName().trim());
        ngo.setMissionStatement(request.missionStatement());
        ngo.setDescription(request.description());
        ngo.setContactEmail(request.contactEmail().trim().toLowerCase());
        ngo.setContactPhone(request.contactPhone());
        ngo.setWebsiteUrl(request.websiteUrl());
        ngo.setLogoUrl(request.logoUrl());
        ngo.setAddress(request.address());
        ngo.setCity(request.city().trim());
        ngo.setLatitude(request.latitude());
        ngo.setLongitude(request.longitude());

        NgoProfile updated = ngoProfileRepository.save(ngo);
        return toEnrichedNgoResponse(updated);
    }

    private NgoProfileResponse toEnrichedNgoResponse(NgoProfile ngo) {
        long upcomingCount = opportunityRepository.countByNgoIdAndStatus(ngo.getId(), OpportunityStatus.UPCOMING);
        long completedCount = opportunityRepository.countByNgoIdAndStatus(ngo.getId(), OpportunityStatus.COMPLETED);
        return dtoMapper.toNgoProfileResponse(ngo, upcomingCount, completedCount);
    }
}
