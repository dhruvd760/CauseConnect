package com.happytails.portal.controller;

import com.happytails.portal.dto.request.CompleteOpportunityRequest;
import com.happytails.portal.dto.request.OpportunityRequest;
import com.happytails.portal.dto.response.CompletedOpportunityResponse;
import com.happytails.portal.dto.response.OpportunityResponse;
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
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/opportunities")
@RequiredArgsConstructor
@Tag(name = "Opportunities", description = "Volunteering and rescue opportunities management and browsing")
public class OpportunityController {

    private final OpportunityService opportunityService;

    @GetMapping
    @Operation(summary = "Search and filter opportunities with pagination")
    public ResponseEntity<Page<OpportunityResponse>> searchOpportunities(
            @RequestParam(required = false) OpportunityStatus status,
            @RequestParam(required = false) OpportunityCategory category,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) UrgencyLevel urgency,
            @RequestParam(required = false) Long ngoId,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 12) Pageable pageable
    ) {
        return ResponseEntity.ok(
                opportunityService.searchOpportunities(status, category, city, urgency, ngoId, keyword, pageable)
        );
    }

    @GetMapping("/upcoming")
    @Operation(summary = "Get upcoming opportunities with future start dates")
    public ResponseEntity<Page<OpportunityResponse>> getUpcoming(@PageableDefault(size = 12) Pageable pageable) {
        return ResponseEntity.ok(opportunityService.getUpcomingOpportunities(pageable));
    }

    @GetMapping("/completed")
    @Operation(summary = "Get completed initiatives with volunteer count and impact summary")
    public ResponseEntity<Page<CompletedOpportunityResponse>> getCompleted(@PageableDefault(size = 12) Pageable pageable) {
        return ResponseEntity.ok(opportunityService.getCompletedOpportunities(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get opportunity details by ID")
    public ResponseEntity<OpportunityResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(opportunityService.getOpportunityById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('NGO_ADMIN')")
    @Operation(summary = "Create a new opportunity (NGO_ADMIN only)")
    public ResponseEntity<OpportunityResponse> create(
            @Valid @RequestBody OpportunityRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(opportunityService.createOpportunity(request, principal.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('NGO_ADMIN', 'ADMIN')")
    @Operation(summary = "Update an opportunity (owning NGO_ADMIN or ADMIN)")
    public ResponseEntity<OpportunityResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody OpportunityRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(opportunityService.updateOpportunity(id, request, principal));
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('NGO_ADMIN', 'ADMIN')")
    @Operation(summary = "Publish a draft opportunity (verified NGO_ADMIN or ADMIN)")
    public ResponseEntity<OpportunityResponse> publish(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(opportunityService.publishOpportunity(id, principal));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('NGO_ADMIN', 'ADMIN')")
    @Operation(summary = "Delete an opportunity without applications (owning NGO_ADMIN or ADMIN)")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        opportunityService.deleteOpportunity(id, principal);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('NGO_ADMIN', 'ADMIN')")
    @Operation(summary = "Mark opportunity completed and credit verified volunteer hours")
    public ResponseEntity<OpportunityResponse> complete(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) CompleteOpportunityRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(opportunityService.completeOpportunity(id, request, principal));
    }
}
