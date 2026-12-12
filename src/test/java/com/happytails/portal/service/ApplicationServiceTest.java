package com.happytails.portal.service;

import com.happytails.portal.dto.application.ApplicationDecisionRequest;
import com.happytails.portal.dto.application.ApplyOpportunityRequest;
import com.happytails.portal.dto.application.VolunteerApplicationResponse;
import com.happytails.portal.entity.NgoProfile;
import com.happytails.portal.entity.Opportunity;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.VolunteerApplication;
import com.happytails.portal.entity.enums.ApplicationStatus;
import com.happytails.portal.entity.enums.OpportunityCategory;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.entity.enums.UrgencyLevel;
import com.happytails.portal.entity.enums.UserRole;
import com.happytails.portal.exception.DuplicateApplicationException;
import com.happytails.portal.exception.OpportunityCapacityFullException;
import com.happytails.portal.exception.OpportunityExpiredException;
import com.happytails.portal.exception.UnauthorizedAccessException;
import com.happytails.portal.repository.OpportunityRepository;
import com.happytails.portal.repository.ParticipationRecordRepository;
import com.happytails.portal.repository.UserRepository;
import com.happytails.portal.repository.VolunteerApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
    @Spy
    private DtoMapper dtoMapper = new DtoMapper();

    @InjectMocks
    private ApplicationService applicationService;

    private User volunteer;
    private User ngoAdmin;
    private NgoProfile ngo;
    private Opportunity upcomingOpportunity;

    @BeforeEach
    void setUp() {
        volunteer = User.builder()
            .id(10L)
            .fullName("Priya Nair")
            .email("priya@example.com")
            .role(UserRole.VOLUNTEER)
            .build();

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
        upcomingOpportunity = Opportunity.builder()
            .id(100L)
            .ngo(ngo)
            .title("Stray Rescue Drive")
            .description("Help rescue injured strays")
            .category(OpportunityCategory.RESCUE_OPERATION)
            .urgency(UrgencyLevel.EMERGENCY)
            .locationAddress("Bandra West")
            .city("Mumbai")
            .startDateTime(now.plusDays(2))
            .endDateTime(now.plusDays(2).plusHours(4))
            .applicationDeadline(now.plusDays(1))
            .maxVolunteers(5)
            .creditedHours(4.0)
            .status(OpportunityStatus.UPCOMING)
            .build();
    }

    @Test
    void applyToOpportunity_whenDeadlinePassed_throwsOpportunityExpiredException() {
        upcomingOpportunity.setApplicationDeadline(LocalDateTime.now().minusHours(1));
        when(opportunityRepository.findByIdWithNgo(100L)).thenReturn(Optional.of(upcomingOpportunity));
        when(userRepository.findById(10L)).thenReturn(Optional.of(volunteer));

        assertThatThrownBy(() -> applicationService.applyToOpportunity(
            100L, 10L, new ApplyOpportunityRequest("Ready to help")
        ))
            .isInstanceOf(OpportunityExpiredException.class)
            .hasMessageContaining("expired");

        verify(applicationRepository, never()).save(any());
    }

    @Test
    void applyToOpportunity_whenStatusNotUpcoming_throwsOpportunityExpiredException() {
        upcomingOpportunity.setStatus(OpportunityStatus.COMPLETED);
        when(opportunityRepository.findByIdWithNgo(100L)).thenReturn(Optional.of(upcomingOpportunity));
        when(userRepository.findById(10L)).thenReturn(Optional.of(volunteer));

        assertThatThrownBy(() -> applicationService.applyToOpportunity(
            100L, 10L, new ApplyOpportunityRequest("Ready to help")
        ))
            .isInstanceOf(OpportunityExpiredException.class);

        verify(applicationRepository, never()).save(any());
    }

    @Test
    void applyToOpportunity_whenAlreadyApplied_throwsDuplicateApplicationException() {
        when(opportunityRepository.findByIdWithNgo(100L)).thenReturn(Optional.of(upcomingOpportunity));
        when(userRepository.findById(10L)).thenReturn(Optional.of(volunteer));
        when(applicationRepository.existsByOpportunityIdAndVolunteerId(100L, 10L)).thenReturn(true);

        assertThatThrownBy(() -> applicationService.applyToOpportunity(
            100L, 10L, new ApplyOpportunityRequest("Applying again")
        ))
            .isInstanceOf(DuplicateApplicationException.class)
            .hasMessageContaining("already submitted");

        verify(applicationRepository, never()).save(any());
    }

    @Test
    void applyToOpportunity_whenCapacityFull_throwsOpportunityCapacityFullException() {
        when(opportunityRepository.findByIdWithNgo(100L)).thenReturn(Optional.of(upcomingOpportunity));
        when(userRepository.findById(10L)).thenReturn(Optional.of(volunteer));
        when(applicationRepository.existsByOpportunityIdAndVolunteerId(100L, 10L)).thenReturn(false);
        when(applicationRepository.countByOpportunityIdAndStatus(100L, ApplicationStatus.ACCEPTED)).thenReturn(5L);

        assertThatThrownBy(() -> applicationService.applyToOpportunity(
            100L, 10L, new ApplyOpportunityRequest("Count me in")
        ))
            .isInstanceOf(OpportunityCapacityFullException.class)
            .hasMessageContaining("maximum volunteer capacity");

        verify(applicationRepository, never()).save(any());
    }

    @Test
    void applyToOpportunity_whenValid_savesPendingApplication() {
        when(opportunityRepository.findByIdWithNgo(100L)).thenReturn(Optional.of(upcomingOpportunity));
        when(userRepository.findById(10L)).thenReturn(Optional.of(volunteer));
        when(applicationRepository.existsByOpportunityIdAndVolunteerId(100L, 10L)).thenReturn(false);
        when(applicationRepository.countByOpportunityIdAndStatus(100L, ApplicationStatus.ACCEPTED)).thenReturn(2L);
        when(applicationRepository.save(any(VolunteerApplication.class))).thenAnswer(inv -> {
            VolunteerApplication saved = inv.getArgument(0);
            saved.setId(55L);
            return saved;
        });

        VolunteerApplicationResponse response = applicationService.applyToOpportunity(
            100L, 10L, new ApplyOpportunityRequest("I have rescue experience")
        );

        assertThat(response.id()).isEqualTo(55L);
        assertThat(response.status()).isEqualTo(ApplicationStatus.PENDING);
        assertThat(response.opportunityId()).isEqualTo(100L);
        assertThat(response.volunteerId()).isEqualTo(10L);
    }

    @Test
    void reviewApplication_whenDifferentNgoAdmin_throwsUnauthorizedAccessException() {
        VolunteerApplication application = VolunteerApplication.builder()
            .id(55L)
            .opportunity(upcomingOpportunity)
            .volunteer(volunteer)
            .status(ApplicationStatus.PENDING)
            .appliedAt(LocalDateTime.now().minusHours(1))
            .build();

        when(applicationRepository.findByIdWithDetails(55L)).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> applicationService.reviewApplication(
            55L, 999L, new ApplicationDecisionRequest(ApplicationStatus.ACCEPTED, "Approved")
        ))
            .isInstanceOf(UnauthorizedAccessException.class)
            .hasMessageContaining("permission");
    }
}
