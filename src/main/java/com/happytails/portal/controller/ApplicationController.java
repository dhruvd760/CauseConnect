package com.happytails.portal.controller;

import com.happytails.portal.dto.application.ApplicationDecisionRequest;
import com.happytails.portal.dto.application.ApplyOpportunityRequest;
import com.happytails.portal.dto.application.VolunteerApplicationResponse;
import com.happytails.portal.security.UserPrincipal;
import com.happytails.portal.service.ApplicationService;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Applications", description = "Volunteer application submission, NGO review, and withdrawal")
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/opportunities/{opportunityId:\\d+}/apply")
    @PreAuthorize("hasRole('VOLUNTEER')")
    @Operation(summary = "Apply to an upcoming volunteering opportunity as the authenticated volunteer")
    public ResponseEntity<VolunteerApplicationResponse> applyToOpportunity(
        @PathVariable Long opportunityId,
        @AuthenticationPrincipal UserPrincipal principal,
        @Valid @RequestBody(required = false) ApplyOpportunityRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(applicationService.applyToOpportunity(opportunityId, principal.getId(), request));
    }

    @GetMapping("/opportunities/{opportunityId:\\d+}/applications")
    @PreAuthorize("hasRole('NGO_ADMIN')")
    @Operation(summary = "List applications submitted for an NGO's opportunity")
    public ResponseEntity<Page<VolunteerApplicationResponse>> getApplicationsForOpportunity(
        @PathVariable Long opportunityId,
        @AuthenticationPrincipal UserPrincipal principal,
        @PageableDefault(size = 20, sort = "appliedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(
            applicationService.getApplicationsForOpportunity(opportunityId, principal.getId(), pageable)
        );
    }

    @PatchMapping("/applications/{id:\\d+}/decision")
    @PreAuthorize("hasRole('NGO_ADMIN')")
    @Operation(summary = "Accept or reject a pending volunteer application")
    public ResponseEntity<VolunteerApplicationResponse> reviewApplication(
        @PathVariable Long id,
        @AuthenticationPrincipal UserPrincipal principal,
        @Valid @RequestBody ApplicationDecisionRequest request
    ) {
        return ResponseEntity.ok(applicationService.reviewApplication(id, principal.getId(), request));
    }

    @PostMapping("/applications/{id:\\d+}/withdraw")
    @PreAuthorize("hasRole('VOLUNTEER')")
    @Operation(summary = "Withdraw a volunteer's own application before opportunity completion")
    public ResponseEntity<VolunteerApplicationResponse> withdrawApplication(
        @PathVariable Long id,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(applicationService.withdrawApplication(id, principal.getId()));
    }
}
