package com.happytails.portal.service;

import com.happytails.portal.dto.dashboard.VolunteerDashboardResponse;
import com.happytails.portal.entity.NgoProfile;
import com.happytails.portal.entity.Opportunity;
import com.happytails.portal.entity.ParticipationRecord;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.enums.ApplicationStatus;
import com.happytails.portal.entity.enums.AttendanceStatus;
import com.happytails.portal.entity.enums.ImpactTier;
import com.happytails.portal.entity.enums.OpportunityCategory;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.repository.NgoProfileRepository;
import com.happytails.portal.repository.ParticipationRecordRepository;
import com.happytails.portal.repository.VolunteerApplicationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParticipationServiceTest {

    @Mock
    private ParticipationRecordRepository participationRecordRepository;
    @Mock
    private VolunteerApplicationRepository applicationRepository;
    @Mock
    private NgoProfileRepository ngoProfileRepository;
    @Spy
    private DtoMapper dtoMapper = new DtoMapper();

    @InjectMocks
    private ParticipationService participationService;

    @Test
    void getVolunteerDashboard_aggregatesTotalsTierTrendAndRecentActivities() {
        Long volunteerId = 10L;
        NgoProfile ngo = NgoProfile.builder().id(1L).organizationName("Happy Tails Alliance").build();
        Opportunity opp1 = Opportunity.builder()
            .id(100L).title("Rescue Drive").category(OpportunityCategory.RESCUE_OPERATION).ngo(ngo).build();
        Opportunity opp2 = Opportunity.builder()
            .id(101L).title("Medical Camp").category(OpportunityCategory.MEDICAL_AID).ngo(ngo).build();

        LocalDateTime now = LocalDateTime.now();
        ParticipationRecord r1 = ParticipationRecord.builder()
            .id(1L).opportunity(opp1).ngo(ngo).volunteer(User.builder().id(volunteerId).build())
            .hoursLogged(8.0).attendanceStatus(AttendanceStatus.COMPLETED)
            .ngoFeedback("Awesome rescue work").completedAt(now.minusDays(5)).build();
        ParticipationRecord r2 = ParticipationRecord.builder()
            .id(2L).opportunity(opp2).ngo(ngo).volunteer(User.builder().id(volunteerId).build())
            .hoursLogged(6.0).attendanceStatus(AttendanceStatus.COMPLETED)
            .ngoFeedback("Great medical support").completedAt(now.minusMonths(1)).build();

        when(participationRecordRepository.sumHoursByVolunteerIdAndStatus(volunteerId, AttendanceStatus.COMPLETED))
            .thenReturn(14.0);
        when(participationRecordRepository.countByVolunteerIdAndAttendanceStatus(volunteerId, AttendanceStatus.COMPLETED))
            .thenReturn(2L);
        when(applicationRepository.countByVolunteerIdAndStatusAndOpportunityStatus(
            volunteerId, ApplicationStatus.ACCEPTED, OpportunityStatus.UPCOMING
        )).thenReturn(1L);
        when(applicationRepository.countByVolunteerIdAndStatus(volunteerId, ApplicationStatus.PENDING))
            .thenReturn(2L);
        when(participationRecordRepository.sumHoursByCategoryForVolunteer(volunteerId, AttendanceStatus.COMPLETED))
            .thenReturn(List.of(
                new Object[]{OpportunityCategory.RESCUE_OPERATION, 8.0},
                new Object[]{OpportunityCategory.MEDICAL_AID, 6.0}
            ));
        when(participationRecordRepository.findByVolunteerIdAndAttendanceStatusOrderByCompletedAtDesc(
            volunteerId, AttendanceStatus.COMPLETED
        )).thenReturn(List.of(r1, r2));

        VolunteerDashboardResponse dashboard = participationService.getVolunteerDashboard(volunteerId);

        assertThat(dashboard.totalHoursContributed()).isEqualTo(14.0);
        assertThat(dashboard.completedActivitiesCount()).isEqualTo(2L);
        assertThat(dashboard.upcomingActivitiesCount()).isEqualTo(1L);
        assertThat(dashboard.pendingApplicationsCount()).isEqualTo(2L);
        assertThat(dashboard.impactTier()).isEqualTo(ImpactTier.COMMUNITY_HERO);
        assertThat(dashboard.hoursByCategory().get(OpportunityCategory.RESCUE_OPERATION)).isEqualTo(8.0);
        assertThat(dashboard.hoursByCategory().get(OpportunityCategory.MEDICAL_AID)).isEqualTo(6.0);
        assertThat(dashboard.hoursByCategory().get(OpportunityCategory.ADOPTION_DRIVE)).isEqualTo(0.0);
        assertThat(dashboard.monthlyHoursTrend()).hasSize(6);
        assertThat(dashboard.recentCompletedActivities()).hasSize(2);
    }
}
