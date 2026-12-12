package com.happytails.portal.controller;

import com.happytails.portal.dto.ngo.NgoAuthResponse;
import com.happytails.portal.dto.ngo.NgoProfileResponse;
import com.happytails.portal.dto.ngo.NgoRegistrationRequest;
import com.happytails.portal.dto.ngo.NgoUpdateRequest;
import com.happytails.portal.dto.opportunity.OpportunityResponse;
import com.happytails.portal.dto.participation.ParticipationRecordResponse;
import com.happytails.portal.security.UserPrincipal;
import com.happytails.portal.service.NgoService;
import com.happytails.portal.service.OpportunityService;
import com.happytails.portal.service.ParticipationService;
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
@RequestMapping("/api/v1/ngos")
@RequiredArgsConstructor
@Tag(name = "NGOs", description = "NGO registration, directory browsing, and profile management")
public class NgoController {

    private final NgoService ngoService;
    private final OpportunityService opportunityService;
    private final ParticipationService participationService;

    @PostMapping("/register")
    @Operation(summary = "Register a new NGO organization and its admin account atomically (reCAPTCHA protected)")
    public ResponseEntity<NgoAuthResponse> registerNgo(@Valid @RequestBody NgoRegistrationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ngoService.registerNgo(request));
    }

    @GetMapping
    @Operation(summary = "List registered NGOs with optional city, verification, and keyword filters")
    public ResponseEntity<Page<NgoProfileResponse>> listNgos(
        @RequestParam(required = false) String city,
        @RequestParam(required = false) Boolean verified,
        @RequestParam(required = false) String keyword,
        @PageableDefault(size = 12, sort = "organizationName") Pageable pageable
    ) {
        return ResponseEntity.ok(ngoService.listNgos(city, verified, keyword, pageable));
    }

    @GetMapping("/{id:\\d+}")
    @Operation(summary = "Get public profile details for an NGO by ID")
    public ResponseEntity<NgoProfileResponse> getNgo(@PathVariable Long id) {
        return ResponseEntity.ok(ngoService.getNgoById(id));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('NGO_ADMIN')")
    @Operation(summary = "Get the NGO profile managed by the authenticated NGO admin")
    public ResponseEntity<NgoProfileResponse> getMyNgo(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ngoService.getMyNgo(principal.getId()));
    }

    @GetMapping("/me/opportunities")
    @PreAuthorize("hasRole('NGO_ADMIN')")
    @Operation(summary = "List opportunities created by the authenticated NGO")
    public ResponseEntity<Page<OpportunityResponse>> getMyNgoOpportunities(
        @AuthenticationPrincipal UserPrincipal principal,
        @PageableDefault(size = 12, sort = "startDateTime", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(opportunityService.getMyNgoOpportunities(principal.getId(), pageable));
    }

    @GetMapping("/me/participations")
    @PreAuthorize("hasRole('NGO_ADMIN')")
    @Operation(summary = "List volunteer participation records for the authenticated NGO")
    public ResponseEntity<Page<ParticipationRecordResponse>> getMyNgoParticipations(
        @AuthenticationPrincipal UserPrincipal principal,
        @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(participationService.getNgoParticipations(principal.getId(), pageable));
    }

    @PutMapping("/{id:\\d+}")
    @PreAuthorize("hasRole('NGO_ADMIN')")
    @Operation(summary = "Update an NGO profile (restricted to the owning NGO admin)")
    public ResponseEntity<NgoProfileResponse> updateNgo(
        @PathVariable Long id,
        @AuthenticationPrincipal UserPrincipal principal,
        @Valid @RequestBody NgoUpdateRequest request
    ) {
        return ResponseEntity.ok(ngoService.updateNgo(id, principal.getId(), request));
    }
}
