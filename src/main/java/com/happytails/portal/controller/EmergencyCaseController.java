package com.happytails.portal.controller;

import com.happytails.portal.dto.emergency.ClaimEmergencyCaseRequest;
import com.happytails.portal.dto.emergency.CreateEmergencyCaseRequest;
import com.happytails.portal.dto.emergency.EmergencyCaseResponse;
import com.happytails.portal.entity.enums.EmergencyStatus;
import com.happytails.portal.security.UserPrincipal;
import com.happytails.portal.service.EmergencyCaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/v1/emergencies", "/api/v1/cases"})
@RequiredArgsConstructor
@Tag(name = "Emergency Cases", description = "Citizen emergency animal rescue reporting, NGO dispatch/claim, and resolution")
public class EmergencyCaseController {

    private final EmergencyCaseService emergencyCaseService;

    @PostMapping
    @Operation(summary = "Report an animal emergency case (reCAPTCHA protected, open to citizens and authenticated users)")
    public ResponseEntity<EmergencyCaseResponse> submitEmergencyCase(
        @Valid @RequestBody CreateEmergencyCaseRequest request,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        Long reporterUserId = principal != null ? principal.getId() : null;
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(emergencyCaseService.submitEmergencyCase(request, reporterUserId));
    }

    @GetMapping
    @Operation(summary = "List reported emergency cases with optional status and city filters")
    public ResponseEntity<Page<EmergencyCaseResponse>> listEmergencyCases(
        @RequestParam(required = false) EmergencyStatus status,
        @RequestParam(required = false) String city,
        @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(emergencyCaseService.listEmergencyCases(status, city, pageable));
    }

    @GetMapping("/{id:\\d+}")
    @Operation(summary = "Get details for an emergency case by ID")
    public ResponseEntity<EmergencyCaseResponse> getEmergencyCase(@PathVariable Long id) {
        return ResponseEntity.ok(emergencyCaseService.getEmergencyCaseById(id));
    }

    @PostMapping("/{id:\\d+}/claim")
    @PreAuthorize("hasRole('NGO_ADMIN')")
    @Operation(summary = "Claim an emergency case for the authenticated NGO and optionally spawn a rescue opportunity")
    public ResponseEntity<EmergencyCaseResponse> claimEmergencyCase(
        @PathVariable Long id,
        @AuthenticationPrincipal UserPrincipal principal,
        @Valid @RequestBody(required = false) ClaimEmergencyCaseRequest request
    ) {
        return ResponseEntity.ok(
            emergencyCaseService.claimEmergencyCase(id, principal.getId(), request)
        );
    }

    @PostMapping("/{id:\\d+}/resolve")
    @PreAuthorize("hasRole('NGO_ADMIN')")
    @Operation(summary = "Mark an emergency case as RESOLVED")
    public ResponseEntity<EmergencyCaseResponse> resolveEmergencyCase(
        @PathVariable Long id,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(emergencyCaseService.resolveEmergencyCase(id, principal.getId()));
    }
}
