package com.happytails.portal.config;

import com.happytails.portal.entity.*;
import com.happytails.portal.entity.enums.*;
import com.happytails.portal.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final NgoProfileRepository ngoProfileRepository;
    private final OpportunityRepository opportunityRepository;
    private final VolunteerApplicationRepository applicationRepository;
    private final ParticipationRecordRepository participationRecordRepository;
    private final RescueCaseRepository rescueCaseRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        // Always ensure the platform ADMIN account exists in dev profile
        if (!userRepository.existsByEmail("admin@platform.org")) {
            userRepository.save(User.builder()
                    .fullName("Platform Admin")
                    .email("admin@platform.org")
                    .passwordHash(passwordEncoder.encode("Admin123!"))
                    .phone("+91-9800000000")
                    .provider(AuthProvider.LOCAL)
                    .role(Role.ADMIN)
                    .city("Mumbai")
                    .active(true)
                    .build());
            log.info("Created dev Platform Admin account: admin@platform.org");
        }

        if (ngoProfileRepository.count() > 0) {
            log.info("Database already contains NGO/demo data; skipping sample data seeding.");
            return;
        }

        log.info("Seeding Happy Tails Alliance dev data...");

        // 1. NGO Admin Users & Verified NGOs
        User happyTailsAdmin = userRepository.save(User.builder()
                .fullName("Ananya Deshmukh")
                .email("admin@happytails.org")
                .passwordHash(passwordEncoder.encode("NgoAdmin123!"))
                .phone("+91-9820011223")
                .provider(AuthProvider.LOCAL)
                .role(Role.NGO_ADMIN)
                .city("Mumbai")
                .latitude(19.0760)
                .longitude(72.8777)
                .build());

        NgoProfile happyTailsNgo = ngoProfileRepository.save(NgoProfile.builder()
                .organizationName("Happy Tails Alliance")
                .registrationNumber("NGO-MH-2021-001")
                .missionStatement("Rescuing, rehabilitating, and rehoming street animals across Mumbai.")
                .description("Happy Tails Alliance coordinates emergency street rescues, shelter care, and community sterilization drives.")
                .contactEmail("contact@happytails.org")
                .contactPhone("+91-9820011223")
                .websiteUrl("https://happytails.org")
                .address("14 Carter Road, Bandra West")
                .city("Mumbai")
                .latitude(19.0600)
                .longitude(72.8295)
                .verified(true)
                .verificationStatus(NgoVerificationStatus.VERIFIED)
                .adminUser(happyTailsAdmin)
                .build());

        User pawsCareAdmin = userRepository.save(User.builder()
                .fullName("Vikram Rao")
                .email("admin@pawsandcare.org")
                .passwordHash(passwordEncoder.encode("NgoAdmin123!"))
                .phone("+91-9845099887")
                .provider(AuthProvider.LOCAL)
                .role(Role.NGO_ADMIN)
                .city("Bengaluru")
                .latitude(12.9716)
                .longitude(77.5946)
                .build());

        NgoProfile pawsCareNgo = ngoProfileRepository.save(NgoProfile.builder()
                .organizationName("Paws & Care Foundation")
                .registrationNumber("NGO-KA-2020-042")
                .missionStatement("Compassionate veterinary care and adoption programs for companion animals.")
                .description("Paws & Care Foundation runs mobile medical aid camps, vaccination clinics, and weekend adoption drives.")
                .contactEmail("hello@pawsandcare.org")
                .contactPhone("+91-9845099887")
                .websiteUrl("https://pawsandcare.org")
                .address("88 Indiranagar 100ft Road")
                .city("Bengaluru")
                .latitude(12.9784)
                .longitude(77.6408)
                .verified(true)
                .verificationStatus(NgoVerificationStatus.VERIFIED)
                .adminUser(pawsCareAdmin)
                .build());

        // 2. Sample Volunteers
        User aarav = userRepository.save(User.builder()
                .fullName("Aarav Mehta")
                .email("aarav@volunteer.org")
                .passwordHash(passwordEncoder.encode("Volunteer123!"))
                .phone("+91-9811122233")
                .provider(AuthProvider.LOCAL)
                .role(Role.VOLUNTEER)
                .skills("Dog Handling, First Aid, Rescue Transport")
                .city("Mumbai")
                .latitude(19.0760)
                .longitude(72.8777)
                .availableForRescue(true)
                .build());

        User priya = userRepository.save(User.builder()
                .fullName("Priya Nair")
                .email("priya@volunteer.org")
                .passwordHash(passwordEncoder.encode("Volunteer123!"))
                .phone("+91-9822233344")
                .provider(AuthProvider.LOCAL)
                .role(Role.VOLUNTEER)
                .skills("Veterinary Support, Shelter Care, Cat Fostering")
                .city("Bengaluru")
                .latitude(12.9716)
                .longitude(77.5946)
                .availableForRescue(true)
                .build());

        User rohan = userRepository.save(User.builder()
                .fullName("Rohan Kulkarni")
                .email("rohan@volunteer.org")
                .passwordHash(passwordEncoder.encode("Volunteer123!"))
                .phone("+91-9833344455")
                .provider(AuthProvider.LOCAL)
                .role(Role.VOLUNTEER)
                .skills("Community Outreach, Event Coordination, Photography")
                .city("Pune")
                .latitude(18.5204)
                .longitude(73.8567)
                .availableForRescue(false)
                .build());

        LocalDateTime now = LocalDateTime.now();

        // 3. Four Upcoming Opportunities
        Opportunity opp1 = opportunityRepository.save(Opportunity.builder()
                .ngo(happyTailsNgo)
                .title("Urgent Stray Dog Rescue Operation")
                .description("Coordinate safe capture, first aid, and transport for injured stray dogs near Andheri East.")
                .category(OpportunityCategory.RESCUE_OPERATION)
                .urgency(UrgencyLevel.EMERGENCY)
                .locationAddress("Andheri East Metro Station Area")
                .city("Mumbai")
                .latitude(19.1197)
                .longitude(72.8464)
                .startDateTime(now.plusDays(2))
                .endDateTime(now.plusDays(2).plusHours(5))
                .applicationDeadline(now.plusDays(1))
                .maxVolunteers(6)
                .creditedHours(5.0)
                .status(OpportunityStatus.UPCOMING)
                .build());

        Opportunity opp2 = opportunityRepository.save(Opportunity.builder()
                .ngo(happyTailsNgo)
                .title("Animal Shelter Assistance")
                .description("Help with morning feeding, kennel sanitization, and socialization for rescued puppies.")
                .category(OpportunityCategory.SHELTER_CARE)
                .urgency(UrgencyLevel.NORMAL)
                .locationAddress("Bandra West Shelter")
                .city("Mumbai")
                .latitude(19.0600)
                .longitude(72.8295)
                .startDateTime(now.plusDays(5))
                .endDateTime(now.plusDays(5).plusHours(4))
                .applicationDeadline(now.plusDays(4))
                .maxVolunteers(10)
                .creditedHours(4.0)
                .status(OpportunityStatus.UPCOMING)
                .build());

        Opportunity opp3 = opportunityRepository.save(Opportunity.builder()
                .ngo(pawsCareNgo)
                .title("Medical Aid Camp")
                .description("Assist veterinarians with anti-rabies vaccinations and basic wound dressing.")
                .category(OpportunityCategory.MEDICAL_AID)
                .urgency(UrgencyLevel.HIGH)
                .locationAddress("Indiranagar Community Ground")
                .city("Bengaluru")
                .latitude(12.9784)
                .longitude(77.6408)
                .startDateTime(now.plusDays(7))
                .endDateTime(now.plusDays(7).plusHours(6))
                .applicationDeadline(now.plusDays(6))
                .maxVolunteers(12)
                .creditedHours(6.0)
                .status(OpportunityStatus.UPCOMING)
                .build());

        Opportunity opp4 = opportunityRepository.save(Opportunity.builder()
                .ngo(pawsCareNgo)
                .title("Animal Adoption Awareness Drive")
                .description("Engage families at Cubbon Park and introduce vaccinated shelter dogs ready for adoption.")
                .category(OpportunityCategory.AWARENESS)
                .urgency(UrgencyLevel.NORMAL)
                .locationAddress("Cubbon Park Main Lawn")
                .city("Bengaluru")
                .latitude(12.9764)
                .longitude(77.5929)
                .startDateTime(now.plusDays(10))
                .endDateTime(now.plusDays(10).plusHours(4))
                .applicationDeadline(now.plusDays(9))
                .maxVolunteers(15)
                .creditedHours(4.0)
                .status(OpportunityStatus.UPCOMING)
                .build());

        // 4. Two Completed Initiatives
        Opportunity completed1 = opportunityRepository.save(Opportunity.builder()
                .ngo(happyTailsNgo)
                .title("Monsoon Flood Animal Relief")
                .description("Emergency food and dry shelter distribution for street animals during heavy rains.")
                .category(OpportunityCategory.RESCUE_OPERATION)
                .urgency(UrgencyLevel.EMERGENCY)
                .locationAddress("Dadar & Sion")
                .city("Mumbai")
                .startDateTime(now.minusDays(25))
                .endDateTime(now.minusDays(25).plusHours(6))
                .applicationDeadline(now.minusDays(26))
                .maxVolunteers(10)
                .creditedHours(6.0)
                .status(OpportunityStatus.COMPLETED)
                .build());

        Opportunity completed2 = opportunityRepository.save(Opportunity.builder()
                .ngo(pawsCareNgo)
                .title("Weekend Adoption & Vaccination Fair")
                .description("Community adoption event resulting in 9 successful puppy adoptions.")
                .category(OpportunityCategory.ADOPTION_DRIVE)
                .urgency(UrgencyLevel.NORMAL)
                .locationAddress("Koramangala 4th Block")
                .city("Bengaluru")
                .startDateTime(now.minusDays(10))
                .endDateTime(now.minusDays(10).plusHours(6))
                .applicationDeadline(now.minusDays(11))
                .maxVolunteers(8)
                .creditedHours(6.0)
                .status(OpportunityStatus.COMPLETED)
                .build());

        // 5. Applications & Participation Records
        VolunteerApplication appAarav1 = applicationRepository.save(VolunteerApplication.builder()
                .opportunity(completed1)
                .volunteer(aarav)
                .status(ApplicationStatus.ACCEPTED)
                .motivationNote("Experienced with flood rescue transport.")
                .reviewedAt(now.minusDays(26))
                .reviewedByNgoNotes("Approved for rescue team.")
                .build());

        VolunteerApplication appAarav2 = applicationRepository.save(VolunteerApplication.builder()
                .opportunity(completed2)
                .volunteer(aarav)
                .status(ApplicationStatus.ACCEPTED)
                .motivationNote("Happy to assist with adoption coordination.")
                .reviewedAt(now.minusDays(11))
                .reviewedByNgoNotes("Welcome aboard!")
                .build());

        VolunteerApplication appAaravUpcoming = applicationRepository.save(VolunteerApplication.builder()
                .opportunity(opp1)
                .volunteer(aarav)
                .status(ApplicationStatus.ACCEPTED)
                .motivationNote("Available immediately with vehicle.")
                .reviewedAt(now.minusHours(2))
                .reviewedByNgoNotes("Confirmed for rescue van.")
                .build());

        VolunteerApplication appPriyaCompleted = applicationRepository.save(VolunteerApplication.builder()
                .opportunity(completed2)
                .volunteer(priya)
                .status(ApplicationStatus.ACCEPTED)
                .motivationNote("Can help with vaccination records.")
                .reviewedAt(now.minusDays(11))
                .reviewedByNgoNotes("Assigned to vet desk.")
                .build());

        VolunteerApplication appRohanPending = applicationRepository.save(VolunteerApplication.builder()
                .opportunity(opp4)
                .volunteer(rohan)
                .status(ApplicationStatus.PENDING)
                .motivationNote("Would love to photograph the adoption drive.")
                .build());

        participationRecordRepository.saveAll(List.of(
                ParticipationRecord.builder()
                        .application(appAarav1)
                        .volunteer(aarav)
                        .opportunity(completed1)
                        .ngo(happyTailsNgo)
                        .hoursLogged(6.0)
                        .attendanceStatus(AttendanceStatus.COMPLETED)
                        .ngoFeedback("Outstanding support during heavy rain rescue.")
                        .completedAt(now.minusDays(25).plusHours(6))
                        .build(),
                ParticipationRecord.builder()
                        .application(appAarav2)
                        .volunteer(aarav)
                        .opportunity(completed2)
                        .ngo(pawsCareNgo)
                        .hoursLogged(6.0)
                        .attendanceStatus(AttendanceStatus.COMPLETED)
                        .ngoFeedback("Helped onboard 4 adoptive families.")
                        .completedAt(now.minusDays(10).plusHours(6))
                        .build(),
                ParticipationRecord.builder()
                        .application(appAaravUpcoming)
                        .volunteer(aarav)
                        .opportunity(opp1)
                        .ngo(happyTailsNgo)
                        .hoursLogged(0.0)
                        .attendanceStatus(AttendanceStatus.REGISTERED)
                        .build(),
                ParticipationRecord.builder()
                        .application(appPriyaCompleted)
                        .volunteer(priya)
                        .opportunity(completed2)
                        .ngo(pawsCareNgo)
                        .hoursLogged(6.0)
                        .attendanceStatus(AttendanceStatus.ATTENDED)
                        .ngoFeedback("Great care with kittens and puppies.")
                        .completedAt(now.minusDays(10).plusHours(6))
                        .build()
        ));

        // 6. Sample Emergency Rescue Case
        rescueCaseRepository.save(RescueCase.builder()
                .reporter(aarav)
                .animalType("Dog")
                .description("Injured brown stray dog with a limp near Bandra Reclamation bus stop.")
                .locationAddress("Bandra Reclamation Bus Stop")
                .city("Mumbai")
                .latitude(19.0510)
                .longitude(72.8280)
                .contactName("Aarav Mehta")
                .contactPhone("+91-9811122233")
                .urgency(UrgencyLevel.HIGH)
                .status(RescueCaseStatus.REPORTED)
                .build());

        log.info("Happy Tails Alliance dev data seeded successfully.");
    }
}
