package com.happytails.portal.service;

import com.happytails.portal.dto.dashboard.MonthlyHoursDto;
import com.happytails.portal.dto.dashboard.RecentCompletedActivityDto;
import com.happytails.portal.dto.dashboard.VolunteerDashboardResponse;
import com.happytails.portal.dto.participation.ParticipationRecordResponse;
import com.happytails.portal.dto.participation.UpdateParticipationHoursRequest;
import com.happytails.portal.entity.NgoProfile;
import com.happytails.portal.entity.ParticipationRecord;
import com.happytails.portal.entity.enums.ApplicationStatus;
import com.happytails.portal.entity.enums.AttendanceStatus;
import com.happytails.portal.entity.enums.ImpactTier;
import com.happytails.portal.entity.enums.OpportunityCategory;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.exception.ResourceNotFoundException;
import com.happytails.portal.exception.UnauthorizedAccessException;
import com.happytails.portal.repository.NgoProfileRepository;
import com.happytails.portal.repository.ParticipationRecordRepository;
import com.happytails.portal.repository.VolunteerApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ParticipationService {

    private static final DateTimeFormatter LABEL_FORMATTER = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private final ParticipationRecordRepository participationRecordRepository;
    private final VolunteerApplicationRepository applicationRepository;
    private final NgoProfileRepository ngoProfileRepository;
    private final DtoMapper dtoMapper;

    @Transactional(readOnly = true)
    public Page<ParticipationRecordResponse> getVolunteerParticipations(Long volunteerId, Pageable pageable) {
        return participationRecordRepository.findByVolunteerIdOrderByCreatedAtDesc(volunteerId, pageable)
            .map(dtoMapper::toParticipationResponse);
    }

    @Transactional(readOnly = true)
    public Page<ParticipationRecordResponse> getNgoParticipations(Long adminUserId, Pageable pageable) {
        NgoProfile ngo = ngoProfileRepository.findByAdminUserId(adminUserId)
            .orElseThrow(() -> new ResourceNotFoundException("NGO profile not found for current admin."));
        return participationRecordRepository.findByNgoIdOrderByCreatedAtDesc(ngo.getId(), pageable)
            .map(dtoMapper::toParticipationResponse);
    }

    @Transactional
    public ParticipationRecordResponse adjustParticipationHours(
        Long participationId,
        Long adminUserId,
        UpdateParticipationHoursRequest request
    ) {
        ParticipationRecord record = participationRecordRepository.findByIdWithDetails(participationId)
            .orElseThrow(() -> new ResourceNotFoundException("Participation record not found with id: " + participationId));

        if (!record.getNgo().getAdminUser().getId().equals(adminUserId)) {
            throw new UnauthorizedAccessException("You do not have permission to adjust hours for this NGO.");
        }

        record.setHoursLogged(request.hoursLogged());
        if (request.attendanceStatus() != null) {
            record.setAttendanceStatus(request.attendanceStatus());
            if (request.attendanceStatus() == AttendanceStatus.COMPLETED && record.getCompletedAt() == null) {
                record.setCompletedAt(LocalDateTime.now());
            }
        }
        if (request.ngoFeedback() != null) {
            record.setNgoFeedback(request.ngoFeedback());
        }

        ParticipationRecord updated = participationRecordRepository.save(record);
        return dtoMapper.toParticipationResponse(updated);
    }

    @Transactional(readOnly = true)
    public VolunteerDashboardResponse getVolunteerDashboard(Long volunteerId) {
        Double rawTotalHours = participationRecordRepository.sumHoursByVolunteerIdAndStatus(
            volunteerId, AttendanceStatus.COMPLETED
        );
        double totalHoursContributed = rawTotalHours != null ? rawTotalHours : 0.0;

        long completedActivitiesCount = participationRecordRepository.countByVolunteerIdAndAttendanceStatus(
            volunteerId, AttendanceStatus.COMPLETED
        );
        long upcomingActivitiesCount = applicationRepository.countByVolunteerIdAndStatusAndOpportunityStatus(
            volunteerId, ApplicationStatus.ACCEPTED, OpportunityStatus.UPCOMING
        );
        long pendingApplicationsCount = applicationRepository.countByVolunteerIdAndStatus(
            volunteerId, ApplicationStatus.PENDING
        );

        ImpactTier impactTier = ImpactTier.fromHours(totalHoursContributed);

        Map<OpportunityCategory, Double> hoursByCategory = buildHoursByCategory(volunteerId);

        List<ParticipationRecord> completedRecords = participationRecordRepository
            .findByVolunteerIdAndAttendanceStatusOrderByCompletedAtDesc(volunteerId, AttendanceStatus.COMPLETED);

        List<MonthlyHoursDto> monthlyHoursTrend = buildLastSixMonthsTrend(completedRecords);
        List<RecentCompletedActivityDto> recentActivities = completedRecords.stream()
            .limit(5)
            .map(r -> new RecentCompletedActivityDto(
                r.getId(),
                r.getOpportunity().getId(),
                r.getOpportunity().getTitle(),
                r.getOpportunity().getCategory(),
                r.getNgo().getId(),
                r.getNgo().getOrganizationName(),
                r.getCompletedAt(),
                r.getHoursLogged(),
                r.getNgoFeedback()
            ))
            .toList();

        return new VolunteerDashboardResponse(
            totalHoursContributed,
            completedActivitiesCount,
            upcomingActivitiesCount,
            pendingApplicationsCount,
            impactTier,
            hoursByCategory,
            monthlyHoursTrend,
            recentActivities
        );
    }

    private Map<OpportunityCategory, Double> buildHoursByCategory(Long volunteerId) {
        Map<OpportunityCategory, Double> result = new EnumMap<>(OpportunityCategory.class);
        for (OpportunityCategory category : OpportunityCategory.values()) {
            result.put(category, 0.0);
        }

        List<Object[]> rows = participationRecordRepository.sumHoursByCategoryForVolunteer(
            volunteerId, AttendanceStatus.COMPLETED
        );
        if (rows != null) {
            for (Object[] row : rows) {
                OpportunityCategory category = (OpportunityCategory) row[0];
                Double hours = row[1] != null ? ((Number) row[1]).doubleValue() : 0.0;
                result.put(category, hours);
            }
        }
        return result;
    }

    private List<MonthlyHoursDto> buildLastSixMonthsTrend(List<ParticipationRecord> completedRecords) {
        YearMonth currentMonth = YearMonth.now();
        Map<YearMonth, Double> monthBuckets = new LinkedHashMap<>();
        for (int i = 5; i >= 0; i--) {
            monthBuckets.put(currentMonth.minusMonths(i), 0.0);
        }

        for (ParticipationRecord record : completedRecords) {
            if (record.getCompletedAt() != null && record.getHoursLogged() != null) {
                YearMonth ym = YearMonth.from(record.getCompletedAt());
                if (monthBuckets.containsKey(ym)) {
                    monthBuckets.merge(ym, record.getHoursLogged(), Double::sum);
                }
            }
        }

        List<MonthlyHoursDto> trend = new ArrayList<>(6);
        for (Map.Entry<YearMonth, Double> entry : monthBuckets.entrySet()) {
            YearMonth ym = entry.getKey();
            trend.add(new MonthlyHoursDto(ym.toString(), ym.format(LABEL_FORMATTER), entry.getValue()));
        }
        return trend;
    }
}
