package com.happytails.portal.repository;

import com.happytails.portal.entity.User;
import com.happytails.portal.entity.enums.UserRole;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    long countByRole(UserRole role);

    @EntityGraph(attributePaths = "skills")
    Optional<User> findWithSkillsById(Long id);
}
