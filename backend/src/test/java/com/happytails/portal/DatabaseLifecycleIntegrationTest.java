package com.happytails.portal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.happytails.portal.dto.request.*;
import com.happytails.portal.entity.enums.*;
import com.happytails.portal.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DatabaseLifecycleIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NgoProfileRepository ngoProfileRepository;

    @Autowired
    private OpportunityRepository opportunityRepository;

    @Autowired
    private VolunteerApplicationRepository applicationRepository;

    @Autowired
    private ParticipationRecordRepository participationRecordRepository;

    @Autowired
    private RescueCaseRepository rescueCaseRepository;

    @Test
    void verifyFullDatabasePersistenceLifecycleAcrossAllEntities() throws Exception {
        // 1. Volunteer Registration + Profile Update + Retrieval
        RegisterRequest volReq = new RegisterRequest(
                "Simran Kaur", "simran.db@example.com", "Password123!", "+91-9810011000",
                Role.VOLUNTEER, "First Aid", "Delhi", 28.61, 77.20, true, null, null
        );
        MvcResult volRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(volReq)))
                .andExpect(status().isCreated())
                .andReturn();
        String volToken = objectMapper.readTree(volRes.getResponse().getContentAsString())
                .get("accessToken").asText();

        assertThat(userRepository.findByEmail("simran.db@example.com")).isPresent();

        UpdateProfileRequest updateProfile = new UpdateProfileRequest(
                "Simran Kaur Gill", "+91-9810099999", "Chandigarh", "First Aid, Rescue Driving", false
        );
        mockMvc.perform(put("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + volToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateProfile)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Simran Kaur Gill"))
                .andExpect(jsonPath("$.city").value("Chandigarh"));

        var savedVol = userRepository.findByEmail("simran.db@example.com").orElseThrow();
        assertThat(savedVol.getFullName()).isEqualTo("Simran Kaur Gill");
        assertThat(savedVol.getCity()).isEqualTo("Chandigarh");
        assertThat(savedVol.getAvailableForRescue()).isFalse();

        // 2. NGO Registration + Profile Update + Retrieval
        NgoRegisterRequest ngoReq = new NgoRegisterRequest(
                "Rajesh Verma", "rajesh.db@ngo.org", "Password123!", "+91-9820022000",
                "Delhi Stray Aid", "REG-DL-2026-888", "Protect strays", "Rescue & Shelter",
                "aid@delhistray.org", "+91-9820022000", "https://delhistray.org",
                null, "Connaught Place", "Delhi", 28.63, 77.21, null, null
        );
        MvcResult ngoRes = mockMvc.perform(post("/api/v1/ngos/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ngoReq)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode ngoJson = objectMapper.readTree(ngoRes.getResponse().getContentAsString());
        String ngoToken = ngoJson.get("accessToken").asText();
        long ngoId = ngoJson.get("ngo").get("id").asLong();

        assertThat(ngoProfileRepository.findById(ngoId)).isPresent();

        NgoUpdateRequest ngoUpdate = new NgoUpdateRequest(
                "Delhi Stray Aid Foundation", "Updated mission", "Updated desc",
                "aid@delhistray.org", "+91-9820022999", "https://delhistray.org",
                null, "CP Block B", "New Delhi", 28.63, 77.21
        );
        mockMvc.perform(put("/api/v1/ngos/" + ngoId)
                        .header("Authorization", "Bearer " + ngoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ngoUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizationName").value("Delhi Stray Aid Foundation"));

        assertThat(ngoProfileRepository.findById(ngoId).orElseThrow().getOrganizationName())
                .isEqualTo("Delhi Stray Aid Foundation");

        // Admin verifies the NGO before it can create/publish events
        var savedNgo = ngoProfileRepository.findById(ngoId).orElseThrow();
        savedNgo.setVerified(true);
        savedNgo.setVerificationStatus(NgoVerificationStatus.VERIFIED);
        ngoProfileRepository.save(savedNgo);

        // 3. Opportunity Creation + Update + Retrieval
        OpportunityRequest oppReq = new OpportunityRequest(
                "Winter Blanket Drive", "Distribute warm coats to street dogs",
                OpportunityCategory.SHELTER_CARE, UrgencyLevel.HIGH,
                "South Extension", "Delhi", 28.57, 77.22,
                LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(2).plusHours(4),
                LocalDateTime.now().plusDays(1), 5, 4.0, OpportunityStatus.UPCOMING, null, "Warm gloves"
        );
        MvcResult oppRes = mockMvc.perform(post("/api/v1/opportunities")
                        .header("Authorization", "Bearer " + ngoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(oppReq)))
                .andExpect(status().isCreated())
                .andReturn();
        long oppId = objectMapper.readTree(oppRes.getResponse().getContentAsString()).get("id").asLong();
        assertThat(opportunityRepository.findById(oppId)).isPresent();

        // 4. Application Creation + Withdrawal + Re-check + Acceptance
        // Create second opportunity for withdrawal test
        OpportunityRequest opp2Req = new OpportunityRequest(
                "Vaccination Camp", "Support vet team",
                OpportunityCategory.MEDICAL_AID, UrgencyLevel.NORMAL,
                "Hauz Khas", "Delhi", 28.55, 77.20,
                LocalDateTime.now().plusDays(4), LocalDateTime.now().plusDays(4).plusHours(3),
                LocalDateTime.now().plusDays(3), 5, 3.0, OpportunityStatus.UPCOMING, null, null
        );
        long opp2Id = objectMapper.readTree(
                mockMvc.perform(post("/api/v1/opportunities")
                                .header("Authorization", "Bearer " + ngoToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(opp2Req)))
                        .andExpect(status().isCreated())
                        .andReturn().getResponse().getContentAsString()
        ).get("id").asLong();

        long appWithdrawId = objectMapper.readTree(
                mockMvc.perform(post("/api/v1/opportunities/" + opp2Id + "/apply")
                                .header("Authorization", "Bearer " + volToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(new ApplyOpportunityRequest("Can help"))))
                        .andExpect(status().isCreated())
                        .andReturn().getResponse().getContentAsString()
        ).get("id").asLong();

        mockMvc.perform(patch("/api/v1/applications/" + appWithdrawId + "/withdraw")
                        .header("Authorization", "Bearer " + volToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WITHDRAWN"));
        assertThat(applicationRepository.findById(appWithdrawId).orElseThrow().getStatus())
                .isEqualTo(ApplicationStatus.WITHDRAWN);

        // Apply to opp1 and accept
        long appAcceptId = objectMapper.readTree(
                mockMvc.perform(post("/api/v1/opportunities/" + oppId + "/apply")
                                .header("Authorization", "Bearer " + volToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(new ApplyOpportunityRequest("Ready"))))
                        .andExpect(status().isCreated())
                        .andReturn().getResponse().getContentAsString()
        ).get("id").asLong();

        mockMvc.perform(patch("/api/v1/applications/" + appAcceptId + "/decision")
                        .header("Authorization", "Bearer " + ngoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ApplicationDecisionRequest(ApplicationStatus.ACCEPTED, "Approved"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        // 5. Participation Record Creation + Hours & Attendance Update
        var partRecord = participationRecordRepository.findByApplicationId(appAcceptId).orElseThrow();
        mockMvc.perform(patch("/api/v1/participations/" + partRecord.getId() + "/hours")
                        .header("Authorization", "Bearer " + ngoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateHoursRequest(4.5, "Great job"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hoursLogged").value(4.5));

        mockMvc.perform(patch("/api/v1/participations/" + partRecord.getId() + "/attendance")
                        .header("Authorization", "Bearer " + ngoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateAttendanceRequest(AttendanceStatus.COMPLETED, "Verified"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attendanceStatus").value("COMPLETED"));

        var updatedPart = participationRecordRepository.findById(partRecord.getId()).orElseThrow();
        assertThat(updatedPart.getHoursLogged()).isEqualTo(4.5);
        assertThat(updatedPart.getAttendanceStatus()).isEqualTo(AttendanceStatus.COMPLETED);

        // 6. Emergency Rescue Case Creation + Status & NGO Assignment Update
        RescueCaseRequest caseReq = new RescueCaseRequest(
                "Dog", "Injured leg near market", "Lajpat Nagar", "Delhi",
                28.56, 77.24, "Simran", "+91-9810099999", UrgencyLevel.EMERGENCY,
                "https://example.com/rescue.jpg"
        );
        long caseId = objectMapper.readTree(
                mockMvc.perform(post("/api/v1/cases")
                                .header("Authorization", "Bearer " + volToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(caseReq)))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.imageUrl").value("https://example.com/rescue.jpg"))
                        .andReturn().getResponse().getContentAsString()
        ).get("id").asLong();

        mockMvc.perform(patch("/api/v1/cases/" + caseId + "/status")
                        .header("Authorization", "Bearer " + ngoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateCaseStatusRequest(RescueCaseStatus.ASSIGNED, ngoId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.assignedNgoId").value(ngoId));

        var savedCase = rescueCaseRepository.findById(caseId).orElseThrow();
        assertThat(savedCase.getStatus()).isEqualTo(RescueCaseStatus.ASSIGNED);
        assertThat(savedCase.getAssignedNgo().getId()).isEqualTo(ngoId);

        // 7. OAuth2 Status Endpoint (returns false when not configured)
        mockMvc.perform(get("/api/v1/auth/oauth2/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.googleEnabled").value(false));
    }
}
