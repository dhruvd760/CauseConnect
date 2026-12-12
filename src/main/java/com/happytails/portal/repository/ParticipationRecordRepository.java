package com.happytails.portal.repository;

import com.happytails.portal.entity.ParticipationRecord;
import com.happytails.portal.entity.enums.AttendanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ParticipationRecordRepository extends JpaRepository<ParticipationRecord, Long> {

    Optional<ParticipationRecord> findByApplicationId(Long applicationId);

    List<ParticipationRecord> findByOpportunityId(Long opportunityId);

    @EntityGraph(attributePaths = {"opportunity", "ngo", "volunteer"})
    Page<ParticipationRecord> findByVolunteerIdOrderByCreatedAtDesc(Long volunteerId, Pageable pageable);

    @EntityGraph(attributePaths = {"opportunity", "ngo", "volunteer"})
    Page<ParticipationRecord> findByNgoIdOrderByCreatedAtDesc(Long ngoId, Pageable pageable);

    @EntityGraph(attributePaths = {"opportunity", "ngo"})
    List<ParticipationRecord> findByVolunteerIdAndAttendanceStatusOrderByCompletedAtDesc(
        Long volunteerId,
        AttendanceStatus attendanceStatus
    );

    long countByVolunteerIdAndAttendanceStatus(Long volunteerId, AttendanceStatus attendanceStatus);

    long countByOpportunityIdAndAttendanceStatus(Long opportunityId, AttendanceStatus attendanceStatus);

    @Query("""
        SELECT COALESCE(SUM(p.hoursLogged), 0.0)
        FROM ParticipationRecord p
        WHERE p.volunteer.id = :volunteerId AND p.attendanceStatus = :status
        """)
    Double sumHoursByVolunteerIdAndStatus(
        @Param("volunteerId") Long volunteerId,
        @Param("status") AttendanceStatus status
    );

    @Query("""
        SELECT COALESCE(SUM(p.hoursLogged), 0.0)
        FROM ParticipationRecord p
        WHERE p.opportunity.id = :opportunityId AND p.attendanceStatus = :status
        """)
    Double sumHoursByOpportunityIdAndStatus(
        @Param("opportunityId") Long opportunityId,
        @Param("status") AttendanceStatus status
    );

    @Query("""
        SELECT COALESCE(SUM(p.hoursLogged), 0.0)
        FROM ParticipationRecord p
        WHERE p.attendanceStatus = :status
        """)
    Double sumTotalHoursByStatus(@Param("status") AttendanceStatus status);

    @Query("""
        SELECT p.opportunity.category, COALESCE(SUM(p.hoursLogged), 0.0)
        FROM ParticipationRecord p
        WHERE p.volunteer.id = :volunteerId AND p.attendanceStatus = :status
        GROUP BY p.opportunity.category
        """)
    List<Object[]> sumHoursByCategoryForVolunteer(
        @Param("volunteerId") Long volunteerId,
        @Param("status") AttendanceStatus status
    );

    @Query("""
        SELECT p FROM ParticipationRecord p
        JOIN FETCH p.ngo n
        JOIN FETCH n.adminUser
        JOIN FETCH p.opportunity
        JOIN FETCH p.volunteer
        WHERE p.id = :id
        """)
    Optional<ParticipationRecord> findByIdWithDetails(@Param("id") Long id);
}
