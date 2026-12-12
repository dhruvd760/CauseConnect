package com.happytails.portal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.happytails.portal.dto.request.*;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.enums.*;
import com.happytails.portal.repository.UserRepository;
import com.happytails.portal.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WorkflowEndToEndIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;

    @Test
    void completeWorkflow_ngoVerification_eventPublish_apply_attendance_and_userDeactivation() throws Exception {
        // Seed an ADMIN user
        User admin = userRepository.save(User.builder()
                .fullName("Root Admin")
                .email("root.admin.e2e@example.com")
                .passwordHash(passwordEncoder.encode("AdminPass123!"))
                .provider(AuthProvider.LOCAL)
                .role(Role.ADMIN)
                .active(true)
                .build());
        String adminToken = jwtService.generateAccessToken(admin);

        // 1-2. Register NGO -> confirm PENDING status
        NgoRegisterRequest ngoReq = new NgoRegisterRequest(
                "Maya Sen", "maya.ngo.e2e@example.com", "Password123!", "+91-9800012345",
                "Bengal Animal Aid", "REG-WB-2026-500", "Save street dogs", "Full care",
                "contact@bengalaid.org", "+91-9800012345", null, null, "Park Street", "Kolkata", null, null, null, null
        );
        MvcResult ngoReg = mockMvc.perform(post("/api/v1/ngos/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ngoReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ngo.verificationStatus").value("PENDING"))
                .andExpect(jsonPath("$.ngo.verified").value(false))
                .andReturn();

        JsonNode ngoJson = objectMapper.readTree(ngoReg.getResponse().getContentAsString());
        String ngoToken = ngoJson.get("accessToken").asText();
        long ngoId = ngoJson.get("ngo").get("id").asLong();

        // 3-4. Unverified NGO cannot create/publish events -> 403 Forbidden
        OpportunityRequest eventReq = new OpportunityRequest(
                "Kolkata Rescue Drive", "Emergency rescue and first aid",
                OpportunityCategory.RESCUE_OPERATION, UrgencyLevel.HIGH,
                "Salt Lake", "Kolkata", null, null,
                LocalDateTime.now().plusDays(3), LocalDateTime.now().plusDays(3).plusHours(5),
                LocalDateTime.now().plusDays(2), 5, 5.0, OpportunityStatus.DRAFT, null, "First aid training"
        );
        mockMvc.perform(post("/api/v1/opportunities")
                        .header("Authorization", "Bearer " + ngoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eventReq)))
                .andExpect(status().isForbidden());

        // 5-6. Admin approves NGO -> VERIFIED
        mockMvc.perform(put("/api/v1/admin/ngos/" + ngoId + "/verify")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verificationStatus").value("VERIFIED"))
                .andExpect(jsonPath("$.verified").value(true));

        // 7-8. Approved NGO creates DRAFT event and publishes it
        MvcResult draftRes = mockMvc.perform(post("/api/v1/opportunities")
                        .header("Authorization", "Bearer " + ngoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eventReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andReturn();
        long eventId = objectMapper.readTree(draftRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(patch("/api/v1/opportunities/" + eventId + "/publish")
                        .header("Authorization", "Bearer " + ngoToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UPCOMING"));

        // 9-12. Volunteer registers, browses, and applies -> PENDING
        RegisterRequest volReq = new RegisterRequest(
                "Arjun Das", "arjun.e2e@example.com", "Password123!", "+91-9830011122",
                Role.VOLUNTEER, "Dog Handling", "Kolkata", null, null, true, null, null
        );
        MvcResult volReg = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(volReq)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode volJson = objectMapper.readTree(volReg.getResponse().getContentAsString());
        String volToken = volJson.get("accessToken").asText();
        long volUserId = volJson.get("user").get("id").asLong();

        MvcResult applyRes = mockMvc.perform(post("/api/v1/opportunities/" + eventId + "/apply")
                        .header("Authorization", "Bearer " + volToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ApplyOpportunityRequest("Ready to rescue"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();
        long appId = objectMapper.readTree(applyRes.getResponse().getContentAsString()).get("id").asLong();

        // 13-14. Duplicate application prevented -> 409 Conflict
        mockMvc.perform(post("/api/v1/opportunities/" + eventId + "/apply")
                        .header("Authorization", "Bearer " + volToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ApplyOpportunityRequest("Duplicate"))))
                .andExpect(status().isConflict());

        // 15-17. NGO approves volunteer & marks attendance PRESENT
        mockMvc.perform(patch("/api/v1/applications/" + appId + "/decision")
                        .header("Authorization", "Bearer " + ngoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ApplicationDecisionRequest(ApplicationStatus.ACCEPTED, "Approved"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        mockMvc.perform(post("/api/v1/applications/" + appId + "/attendance")
                        .header("Authorization", "Bearer " + ngoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateAttendanceRequest(AttendanceStatus.PRESENT, "On time"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attendanceStatus").value("PRESENT"))
                .andExpect(jsonPath("$.hoursLogged").value(5.0));

        // 18-19. Volunteer sees updated attendance & dashboard stats
        mockMvc.perform(get("/api/v1/volunteers/me/participations")
                        .header("Authorization", "Bearer " + volToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].attendanceStatus").value("PRESENT"));

        mockMvc.perform(get("/api/v1/volunteers/me/dashboard")
                        .header("Authorization", "Bearer " + volToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalHoursContributed").value(5.0));

        // Admin deactivates volunteer -> token is immediately rejected (401)
        mockMvc.perform(patch("/api/v1/admin/users/" + volUserId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateUserStatusRequest(false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + volToken))
                .andExpect(status().isUnauthorized());
    }
}
