package com.happytails.portal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.happytails.portal.dto.application.ApplicationDecisionRequest;
import com.happytails.portal.dto.application.ApplyOpportunityRequest;
import com.happytails.portal.dto.auth.RegisterRequest;
import com.happytails.portal.dto.emergency.CreateEmergencyCaseRequest;
import com.happytails.portal.dto.ngo.NgoRegistrationRequest;
import com.happytails.portal.dto.opportunity.CreateOpportunityRequest;
import com.happytails.portal.entity.enums.ApplicationStatus;
import com.happytails.portal.entity.enums.OpportunityCategory;
import com.happytails.portal.entity.enums.UrgencyLevel;
import com.happytails.portal.entity.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PortalSmokeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void endToEndPortalFlow_succeeds() throws Exception {
        // 1. Public stats endpoint is accessible without authentication
        mockMvc.perform(get("/api/v1/public/stats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalVolunteers").exists())
            .andExpect(jsonPath("$.verifiedNgosCount").exists());

        // 2. Register an NGO and its admin account
        NgoRegistrationRequest ngoReq = new NgoRegistrationRequest(
            "Ananya Sharma",
            "smoke-ngo@happytails.org",
            "SecurePass123!",
            "+91-9820011223",
            "Happy Tails Smoke NGO",
            "NGO-SMOKE-001",
            "Saving stray animals",
            "Community animal rescue organization",
            "contact-smoke@happytails.org",
            "+91-22-40012233",
            "https://happytails.org",
            null,
            "42 Bandra West",
            "Mumbai",
            19.0596,
            72.8295
        );

        MvcResult ngoRegResult = mockMvc.perform(post("/api/v1/ngos/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(ngoReq)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.ngoProfile.organizationName").value("Happy Tails Smoke NGO"))
            .andReturn();

        String ngoToken = objectMapper.readTree(ngoRegResult.getResponse().getContentAsString())
            .get("accessToken").asText();

        // 3. NGO admin creates an upcoming volunteering opportunity
        LocalDateTime now = LocalDateTime.now();
        CreateOpportunityRequest oppReq = new CreateOpportunityRequest(
            "Emergency Stray Rescue",
            "Assist rescue team in Bandra",
            OpportunityCategory.RESCUE_OPERATION,
            UrgencyLevel.EMERGENCY,
            "Bandra West",
            "Mumbai",
            19.0596,
            72.8295,
            now.plusDays(1),
            now.plusDays(1).plusHours(5),
            now.plusHours(12),
            5,
            5.0,
            null
        );

        MvcResult oppResult = mockMvc.perform(post("/api/v1/opportunities")
                .header("Authorization", "Bearer " + ngoToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(oppReq)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("Emergency Stray Rescue"))
            .andReturn();

        long opportunityId = objectMapper.readTree(oppResult.getResponse().getContentAsString())
            .get("id").asLong();

        // 4. Register a volunteer
        RegisterRequest volReq = new RegisterRequest(
            "Priya Nair",
            "smoke-vol@example.com",
            "SecurePass123!",
            "+91-9820198201",
            UserRole.VOLUNTEER,
            Set.of("First Aid"),
            "Mumbai",
            19.0760,
            72.8777,
            true
        );

        MvcResult volRegResult = mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(volReq)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andReturn();

        String volunteerToken = objectMapper.readTree(volRegResult.getResponse().getContentAsString())
            .get("accessToken").asText();

        // 5. Public browse opportunities returns the created opportunity
        mockMvc.perform(get("/api/v1/opportunities").param("city", "Mumbai"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))));

        // 6. Volunteer applies to the opportunity
        MvcResult applyResult = mockMvc.perform(post("/api/v1/opportunities/" + opportunityId + "/apply")
                .header("Authorization", "Bearer " + volunteerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ApplyOpportunityRequest("Ready to help"))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andReturn();

        long applicationId = objectMapper.readTree(applyResult.getResponse().getContentAsString())
            .get("id").asLong();

        // 7. NGO admin accepts the application
        mockMvc.perform(patch("/api/v1/applications/" + applicationId + "/decision")
                .header("Authorization", "Bearer " + ngoToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new ApplicationDecisionRequest(ApplicationStatus.ACCEPTED, "Approved")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ACCEPTED"));

        // 8. NGO admin completes the opportunity, crediting hours
        mockMvc.perform(post("/api/v1/opportunities/" + opportunityId + "/complete")
                .header("Authorization", "Bearer " + ngoToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("COMPLETED"));

        // 9. Volunteer checks dashboard and sees credited hours & completed count
        mockMvc.perform(get("/api/v1/volunteers/me/dashboard")
                .header("Authorization", "Bearer " + volunteerToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalHoursContributed").value(5.0))
            .andExpect(jsonPath("$.completedActivitiesCount").value(1));

        // 10. Public citizen submits an emergency case
        CreateEmergencyCaseRequest emergencyReq = new CreateEmergencyCaseRequest(
            "Siddharth Rao",
            "+91-9820778899",
            "siddharth@example.com",
            "Dog",
            "Injured puppy near station",
            "Needs immediate veterinary check",
            "Dadar Station East",
            "Mumbai",
            19.0178,
            72.8478,
            UrgencyLevel.EMERGENCY,
            null
        );

        MvcResult emergencyResult = mockMvc.perform(post("/api/v1/emergencies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emergencyReq)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("REPORTED"))
            .andReturn();

        JsonNode emergencyJson = objectMapper.readTree(emergencyResult.getResponse().getContentAsString());
        long emergencyId = emergencyJson.get("id").asLong();

        mockMvc.perform(get("/api/v1/emergencies/" + emergencyId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Injured puppy near station"));
    }
}
