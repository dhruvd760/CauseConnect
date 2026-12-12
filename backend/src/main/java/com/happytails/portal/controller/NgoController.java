package com.happytails.portal.controller;

import com.happytails.portal.dto.request.NgoRegisterRequest;
import com.happytails.portal.dto.request.NgoUpdateRequest;
import com.happytails.portal.dto.response.NgoProfileResponse;
import com.happytails.portal.dto.response.NgoRegistrationResponse;
import com.happytails.portal.dto.response.ParticipationRecordResponse;
import com.happytails.portal.security.UserPrincipal;
import com.happytails.portal.service.NgoService;
import com.happytails.portal.service.ParticipationService;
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
@RequestMapping("/api/v1/ngos")
@RequiredArgsConstructor
@Tag(name = "NGOs", description = "NGO registration, profile browsing, and management")
public class NgoController {

    private final NgoService ngoService;
    private final ParticipationService participationService;

    @PostMapping("/register")
    @Operation(summary = "Register a new NGO and its admin account", description = "Atomically creates an NGO_ADMIN user and NgoProfile. Protected by reCAPTCHA v3 when enabled.")
    public ResponseEntity<NgoRegistrationResponse> register(@Valid @RequestBody NgoRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ngoService.registerNgo(request));
    }

    @GetMapping
    @Operation(summary = "Browse verified NGO profiles")
    public ResponseEntity<Page<NgoProfileResponse>> getVerifiedNgos(@PageableDefault(size = 12) Pageable pageable) {
        return ResponseEntity.ok(ngoService.getVerifiedNgos(pageable));
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('NGO_ADMIN', 'ADMIN')")
    @Operation(summary = "Get current NGO admin's organization profile (or primary NGO for ADMIN)")
    public ResponseEntity<NgoProfileResponse> getMyNgo(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ngoService.getMyNgo(principal));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get NGO profile by ID")
    public ResponseEntity<NgoProfileResponse> getNgoById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ngoService.getNgoById(id, principal));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('NGO_ADMIN', 'ADMIN')")
    @Operation(summary = "Update NGO profile (owning NGO_ADMIN or ADMIN)")
    public ResponseEntity<NgoProfileResponse> updateNgo(
            @PathVariable Long id,
            @Valid @RequestBody NgoUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ngoService.updateNgo(id, request, principal));
    }

    @GetMapping("/me/participations")
    @PreAuthorize("hasAnyRole('NGO_ADMIN', 'ADMIN')")
    @Operation(summary = "Get participation records for the current NGO (or all NGOs for ADMIN)")
    public ResponseEntity<Page<ParticipationRecordResponse>> getMyNgoParticipations(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(participationService.getNgoParticipations(principal, pageable));
    }
}
