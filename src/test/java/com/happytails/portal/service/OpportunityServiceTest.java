package com.happytails.portal.service;

import com.happytails.portal.dto.opportunity.CompleteOpportunityRequest;
import com.happytails.portal.dto.opportunity.OpportunityResponse;
import com.happytails.portal.entity.NgoProfile;
import com.happytails.portal.entity.Opportunity;
import com.happytails.portal.entity.ParticipationRecord;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.VolunteerApplication;
import com.happytails.portal.entity.enums.ApplicationStatus;
import com.happytails.portal.entity.enums.AttendanceStatus;
import com.happytails.portal.entity.enums.OpportunityCategory;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.entity.enums.UrgencyLevel;
import com.happytails.portal.entity.enums.UserRole;
import com.happytails.portal.exception.UnauthorizedAccessException;
import com.happytails.portal.repository.NgoProfileRepository;
import com.happytails.portal.repository.OpportunityRepository;
import com.happytails.portal.repository.ParticipationRecordRepository;
import com.happytails.portal.repository.VolunteerApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OpportunityServiceTest {

    @Mock
    private OpportunityRepository opportunityRepository;
    @Mock
    private NgoProfileRepository ngoProfileRepository;
    @Mock
    private VolunteerApplicationRepository applicationRepository;
    @Mock
    private ParticipationRecordRepository participationRecordRepository;
    @Spy
    private DtoMapper dtoMapper = new DtoMapper();

    @InjectMocks
    private OpportunityService opportunityService;

    private User ngoAdmin;
    private NgoProfile ngo;
    private Opportunity opportunity;
    private User volunteer1;
    private User volunteer2;

    @BeforeEach
    void setUp() {
        ngoAdmin = User.builder()
            .id(20L)
            .fullName("Ananya Sharma")
            .email("admin@happytails.org")
            .role(UserRole.NGO_ADMIN)
            .build();

        ngo = NgoProfile.builder()
            .id(1L)
            .organizationName("Happy Tails Alliance")
            .registrationNumber("NGO-HTA-001")
            .contactEmail("contact@happytails.org")
            .city("Mumbai")
            .adminUser(ngoAdmin)
            .build();

        LocalDateTime now = LocalDateTime.now();
        opportunity = Opportunity.builder()
            .id(100L)
            .ngo(ngo)
            .title("Shelter Care Drive")
            .description("Weekend shelter care")
            .category(OpportunityCategory.SHELTER_CARE)
            .urgency(UrgencyLevel.NORMAL)
            .locationAddress("Bandra West")
            .city("Mumbai")
            .startDateTime(now.minusHours(4))
            .endDateTime(now)
            .applicationDeadline(now.minusDays(1))
            .maxVolunteers(10)
            .creditedHours(4.0)
            .status(OpportunityStatus.UPCOMING)
            .build();

        volunteer1 = User.builder().id(10L).fullName("Priya Nair").email("priya@example.com").role(UserRole.VOLUNTEER).build();
        volunteer2 = User.builder().id(11L).fullName("Arjun Mehta").email("arjun@example.com").role(UserRole.VOLUNTEER).build();
    }

    @Test
    @SuppressWarnings("unchecked")
    void completeOpportunity_creditsHoursToAcceptedVolunteers() {
        VolunteerApplication app1 = VolunteerApplication.builder()
            .id(1L).opportunity(opportunity).volunteer(volunteer1).status(ApplicationStatus.ACCEPTED).appliedAt(LocalDateTime.now().minusDays(2)).build();
        VolunteerApplication app2 = VolunteerApplication.builder()
            .id(2L).opportunity(opportunity).volunteer(volunteer2).status(ApplicationStatus.ACCEPTED).appliedAt(LocalDateTime.now().minusDays(2)).build();

        ParticipationRecord existingRecord1 = ParticipationRecord.builder()
            .id(50L).application(app1).volunteer(volunteer1).opportunity(opportunity).ngo(ngo)
            .hoursLogged(0.0).attendanceStatus(AttendanceStatus.REGISTERED).build();

        when(opportunityRepository.findByIdWithNgo(100L)).thenReturn(Optional.of(opportunity));
        when(opportunityRepository.save(any(Opportunity.class))).thenAnswer(inv -> inv.getArgument(0));
        when(applicationRepository.findByOpportunityIdAndStatus(100L, ApplicationStatus.ACCEPTED))
            .thenReturn(List.of(app1, app2));
        when(participationRecordRepository.findByOpportunityId(100L)).thenReturn(List.of(existingRecord1));

        CompleteOpportunityRequest request = new CompleteOpportunityRequest(
            null,
            Map.of(11L, 5.5),
            "Great teamwork!"
        );

        OpportunityResponse response = opportunityService.completeOpportunity(100L, 20L, request);

        assertThat(response.status()).isEqualTo(OpportunityStatus.COMPLETED);
        assertThat(response.acceptedVolunteersCount()).isEqualTo(2L);

        ArgumentCaptor<List<ParticipationRecord>> recordsCaptor = ArgumentCaptor.forClass(List.class);
        verify(participationRecordRepository).saveAll(recordsCaptor.capture());

        List<ParticipationRecord> savedRecords = recordsCaptor.getValue();
        assertThat(savedRecords).hasSize(2);

        ParticipationRecord rec1 = savedRecords.stream().filter(r -> r.getVolunteer().getId().equals(10L)).findFirst().orElseThrow();
        ParticipationRecord rec2 = savedRecords.stream().filter(r -> r.getVolunteer().getId().equals(11L)).findFirst().orElseThrow();

        assertThat(rec1.getAttendanceStatus()).isEqualTo(AttendanceStatus.COMPLETED);
        assertThat(rec1.getHoursLogged()).isEqualTo(4.0);
        assertThat(rec1.getNgoFeedback()).isEqualTo("Great teamwork!");
        assertThat(rec1.getCompletedAt()).isNotNull();

        assertThat(rec2.getAttendanceStatus()).isEqualTo(AttendanceStatus.COMPLETED);
        assertThat(rec2.getHoursLogged()).isEqualTo(5.5);
    }

    @Test
    void completeOpportunity_whenDifferentNgoAdmin_throwsUnauthorizedAccessException() {
        when(opportunityRepository.findByIdWithNgo(100L)).thenReturn(Optional.of(opportunity));

        assertThatThrownBy(() -> opportunityService.completeOpportunity(100L, 999L, null))
            .isInstanceOf(UnauthorizedAccessException.class)
            .hasMessageContaining("do not own");
    }
}
