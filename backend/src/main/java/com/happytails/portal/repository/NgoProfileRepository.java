package com.happytails.portal.repository;

import com.happytails.portal.entity.NgoProfile;
import com.happytails.portal.entity.enums.NgoVerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NgoProfileRepository extends JpaRepository<NgoProfile, Long> {
    Optional<NgoProfile> findByAdminUserId(Long adminUserId);

    Optional<NgoProfile> findByAdminUserEmail(String email);

    boolean existsByRegistrationNumber(String registrationNumber);

    Page<NgoProfile> findByVerifiedTrue(Pageable pageable);

    Page<NgoProfile> findByVerificationStatus(NgoVerificationStatus status, Pageable pageable);

    long countByVerifiedTrue();

    long countByVerificationStatus(NgoVerificationStatus status);
}
