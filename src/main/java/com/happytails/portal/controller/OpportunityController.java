package com.happytails.portal.controller;

import com.happytails.portal.dto.opportunity.CompleteOpportunityRequest;
import com.happytails.portal.dto.opportunity.CompletedInitiativeResponse;
import com.happytails.portal.dto.opportunity.CreateOpportunityRequest;
import com.happytails.portal.dto.opportunity.OpportunityResponse;
import com.happytails.portal.dto.opportunity.UpdateOpportunityRequest;
import com.happytails.portal.entity.enums.OpportunityCategory;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.entity.enums.UrgencyLevel;
import com.happytails.portal.security.UserPrincipal;
import com.happytails.portal.service.OpportunityService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/opportunities")
@RequiredArgsConstructor
@Tag(name = "Opportunities", description = "Volunteering opportunity discovery, lifecycle management, and completion")
public class OpportunityController {

    private final OpportunityService opportunityService;

    @GetMapping
    @Operation(summary = "Browse volunteering opportunities with optional status, category, city, urgency, NGO, and keyword filters")
    public ResponseEntity<Page<OpportunityResponse>> browseOpportunities(
        @RequestParam(required = false) OpportunityStatus status,
        @RequestParam(required = false) OpportunityCategory category,
        @RequestParam(required = false) String city,
        @RequestParam(required = false) UrgencyLevel urgency,
        @RequestParam(required = false) Long ngoId,
        @RequestParam(required = false) String keyword,
        @PageableDefault(size = 12, sort = "startDateTime", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(
            opportunityService.browseOpportunities(status, category, city, urgency, ngoId, keyword, pageable)
        );
    }

    @GetMapping("/upcoming")
    @Operation(summary = "List upcoming volunteering activities starting after the current time")
    public ResponseEntity<Page<OpportunityResponse>> getUpcomingActivities(
        @PageableDefault(size = 12, sort = "startDateTime", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(opportunityService.getUpcomingActivities(pageable));
    }

    @GetMapping("/completed")
    @Operation(summary = "List completed volunteering initiatives with participant and hours totals")
    public ResponseEntity<Page<CompletedInitiativeResponse>> getCompletedInitiatives(
        @PageableDefault(size = 12, sort = "endDateTime", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(opportunityService.getCompletedInitiatives(pageable));
    }

    @GetMapping("/{id:\\d+}")
    @Operation(summary = "Get full details for a volunteering opportunity by ID")
    public ResponseEntity<OpportunityResponse> getOpportunity(@PathVariable Long id) {
        return ResponseEntity.ok(opportunityService.getOpportunityById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('NGO_ADMIN')")
    @Operation(summary = "Create a new volunteering opportunity for the authenticated NGO")
    public ResponseEntity<OpportunityResponse> createOpportunity(
        @AuthenticationPrincipal UserPrincipal principal,
        @Valid @RequestBody CreateOpportunityRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(opportunityService.createOpportunity(principal.getId(), request));
    }

    @PutMapping("/{id:\\d+}")
    @PreAuthorize("hasRole('NGO_ADMIN')")
    @Operation(summary = "Update an existing volunteering opportunity (restricted to the owning NGO admin)")
    public ResponseEntity<OpportunityResponse> updateOpportunity(
        @PathVariable Long id,
        @AuthenticationPrincipal UserPrincipal principal,
        @Valid @RequestBody UpdateOpportunityRequest request
    ) {
        return ResponseEntity.ok(opportunityService.updateOpportunity(id, principal.getId(), request));
    }

    @PostMapping("/{id:\\d+}/complete")
    @PreAuthorize("hasRole('NGO_ADMIN')")
    @Operation(summary = "Mark an opportunity as COMPLETED and credit participation hours to accepted volunteers")
    public ResponseEntity<OpportunityResponse> completeOpportunity(
        @PathVariable Long id,
        @AuthenticationPrincipal UserPrincipal principal,
        @Valid @RequestBody(required = false) CompleteOpportunityRequest request
    ) {
        return ResponseEntity.ok(opportunityService.completeOpportunity(id, principal.getId(), request));
    }
}
