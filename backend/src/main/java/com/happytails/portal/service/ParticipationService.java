package com.happytails.portal.service;

import com.happytails.portal.dto.request.UpdateAttendanceRequest;
import com.happytails.portal.dto.request.UpdateHoursRequest;
import com.happytails.portal.dto.response.ParticipationRecordResponse;
import com.happytails.portal.entity.NgoProfile;
import com.happytails.portal.entity.ParticipationRecord;
import com.happytails.portal.entity.enums.AttendanceStatus;
import com.happytails.portal.entity.enums.Role;
import com.happytails.portal.exception.InvalidOperationException;
import com.happytails.portal.exception.ResourceNotFoundException;
import com.happytails.portal.exception.UnauthorizedResourceAccessException;
import com.happytails.portal.repository.NgoProfileRepository;
import com.happytails.portal.repository.ParticipationRecordRepository;
import com.happytails.portal.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ParticipationService {

    private final ParticipationRecordRepository participationRecordRepository;
    private final NgoProfileRepository ngoProfileRepository;

    @Transactional(readOnly = true)
    public Page<ParticipationRecordResponse> getVolunteerParticipations(Long volunteerId, Pageable pageable) {
        return participationRecordRepository.findByVolunteerId(volunteerId, pageable)
                .map(ParticipationRecordResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<ParticipationRecordResponse> getNgoParticipations(Long adminUserId, Pageable pageable) {
        NgoProfile ngo = ngoProfileRepository.findByAdminUserId(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("NGO profile not found for current user."));
        return participationRecordRepository.findByNgoId(ngo.getId(), pageable)
                .map(ParticipationRecordResponse::from);
    }

    @Transactional
    public ParticipationRecordResponse updateHours(Long participationId, UpdateHoursRequest request, UserPrincipal currentUser) {
        if (request.hours() < 0) {
            throw new InvalidOperationException("Hours cannot be negative.");
        }

        ParticipationRecord record = participationRecordRepository.findById(participationId)
                .orElseThrow(() -> new ResourceNotFoundException("Participation record not found with id: " + participationId));

        verifyNgoOwnership(record, currentUser);

        record.setHoursLogged(request.hours());
        if (request.feedback() != null) {
            record.setNgoFeedback(request.feedback());
        }
        return ParticipationRecordResponse.from(participationRecordRepository.save(record));
    }

    @Transactional
    public ParticipationRecordResponse updateAttendance(Long participationId, UpdateAttendanceRequest request, UserPrincipal currentUser) {
        ParticipationRecord record = participationRecordRepository.findById(participationId)
                .orElseThrow(() -> new ResourceNotFoundException("Participation record not found with id: " + participationId));

        return applyAttendanceUpdate(record, request, currentUser);
    }

    @Transactional
    public ParticipationRecordResponse markAttendanceByApplication(Long applicationId, UpdateAttendanceRequest request, UserPrincipal currentUser) {
        ParticipationRecord record = participationRecordRepository.findByApplicationId(applicationId)
                .orElseThrow(() -> new InvalidOperationException("Only approved applications have participation records eligible for attendance."));

        return applyAttendanceUpdate(record, request, currentUser);
    }

    private ParticipationRecordResponse applyAttendanceUpdate(
            ParticipationRecord record,
            UpdateAttendanceRequest request,
            UserPrincipal currentUser
    ) {
        verifyNgoOwnership(record, currentUser);

        AttendanceStatus status = request.attendanceStatus();
        record.setAttendanceStatus(status);

        if (status == AttendanceStatus.PRESENT || status == AttendanceStatus.COMPLETED) {
            if (record.getCompletedAt() == null) {
                record.setCompletedAt(LocalDateTime.now());
            }
            if (record.getHoursLogged() == null || record.getHoursLogged() == 0.0) {
                record.setHoursLogged(record.getOpportunity().getCreditedHours());
            }
        } else if (status == AttendanceStatus.ABSENT || status == AttendanceStatus.NO_SHOW) {
            record.setHoursLogged(0.0);
        }

        if (request.feedback() != null) {
            record.setNgoFeedback(request.feedback());
        }
        return ParticipationRecordResponse.from(participationRecordRepository.save(record));
    }

    private void verifyNgoOwnership(ParticipationRecord record, UserPrincipal currentUser) {
        if (currentUser.getRole() != Role.ADMIN
                && !record.getNgo().getAdminUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedResourceAccessException("You do not have permission to modify this participation record.");
        }
    }
}
