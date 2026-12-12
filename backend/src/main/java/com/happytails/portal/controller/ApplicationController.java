package com.happytails.portal.controller;

import com.happytails.portal.dto.request.ApplicationDecisionRequest;
import com.happytails.portal.dto.request.ApplyOpportunityRequest;
import com.happytails.portal.dto.response.VolunteerApplicationResponse;
import com.happytails.portal.security.UserPrincipal;
import com.happytails.portal.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Applications", description = "Volunteer opportunity applications and NGO review decisions")
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/opportunities/{opportunityId}/apply")
    @PreAuthorize("hasAnyRole('VOLUNTEER', 'ADMIN')")
    @Operation(summary = "Apply to a volunteering opportunity (VOLUNTEER or ADMIN)")
    public ResponseEntity<VolunteerApplicationResponse> apply(
            @PathVariable Long opportunityId,
            @RequestBody(required = false) ApplyOpportunityRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.apply(opportunityId, request, principal.getId()));
    }

    @PatchMapping("/applications/{applicationId}/decision")
    @PreAuthorize("hasAnyRole('NGO_ADMIN', 'ADMIN')")
    @Operation(summary = "Accept or reject a volunteer application (owning NGO_ADMIN or ADMIN)")
    public ResponseEntity<VolunteerApplicationResponse> decide(
            @PathVariable Long applicationId,
            @Valid @RequestBody ApplicationDecisionRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(applicationService.decide(applicationId, request, principal));
    }

    @PatchMapping("/applications/{applicationId}/withdraw")
    @PreAuthorize("hasAnyRole('VOLUNTEER', 'ADMIN')")
    @Operation(summary = "Withdraw a pending volunteer application (owning VOLUNTEER or ADMIN)")
    public ResponseEntity<VolunteerApplicationResponse> withdraw(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(applicationService.withdraw(applicationId, principal));
    }

    @GetMapping("/opportunities/{opportunityId}/applications")
    @PreAuthorize("hasAnyRole('NGO_ADMIN', 'ADMIN')")
    @Operation(summary = "List applications for an opportunity (owning NGO_ADMIN or ADMIN)")
    public ResponseEntity<Page<VolunteerApplicationResponse>> getOpportunityApplications(
            @PathVariable Long opportunityId,
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(applicationService.getOpportunityApplications(opportunityId, principal, pageable));
    }

    @GetMapping("/volunteers/me/applications")
    @PreAuthorize("hasAnyRole('VOLUNTEER', 'ADMIN')")
    @Operation(summary = "List current user's submitted applications")
    public ResponseEntity<Page<VolunteerApplicationResponse>> getMyApplications(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(applicationService.getMyApplications(principal.getId(), pageable));
    }
}
