package com.happytails.portal.repository;

import com.happytails.portal.entity.ParticipationRecord;
import com.happytails.portal.entity.enums.AttendanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ParticipationRecordRepository extends JpaRepository<ParticipationRecord, Long> {

    Optional<ParticipationRecord> findByApplicationId(Long applicationId);

    boolean existsByApplicationId(Long applicationId);

    Page<ParticipationRecord> findByVolunteerId(Long volunteerId, Pageable pageable);

    Page<ParticipationRecord> findByNgoId(Long ngoId, Pageable pageable);

    List<ParticipationRecord> findByVolunteerIdAndAttendanceStatus(Long volunteerId, AttendanceStatus status);

    long countByVolunteerIdAndAttendanceStatus(Long volunteerId, AttendanceStatus status);

    @Query("SELECT COALESCE(SUM(p.hoursLogged), 0.0) FROM ParticipationRecord p WHERE p.volunteer.id = :volunteerId AND p.attendanceStatus IN ('COMPLETED', 'PRESENT')")
    Double sumCompletedHoursByVolunteerId(@Param("volunteerId") Long volunteerId);

    @Query("SELECT COALESCE(SUM(p.hoursLogged), 0.0) FROM ParticipationRecord p WHERE p.attendanceStatus IN ('COMPLETED', 'PRESENT')")
    Double sumAllCompletedHours();
}
