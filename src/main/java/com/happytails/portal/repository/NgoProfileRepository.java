package com.happytails.portal.repository;

import com.happytails.portal.entity.NgoProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface NgoProfileRepository extends JpaRepository<NgoProfile, Long>, JpaSpecificationExecutor<NgoProfile> {

    Optional<NgoProfile> findByAdminUserId(Long adminUserId);

    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);

    boolean existsByRegistrationNumberIgnoreCaseAndIdNot(String registrationNumber, Long id);

    long countByVerifiedTrue();
}
