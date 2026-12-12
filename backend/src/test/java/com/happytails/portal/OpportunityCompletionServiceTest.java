package com.happytails.portal;

import com.happytails.portal.dto.dashboard.ImpactTier;
import com.happytails.portal.dto.dashboard.VolunteerDashboardResponse;
import com.happytails.portal.dto.request.CompleteOpportunityRequest;
import com.happytails.portal.entity.*;
import com.happytails.portal.entity.enums.*;
import com.happytails.portal.repository.NgoProfileRepository;
import com.happytails.portal.repository.OpportunityRepository;
import com.happytails.portal.repository.ParticipationRecordRepository;
import com.happytails.portal.repository.VolunteerApplicationRepository;
import com.happytails.portal.security.UserPrincipal;
import com.happytails.portal.service.DashboardService;
import com.happytails.portal.service.OpportunityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OpportunityCompletionServiceTest {

    @Mock
    private OpportunityRepository opportunityRepository;
    @Mock
    private NgoProfileRepository ngoProfileRepository;
    @Mock
    private VolunteerApplicationRepository applicationRepository;
    @Mock
    private ParticipationRecordRepository participationRecordRepository;

    @InjectMocks
    private OpportunityService opportunityService;

    @InjectMocks
    private DashboardService dashboardService;

    private User ngoAdmin;
    private NgoProfile ngo;
    private User volunteer;
    private Opportunity opportunity;
    private VolunteerApplication acceptedApp;
    private ParticipationRecord participationRecord;

    @BeforeEach
    void setUp() {
        ngoAdmin = User.builder().id(10L).email("ngo@test.org").role(Role.NGO_ADMIN).fullName("NGO Admin").build();
        ngo = NgoProfile.builder().id(100L).organizationName("Happy Tails").adminUser(ngoAdmin).build();
        volunteer = User.builder().id(20L).email("vol@test.org").role(Role.VOLUNTEER).fullName("Volunteer").build();

        opportunity = Opportunity.builder()
                .id(1L)
                .ngo(ngo)
                .title("Medical Aid Camp")
                .description("Vaccination camp")
                .category(OpportunityCategory.MEDICAL_AID)
                .urgency(UrgencyLevel.HIGH)
                .city("Bengaluru")
                .startDateTime(LocalDateTime.now().minusDays(1))
                .endDateTime(LocalDateTime.now().minusHours(2))
                .applicationDeadline(LocalDateTime.now().minusDays(2))
                .maxVolunteers(10)
                .creditedHours(12.0)
                .status(OpportunityStatus.UPCOMING)
                .build();

        acceptedApp = VolunteerApplication.builder()
                .id(50L)
                .opportunity(opportunity)
                .volunteer(volunteer)
                .status(ApplicationStatus.ACCEPTED)
                .build();

        participationRecord = ParticipationRecord.builder()
                .id(99L)
                .application(acceptedApp)
                .volunteer(volunteer)
                .opportunity(opportunity)
                .ngo(ngo)
                .hoursLogged(0.0)
                .attendanceStatus(AttendanceStatus.REGISTERED)
                .build();
    }

    @Test
    void completeOpportunity_creditsHoursAndPreventsDuplicateCrediting() {
        when(opportunityRepository.findByIdWithLock(1L)).thenReturn(Optional.of(opportunity));
        when(applicationRepository.findByOpportunityIdAndStatus(1L, ApplicationStatus.ACCEPTED))
                .thenReturn(List.of(acceptedApp));
        when(participationRecordRepository.findByApplicationId(50L))
                .thenReturn(Optional.of(participationRecord));
        when(participationRecordRepository.save(any(ParticipationRecord.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // First completion call
        opportunityService.completeOpportunity(
                1L,
                new CompleteOpportunityRequest(null, "Great work!"),
                new UserPrincipal(ngoAdmin)
        );

        assertThat(opportunity.getStatus()).isEqualTo(OpportunityStatus.COMPLETED);
        assertThat(participationRecord.getAttendanceStatus()).isEqualTo(AttendanceStatus.COMPLETED);
        assertThat(participationRecord.getCompletedAt()).isNotNull();
        assertThat(participationRecord.getHoursLogged()).isEqualTo(12.0);
        assertThat(participationRecord.getNgoFeedback()).isEqualTo("Great work!");
        verify(participationRecordRepository, times(1)).save(participationRecord);

        // Second completion call should NOT re-credit or save again
        opportunityService.completeOpportunity(
                1L,
                new CompleteOpportunityRequest(99.0, "Second call"),
                new UserPrincipal(ngoAdmin)
        );

        assertThat(participationRecord.getHoursLogged()).isEqualTo(12.0);
        verify(participationRecordRepository, times(1)).save(participationRecord);

        // Verify dashboard calculation reflects the completed record
        when(participationRecordRepository.findByVolunteerId(20L, Pageable.unpaged()))
                .thenReturn(new PageImpl<>(List.of(participationRecord)));
        when(applicationRepository.countByVolunteerIdAndStatus(20L, ApplicationStatus.PENDING))
                .thenReturn(0L);

        VolunteerDashboardResponse dashboard = dashboardService.getVolunteerDashboard(20L);
        assertThat(dashboard.totalHoursContributed()).isEqualTo(12.0);
        assertThat(dashboard.completedActivitiesCount()).isEqualTo(1L);
        assertThat(dashboard.impactTier()).isEqualTo(ImpactTier.COMMUNITY_HERO);
        assertThat(dashboard.hoursByCategory().get(OpportunityCategory.MEDICAL_AID)).isEqualTo(12.0);
        assertThat(dashboard.recentCompletedActivities()).hasSize(1);
    }
}
