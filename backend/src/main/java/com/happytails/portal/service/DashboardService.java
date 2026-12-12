package com.happytails.portal.service;

import com.happytails.portal.dto.dashboard.ImpactTier;
import com.happytails.portal.dto.dashboard.MonthlyHoursDto;
import com.happytails.portal.dto.dashboard.RecentActivityDto;
import com.happytails.portal.dto.dashboard.VolunteerDashboardResponse;
import com.happytails.portal.entity.ParticipationRecord;
import com.happytails.portal.entity.enums.ApplicationStatus;
import com.happytails.portal.entity.enums.AttendanceStatus;
import com.happytails.portal.entity.enums.OpportunityCategory;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.repository.ParticipationRecordRepository;
import com.happytails.portal.repository.VolunteerApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ParticipationRecordRepository participationRecordRepository;
    private final VolunteerApplicationRepository applicationRepository;

    @Transactional(readOnly = true)
    public VolunteerDashboardResponse getVolunteerDashboard(Long volunteerId) {
        List<ParticipationRecord> allRecords = participationRecordRepository
                .findByVolunteerId(volunteerId, Pageable.unpaged())
                .getContent();

        List<ParticipationRecord> completedRecords = allRecords.stream()
                .filter(r -> r.getAttendanceStatus() == AttendanceStatus.COMPLETED
                        || r.getAttendanceStatus() == AttendanceStatus.PRESENT)
                .toList();

        double totalHours = completedRecords.stream()
                .mapToDouble(r -> r.getHoursLogged() != null ? r.getHoursLogged() : 0.0)
                .sum();

        long completedCount = completedRecords.size();

        long upcomingCount = allRecords.stream()
                .filter(r -> r.getAttendanceStatus() == AttendanceStatus.REGISTERED
                        || r.getAttendanceStatus() == AttendanceStatus.ATTENDED)
                .filter(r -> r.getOpportunity().getStatus() == OpportunityStatus.UPCOMING
                        || r.getOpportunity().getStatus() == OpportunityStatus.ONGOING)
                .count();

        long pendingApplicationsCount = applicationRepository
                .countByVolunteerIdAndStatus(volunteerId, ApplicationStatus.PENDING);

        // Hours by category
        Map<OpportunityCategory, Double> hoursByCategory = new EnumMap<>(OpportunityCategory.class);
        for (OpportunityCategory category : OpportunityCategory.values()) {
            hoursByCategory.put(category, 0.0);
        }
        for (ParticipationRecord record : completedRecords) {
            OpportunityCategory cat = record.getOpportunity().getCategory();
            hoursByCategory.merge(cat, record.getHoursLogged() != null ? record.getHoursLogged() : 0.0, Double::sum);
        }

        // Monthly trend for last 6 months
        YearMonth currentMonth = YearMonth.now();
        Map<YearMonth, Double> monthlyMap = new LinkedHashMap<>();
        for (int i = 5; i >= 0; i--) {
            monthlyMap.put(currentMonth.minusMonths(i), 0.0);
        }
        for (ParticipationRecord record : completedRecords) {
            LocalDateTime date = record.getCompletedAt() != null ? record.getCompletedAt() : record.getUpdatedAt();
            if (date != null) {
                YearMonth ym = YearMonth.from(date);
                if (monthlyMap.containsKey(ym)) {
                    monthlyMap.merge(ym, record.getHoursLogged() != null ? record.getHoursLogged() : 0.0, Double::sum);
                }
            }
        }
        List<MonthlyHoursDto> monthlyTrend = monthlyMap.entrySet().stream()
                .map(e -> new MonthlyHoursDto(e.getKey().toString(), e.getValue()))
                .toList();

        // Recent completed activities (up to 5)
        List<RecentActivityDto> recentActivities = completedRecords.stream()
                .sorted(Comparator.comparing(
                        (ParticipationRecord r) -> r.getCompletedAt() != null ? r.getCompletedAt() : r.getUpdatedAt(),
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .limit(5)
                .map(r -> new RecentActivityDto(
                        r.getOpportunity().getId(),
                        r.getOpportunity().getTitle(),
                        r.getNgo().getOrganizationName(),
                        r.getCompletedAt(),
                        r.getHoursLogged() != null ? r.getHoursLogged() : 0.0,
                        r.getNgoFeedback(),
                        r.getOpportunity().getCategory()
                ))
                .toList();

        return new VolunteerDashboardResponse(
                totalHours,
                completedCount,
                upcomingCount,
                pendingApplicationsCount,
                ImpactTier.fromHours(totalHours),
                hoursByCategory,
                monthlyTrend,
                recentActivities
        );
    }
}
