package com.happytails.portal.config;

import com.happytails.portal.entity.EmergencyCase;
import com.happytails.portal.entity.NgoProfile;
import com.happytails.portal.entity.Opportunity;
import com.happytails.portal.entity.ParticipationRecord;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.VolunteerApplication;
import com.happytails.portal.entity.enums.ApplicationStatus;
import com.happytails.portal.entity.enums.AttendanceStatus;
import com.happytails.portal.entity.enums.AuthProvider;
import com.happytails.portal.entity.enums.EmergencyStatus;
import com.happytails.portal.entity.enums.OpportunityCategory;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.entity.enums.UrgencyLevel;
import com.happytails.portal.entity.enums.UserRole;
import com.happytails.portal.repository.EmergencyCaseRepository;
import com.happytails.portal.repository.NgoProfileRepository;
import com.happytails.portal.repository.OpportunityRepository;
import com.happytails.portal.repository.ParticipationRecordRepository;
import com.happytails.portal.repository.UserRepository;
import com.happytails.portal.repository.VolunteerApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final NgoProfileRepository ngoProfileRepository;
    private final OpportunityRepository opportunityRepository;
    private final VolunteerApplicationRepository applicationRepository;
    private final ParticipationRecordRepository participationRecordRepository;
    private final EmergencyCaseRepository emergencyCaseRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already contains users; skipping dev seed.");
            return;
        }

        String defaultPasswordHash = passwordEncoder.encode("HappyTails123!");
        LocalDateTime now = LocalDateTime.now();

        // 1. Seed NGO Admin users & 2 Verified NGOs (including Happy Tails Alliance)
        User happyTailsAdmin = userRepository.save(User.builder()
            .fullName("Ananya Sharma")
            .email("admin@happytails.org")
            .passwordHash(defaultPasswordHash)
            .phone("+91-9820011223")
            .provider(AuthProvider.LOCAL)
            .role(UserRole.NGO_ADMIN)
            .city("Mumbai")
            .build());

        User pawsCareAdmin = userRepository.save(User.builder()
            .fullName("Rohan Verma")
            .email("admin@pawscare.org")
            .passwordHash(defaultPasswordHash)
            .phone("+91-9811122334")
            .provider(AuthProvider.LOCAL)
            .role(UserRole.NGO_ADMIN)
            .city("Bengaluru")
            .build());

        NgoProfile happyTailsNgo = ngoProfileRepository.save(NgoProfile.builder()
            .organizationName("Happy Tails Alliance")
            .registrationNumber("NGO-HTA-2021-001")
            .missionStatement("Rescuing, rehabilitating, and rehoming stray and injured animals with community support.")
            .description("Flagship urban animal welfare alliance running emergency rescue vans, shelter care, and adoption drives.")
            .contactEmail("contact@happytails.org")
            .contactPhone("+91-22-40012233")
            .websiteUrl("https://happytails.org")
            .address("42 Bandra West Shelter Lane")
            .city("Mumbai")
            .latitude(19.0596)
            .longitude(72.8295)
            .verified(true)
            .adminUser(happyTailsAdmin)
            .build());

        NgoProfile pawsCareNgo = ngoProfileRepository.save(NgoProfile.builder()
            .organizationName("Paws & Whiskers Care Foundation")
            .registrationNumber("NGO-PWC-2022-048")
            .missionStatement("Compassionate veterinary aid, sterilization camps, and foster networks across Bengaluru.")
            .description("Community-powered rescue and medical rehabilitation center for street dogs and cats.")
            .contactEmail("hello@pawscare.org")
            .contactPhone("+91-80-41122334")
            .websiteUrl("https://pawscare.org")
            .address("18 Indiranagar 100 Feet Road")
            .city("Bengaluru")
            .latitude(12.9716)
            .longitude(77.5946)
            .verified(true)
            .adminUser(pawsCareAdmin)
            .build());

        // 2. Seed 3 Volunteers
        User volunteer1 = userRepository.save(User.builder()
            .fullName("Priya Nair")
            .email("priya.volunteer@example.com")
            .passwordHash(defaultPasswordHash)
            .phone("+91-9820198201")
            .provider(AuthProvider.LOCAL)
            .role(UserRole.VOLUNTEER)
            .skills(Set.of("First Aid", "Animal Handling", "Rescue Transport"))
            .city("Mumbai")
            .latitude(19.0760)
            .longitude(72.8777)
            .availableForRescue(true)
            .build());

        User volunteer2 = userRepository.save(User.builder()
            .fullName("Arjun Mehta")
            .email("arjun.volunteer@example.com")
            .passwordHash(defaultPasswordHash)
            .phone("+91-9845098450")
            .provider(AuthProvider.LOCAL)
            .role(UserRole.VOLUNTEER)
            .skills(Set.of("Shelter Care", "Photography", "Adoption Counseling"))
            .city("Bengaluru")
            .latitude(12.9784)
            .longitude(77.6408)
            .availableForRescue(false)
            .build());

        User volunteer3 = userRepository.save(User.builder()
            .fullName("Meera Iyer")
            .email("meera.volunteer@example.com")
            .passwordHash(defaultPasswordHash)
            .phone("+91-9820554433")
            .provider(AuthProvider.LOCAL)
            .role(UserRole.VOLUNTEER)
            .skills(Set.of("Veterinary Assistant", "Post-Op Care", "Community Outreach"))
            .city("Mumbai")
            .latitude(19.1136)
            .longitude(72.8697)
            .availableForRescue(true)
            .build());

        // 3. Seed 4 Upcoming Opportunities (including an urgent stray rescue case)
        Opportunity upcomingUrgentRescue = opportunityRepository.save(Opportunity.builder()
            .ngo(happyTailsNgo)
            .title("Urgent Stray Dog Rescue & Stabilization - Dadar")
            .description("Immediate volunteer support needed to assist our rescue team with an injured stray dog near Dadar TT Circle and transport to the shelter clinic.")
            .category(OpportunityCategory.RESCUE_OPERATION)
            .urgency(UrgencyLevel.EMERGENCY)
            .locationAddress("Near Dadar TT Circle, Dadar East")
            .city("Mumbai")
            .latitude(19.0178)
            .longitude(72.8478)
            .startDateTime(now.plusHours(4))
            .endDateTime(now.plusHours(8))
            .applicationDeadline(now.plusHours(3))
            .maxVolunteers(5)
            .creditedHours(4.0)
            .status(OpportunityStatus.UPCOMING)
            .build());

        Opportunity upcomingShelterCare = opportunityRepository.save(Opportunity.builder()
            .ngo(happyTailsNgo)
            .title("Weekend Puppy Socialization & Shelter Care")
            .description("Help feed, groom, and socialize rescued puppies and senior dogs at our Bandra West shelter.")
            .category(OpportunityCategory.SHELTER_CARE)
            .urgency(UrgencyLevel.NORMAL)
            .locationAddress("42 Bandra West Shelter Lane")
            .city("Mumbai")
            .latitude(19.0596)
            .longitude(72.8295)
            .startDateTime(now.plusDays(3))
            .endDateTime(now.plusDays(3).plusHours(5))
            .applicationDeadline(now.plusDays(2))
            .maxVolunteers(12)
            .creditedHours(5.0)
            .status(OpportunityStatus.UPCOMING)
            .build());

        Opportunity upcomingMedicalCamp = opportunityRepository.save(Opportunity.builder()
            .ngo(pawsCareNgo)
            .title("Anti-Rabies Vaccination & Health Checkup Drive")
            .description("Assist veterinary doctors with registration, gentle restraint, and post-vaccination monitoring for community dogs.")
            .category(OpportunityCategory.MEDICAL_AID)
            .urgency(UrgencyLevel.HIGH)
            .locationAddress("Cubbon Park East Gate")
            .city("Bengaluru")
            .latitude(12.9764)
            .longitude(77.5929)
            .startDateTime(now.plusDays(5))
            .endDateTime(now.plusDays(5).plusHours(6))
            .applicationDeadline(now.plusDays(4))
            .maxVolunteers(10)
            .creditedHours(6.0)
            .status(OpportunityStatus.UPCOMING)
            .build());

        Opportunity upcomingAdoptionDrive = opportunityRepository.save(Opportunity.builder()
            .ngo(pawsCareNgo)
            .title("Indiranagar Sunday Pet Adoption Fair")
            .description("Coordinate with prospective adopters, share pet biographies, and manage the adoption welcome desk.")
            .category(OpportunityCategory.ADOPTION_DRIVE)
            .urgency(UrgencyLevel.NORMAL)
            .locationAddress("18 Indiranagar 100 Feet Road")
            .city("Bengaluru")
            .latitude(12.9716)
            .longitude(77.5946)
            .startDateTime(now.plusDays(7))
            .endDateTime(now.plusDays(7).plusHours(5))
            .applicationDeadline(now.plusDays(6))
            .maxVolunteers(8)
            .creditedHours(5.0)
            .status(OpportunityStatus.UPCOMING)
            .build());

        // 4. Seed 2 Completed Initiatives
        Opportunity completedInitiative1 = opportunityRepository.save(Opportunity.builder()
            .ngo(happyTailsNgo)
            .title("Monsoon Stray Rescue & Dry Shelter Setup")
            .description("Built waterproof temporary shelters and rescued 14 stranded animals during heavy monsoon rains.")
            .category(OpportunityCategory.RESCUE_OPERATION)
            .urgency(UrgencyLevel.HIGH)
            .locationAddress("Andheri West Rescue Zone")
            .city("Mumbai")
            .latitude(19.1363)
            .longitude(72.8277)
            .startDateTime(now.minusDays(45))
            .endDateTime(now.minusDays(45).plusHours(6))
            .applicationDeadline(now.minusDays(46))
            .maxVolunteers(10)
            .creditedHours(6.0)
            .status(OpportunityStatus.COMPLETED)
            .build());

        Opportunity completedInitiative2 = opportunityRepository.save(Opportunity.builder()
            .ngo(pawsCareNgo)
            .title("Community Cat Sterilization & Care Camp")
            .description("Assisted with pre-op intake, recovery monitoring, and safe release of 22 community cats.")
            .category(OpportunityCategory.MEDICAL_AID)
            .urgency(UrgencyLevel.NORMAL)
            .locationAddress("Koramangala 4th Block Community Center")
            .city("Bengaluru")
            .latitude(12.9352)
            .longitude(77.6245)
            .startDateTime(now.minusDays(18))
            .endDateTime(now.minusDays(18).plusHours(5))
            .applicationDeadline(now.minusDays(19))
            .maxVolunteers(8)
            .creditedHours(5.0)
            .status(OpportunityStatus.COMPLETED)
            .build());

        // 5. Seed Applications & Participation Records
        VolunteerApplication appCompleted1 = applicationRepository.save(VolunteerApplication.builder()
            .opportunity(completedInitiative1)
            .volunteer(volunteer1)
            .status(ApplicationStatus.ACCEPTED)
            .motivationNote("Experienced in monsoon rescue operations and safe animal transport.")
            .appliedAt(now.minusDays(47))
            .reviewedAt(now.minusDays(46))
            .reviewedByNgoNotes("Approved for field rescue team.")
            .build());

        VolunteerApplication appCompleted2 = applicationRepository.save(VolunteerApplication.builder()
            .opportunity(completedInitiative1)
            .volunteer(volunteer3)
            .status(ApplicationStatus.ACCEPTED)
            .motivationNote("Happy to assist with triage and post-rescue care.")
            .appliedAt(now.minusDays(47))
            .reviewedAt(now.minusDays(46))
            .reviewedByNgoNotes("Assigned to medical stabilization unit.")
            .build());

        VolunteerApplication appCompleted3 = applicationRepository.save(VolunteerApplication.builder()
            .opportunity(completedInitiative2)
            .volunteer(volunteer2)
            .status(ApplicationStatus.ACCEPTED)
            .motivationNote("Would love to help with recovery monitoring.")
            .appliedAt(now.minusDays(20))
            .reviewedAt(now.minusDays(19))
            .reviewedByNgoNotes("Approved for recovery bay.")
            .build());

        VolunteerApplication appCompleted4 = applicationRepository.save(VolunteerApplication.builder()
            .opportunity(completedInitiative2)
            .volunteer(volunteer1)
            .status(ApplicationStatus.ACCEPTED)
            .motivationNote("Available for weekend medical camp support.")
            .appliedAt(now.minusDays(20))
            .reviewedAt(now.minusDays(19))
            .reviewedByNgoNotes("Great teamwork during intake.")
            .build());

        // Upcoming applications (for dashboard upcoming/pending counts)
        VolunteerApplication appUpcomingAccepted = applicationRepository.save(VolunteerApplication.builder()
            .opportunity(upcomingShelterCare)
            .volunteer(volunteer1)
            .status(ApplicationStatus.ACCEPTED)
            .motivationNote("Looking forward to helping with puppy socialization.")
            .appliedAt(now.minusDays(1))
            .reviewedAt(now.minusHours(12))
            .reviewedByNgoNotes("Welcome aboard!")
            .build());

        applicationRepository.save(VolunteerApplication.builder()
            .opportunity(upcomingUrgentRescue)
            .volunteer(volunteer3)
            .status(ApplicationStatus.PENDING)
            .motivationNote("I am 15 minutes away from Dadar and have a carrier.")
            .appliedAt(now.minusMinutes(30))
            .build());

        participationRecordRepository.saveAll(List.of(
            ParticipationRecord.builder()
                .application(appCompleted1)
                .volunteer(volunteer1)
                .opportunity(completedInitiative1)
                .ngo(happyTailsNgo)
                .hoursLogged(6.0)
                .attendanceStatus(AttendanceStatus.COMPLETED)
                .ngoFeedback("Outstanding composure during heavy rain rescue.")
                .completedAt(now.minusDays(45).plusHours(6))
                .build(),
            ParticipationRecord.builder()
                .application(appCompleted2)
                .volunteer(volunteer3)
                .opportunity(completedInitiative1)
                .ngo(happyTailsNgo)
                .hoursLogged(6.5)
                .attendanceStatus(AttendanceStatus.COMPLETED)
                .ngoFeedback("Provided crucial first aid to three injured dogs.")
                .completedAt(now.minusDays(45).plusHours(6))
                .build(),
            ParticipationRecord.builder()
                .application(appCompleted3)
                .volunteer(volunteer2)
                .opportunity(completedInitiative2)
                .ngo(pawsCareNgo)
                .hoursLogged(5.0)
                .attendanceStatus(AttendanceStatus.COMPLETED)
                .ngoFeedback("Very attentive during post-op recovery monitoring.")
                .completedAt(now.minusDays(18).plusHours(5))
                .build(),
            ParticipationRecord.builder()
                .application(appCompleted4)
                .volunteer(volunteer1)
                .opportunity(completedInitiative2)
                .ngo(pawsCareNgo)
                .hoursLogged(5.0)
                .attendanceStatus(AttendanceStatus.COMPLETED)
                .ngoFeedback("Reliable and compassionate with anxious cats.")
                .completedAt(now.minusDays(18).plusHours(5))
                .build(),
            ParticipationRecord.builder()
                .application(appUpcomingAccepted)
                .volunteer(volunteer1)
                .opportunity(upcomingShelterCare)
                .ngo(happyTailsNgo)
                .hoursLogged(0.0)
                .attendanceStatus(AttendanceStatus.REGISTERED)
                .build()
        ));

        // 6. Seed an Emergency Case linked to the urgent rescue opportunity
        emergencyCaseRepository.save(EmergencyCase.builder()
            .reporterName("Siddharth Rao")
            .reporterPhone("+91-9820778899")
            .reporterEmail("siddharth.rao@example.com")
            .animalType("Dog")
            .title("Injured stray dog near Dadar TT Circle")
            .description("Limping brown stray dog spotted near the bus stop, appears dehydrated and needs immediate medical attention.")
            .locationAddress("Near Dadar TT Circle, Dadar East")
            .city("Mumbai")
            .latitude(19.0178)
            .longitude(72.8478)
            .urgency(UrgencyLevel.EMERGENCY)
            .status(EmergencyStatus.CONVERTED_TO_OPPORTUNITY)
            .assignedNgo(happyTailsNgo)
            .linkedOpportunity(upcomingUrgentRescue)
            .build());

        log.info("Seeded dev database with 2 NGOs, 3 volunteers, 4 upcoming & 2 completed opportunities, applications, and participation records.");
    }
}
