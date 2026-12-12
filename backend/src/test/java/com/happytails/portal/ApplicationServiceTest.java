package com.happytails.portal;

import com.happytails.portal.dto.request.ApplicationDecisionRequest;
import com.happytails.portal.dto.request.ApplyOpportunityRequest;
import com.happytails.portal.dto.response.VolunteerApplicationResponse;
import com.happytails.portal.entity.*;
import com.happytails.portal.entity.enums.*;
import com.happytails.portal.exception.CapacityFullException;
import com.happytails.portal.exception.DuplicateApplicationException;
import com.happytails.portal.exception.OpportunityExpiredException;
import com.happytails.portal.exception.UnauthorizedResourceAccessException;
import com.happytails.portal.repository.OpportunityRepository;
import com.happytails.portal.repository.ParticipationRecordRepository;
import com.happytails.portal.repository.UserRepository;
import com.happytails.portal.repository.VolunteerApplicationRepository;
import com.happytails.portal.security.UserPrincipal;
import com.happytails.portal.service.ApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private VolunteerApplicationRepository applicationRepository;
    @Mock
    private OpportunityRepository opportunityRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ParticipationRecordRepository participationRecordRepository;

    @InjectMocks
    private ApplicationService applicationService;

    private User ngoAdmin;
    private User otherNgoAdmin;
    private NgoProfile ngo;
    private User volunteer;
    private Opportunity upcomingOpportunity;

    @BeforeEach
    void setUp() {
        ngoAdmin = User.builder().id(10L).email("ngo@test.org").role(Role.NGO_ADMIN).fullName("NGO Admin").build();
        otherNgoAdmin = User.builder().id(11L).email("other@test.org").role(Role.NGO_ADMIN).fullName("Other NGO").build();
        ngo = NgoProfile.builder().id(100L).organizationName("Happy Tails").adminUser(ngoAdmin).build();
        volunteer = User.builder().id(20L).email("vol@test.org").role(Role.VOLUNTEER).fullName("Volunteer").build();

        upcomingOpportunity = Opportunity.builder()
                .id(1L)
                .ngo(ngo)
                .title("Shelter Aid")
                .description("Help at shelter")
                .category(OpportunityCategory.SHELTER_CARE)
                .urgency(UrgencyLevel.NORMAL)
                .city("Mumbai")
                .startDateTime(LocalDateTime.now().plusDays(3))
                .endDateTime(LocalDateTime.now().plusDays(3).plusHours(4))
                .applicationDeadline(LocalDateTime.now().plusDays(2))
                .maxVolunteers(5)
                .creditedHours(4.0)
                .status(OpportunityStatus.UPCOMING)
                .build();
    }

    @Test
    void apply_whenOpportunityExpired_throwsOpportunityExpiredException() {
        upcomingOpportunity.setApplicationDeadline(LocalDateTime.now().minusHours(1));
        when(opportunityRepository.findByIdWithLock(1L)).thenReturn(Optional.of(upcomingOpportunity));

        assertThatThrownBy(() -> applicationService.apply(1L, new ApplyOpportunityRequest("Please accept"), 20L))
                .isInstanceOf(OpportunityExpiredException.class);
    }

    @Test
    void apply_whenDuplicateApplication_throwsDuplicateApplicationException() {
        when(opportunityRepository.findByIdWithLock(1L)).thenReturn(Optional.of(upcomingOpportunity));
        when(applicationRepository.existsByOpportunityIdAndVolunteerId(1L, 20L)).thenReturn(true);

        assertThatThrownBy(() -> applicationService.apply(1L, new ApplyOpportunityRequest("Again"), 20L))
                .isInstanceOf(DuplicateApplicationException.class);
    }

    @Test
    void apply_whenCapacityFull_throwsCapacityFullException() {
        when(opportunityRepository.findByIdWithLock(1L)).thenReturn(Optional.of(upcomingOpportunity));
        when(applicationRepository.existsByOpportunityIdAndVolunteerId(1L, 20L)).thenReturn(false);
        when(applicationRepository.countByOpportunityIdAndStatus(1L, ApplicationStatus.ACCEPTED)).thenReturn(5L);

        assertThatThrownBy(() -> applicationService.apply(1L, new ApplyOpportunityRequest("Join"), 20L))
                .isInstanceOf(CapacityFullException.class);
    }

    @Test
    void decide_whenAcceptedByOwningNgo_createsParticipationRecord() {
        VolunteerApplication pendingApp = VolunteerApplication.builder()
                .id(50L)
                .opportunity(upcomingOpportunity)
                .volunteer(volunteer)
                .status(ApplicationStatus.PENDING)
                .build();

        when(applicationRepository.findById(50L)).thenReturn(Optional.of(pendingApp));
        when(opportunityRepository.findByIdWithLock(1L)).thenReturn(Optional.of(upcomingOpportunity));
        when(applicationRepository.countByOpportunityIdAndStatus(1L, ApplicationStatus.ACCEPTED)).thenReturn(1L);
        when(applicationRepository.save(any(VolunteerApplication.class))).thenAnswer(inv -> inv.getArgument(0));
        when(participationRecordRepository.existsByApplicationId(50L)).thenReturn(false);

        VolunteerApplicationResponse response = applicationService.decide(
                50L,
                new ApplicationDecisionRequest(ApplicationStatus.ACCEPTED, "Approved!"),
                new UserPrincipal(ngoAdmin)
        );

        assertThat(response.status()).isEqualTo(ApplicationStatus.ACCEPTED);
        verify(participationRecordRepository, times(1)).save(argThat(record ->
                record.getAttendanceStatus() == AttendanceStatus.REGISTERED
                        && record.getHoursLogged() == 0.0
                        && record.getVolunteer().getId().equals(20L)
        ));
    }

    @Test
    void decide_whenNotOwningNgo_throwsUnauthorizedResourceAccessException() {
        VolunteerApplication pendingApp = VolunteerApplication.builder()
                .id(50L)
                .opportunity(upcomingOpportunity)
                .volunteer(volunteer)
                .status(ApplicationStatus.PENDING)
                .build();

        when(applicationRepository.findById(50L)).thenReturn(Optional.of(pendingApp));
        when(opportunityRepository.findByIdWithLock(1L)).thenReturn(Optional.of(upcomingOpportunity));

        assertThatThrownBy(() -> applicationService.decide(
                50L,
                new ApplicationDecisionRequest(ApplicationStatus.ACCEPTED, "Hijack"),
                new UserPrincipal(otherNgoAdmin)
        )).isInstanceOf(UnauthorizedResourceAccessException.class);
    }
}
