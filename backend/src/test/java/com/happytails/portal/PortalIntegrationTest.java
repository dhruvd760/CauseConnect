package com.happytails.portal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.happytails.portal.dto.request.*;
import com.happytails.portal.entity.enums.*;
import com.happytails.portal.repository.NgoProfileRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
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
class PortalIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private NgoProfileRepository ngoProfileRepository;

    @Test
    void fullEndToEndWorkflow() throws Exception {
        // 1. Register NGO
        NgoRegisterRequest ngoReq = new NgoRegisterRequest(
                "Neha Kapoor", "neha.ngo@example.com", "Password123!", "+91-9000011111",
                "CareForPaws", "REG-2026-999", "Help stray animals", "Full NGO description",
                "contact@careforpaws.org", "+91-9000011111", "https://careforpaws.org",
                null, "MG Road", "Pune", 18.52, 73.85, null, null
        );
        MvcResult ngoRes = mockMvc.perform(post("/api/v1/ngos/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ngoReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ngo.organizationName").value("CareForPaws"))
                .andReturn();

        JsonNode ngoJson = objectMapper.readTree(ngoRes.getResponse().getContentAsString());
        String ngoToken = ngoJson.get("accessToken").asText();
        long ngoId = ngoJson.get("ngo").get("id").asLong();
        var ngoEntity = ngoProfileRepository.findById(ngoId).orElseThrow();
        ngoEntity.setVerified(true);
        ngoEntity.setVerificationStatus(NgoVerificationStatus.VERIFIED);
        ngoProfileRepository.save(ngoEntity);

        // 2. Create Opportunity
        OpportunityRequest oppReq = new OpportunityRequest(
                "Pune Shelter Cleaning", "Clean kennels and feed puppies",
                OpportunityCategory.SHELTER_CARE, UrgencyLevel.HIGH,
                "Koregaon Park", "Pune", 18.53, 73.89,
                LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(2).plusHours(5),
                LocalDateTime.now().plusDays(1), 5, 10.0, OpportunityStatus.UPCOMING, null, null
        );
        MvcResult oppRes = mockMvc.perform(post("/api/v1/opportunities")
                        .header("Authorization", "Bearer " + ngoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(oppReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Pune Shelter Cleaning"))
                .andReturn();

        long oppId = objectMapper.readTree(oppRes.getResponse().getContentAsString()).get("id").asLong();

        // 3. Filter Opportunities
        mockMvc.perform(get("/api/v1/opportunities")
                        .param("city", "Pune")
                        .param("category", "SHELTER_CARE")
                        .param("keyword", "Cleaning"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(oppId));

        // 4. Register Volunteer
        RegisterRequest volReq = new RegisterRequest(
                "Kabir Verma", "kabir.vol@example.com", "Password123!", "+91-9111122222",
                Role.VOLUNTEER, "Shelter Care", "Pune", 18.52, 73.85, true, null, null
        );
        MvcResult volRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(volReq)))
                .andExpect(status().isCreated())
                .andReturn();

        String volToken = objectMapper.readTree(volRes.getResponse().getContentAsString())
                .get("accessToken").asText();

        // 5. Volunteer applies to opportunity
        MvcResult appRes = mockMvc.perform(post("/api/v1/opportunities/" + oppId + "/apply")
                        .header("Authorization", "Bearer " + volToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ApplyOpportunityRequest("Ready to help!"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();

        long appId = objectMapper.readTree(appRes.getResponse().getContentAsString()).get("id").asLong();

        // Duplicate application -> 409 Conflict
        mockMvc.perform(post("/api/v1/opportunities/" + oppId + "/apply")
                        .header("Authorization", "Bearer " + volToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ApplyOpportunityRequest("Again"))))
                .andExpect(status().isConflict());

        // 6. NGO accepts application
        mockMvc.perform(patch("/api/v1/applications/" + appId + "/decision")
                        .header("Authorization", "Bearer " + ngoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ApplicationDecisionRequest(ApplicationStatus.ACCEPTED, "Welcome!"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        // 7. NGO completes opportunity
        mockMvc.perform(patch("/api/v1/opportunities/" + oppId + "/complete")
                        .header("Authorization", "Bearer " + ngoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CompleteOpportunityRequest(null, "Awesome dedication!"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // 8. Volunteer dashboard reflects 10.0 hours -> COMMUNITY_HERO
        mockMvc.perform(get("/api/v1/volunteers/me/dashboard")
                        .header("Authorization", "Bearer " + volToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalHoursContributed").value(10.0))
                .andExpect(jsonPath("$.completedActivitiesCount").value(1))
                .andExpect(jsonPath("$.impactTier").value("COMMUNITY_HERO"));

        // 9. Public stats endpoint
        mockMvc.perform(get("/api/v1/public/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalHoursServed").isNumber())
                .andExpect(jsonPath("$.completedInitiativesCount").isNumber());

        // 10. Emergency rescue case submission (public) & NGO status update
        RescueCaseRequest caseReq = new RescueCaseRequest(
                "Cat", "Kitten stuck on tree", "FC Road", "Pune",
                18.52, 73.84, "Citizen Riya", "+91-9222233333", UrgencyLevel.EMERGENCY, null
        );
        MvcResult caseRes = mockMvc.perform(post("/api/v1/cases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(caseReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REPORTED"))
                .andReturn();

        long caseId = objectMapper.readTree(caseRes.getResponse().getContentAsString()).get("id").asLong();

        // Volunteer cannot view anonymous rescue case -> 403
        mockMvc.perform(get("/api/v1/cases/" + caseId)
                        .header("Authorization", "Bearer " + volToken))
                .andExpect(status().isForbidden());

        // NGO updates rescue case status
        mockMvc.perform(patch("/api/v1/cases/" + caseId + "/status")
                        .header("Authorization", "Bearer " + ngoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateCaseStatusRequest(RescueCaseStatus.ASSIGNED, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"));
    }
}
