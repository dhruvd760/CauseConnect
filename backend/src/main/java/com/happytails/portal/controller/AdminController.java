package com.happytails.portal.controller;

import com.happytails.portal.dto.dashboard.AdminDashboardResponse;
import com.happytails.portal.dto.request.RejectNgoRequest;
import com.happytails.portal.dto.request.UpdateUserStatusRequest;
import com.happytails.portal.dto.response.NgoProfileResponse;
import com.happytails.portal.dto.response.OpportunityResponse;
import com.happytails.portal.dto.response.UserResponse;
import com.happytails.portal.entity.enums.NgoVerificationStatus;
import com.happytails.portal.security.UserPrincipal;
import com.happytails.portal.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Platform administration, NGO verification, user management, and monitoring")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get platform overview statistics (ADMIN only)")
    public ResponseEntity<AdminDashboardResponse> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboard());
    }

    @GetMapping("/ngos")
    @Operation(summary = "List registered NGOs with optional verification status filter")
    public ResponseEntity<Page<NgoProfileResponse>> getNgos(
            @RequestParam(required = false) NgoVerificationStatus status,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(adminService.getNgos(status, pageable));
    }

    @PutMapping("/ngos/{id}/verify")
    @Operation(summary = "Approve and verify an NGO registration")
    public ResponseEntity<NgoProfileResponse> verifyNgo(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.verifyNgo(id));
    }

    @PutMapping("/ngos/{id}/reject")
    @Operation(summary = "Reject an NGO registration with a reason")
    public ResponseEntity<NgoProfileResponse> rejectNgo(
            @PathVariable Long id,
            @Valid @RequestBody RejectNgoRequest request
    ) {
        return ResponseEntity.ok(adminService.rejectNgo(id, request));
    }

    @GetMapping("/users")
    @Operation(summary = "List all registered platform users")
    public ResponseEntity<Page<UserResponse>> getUsers(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(adminService.getUsers(pageable));
    }

    @PatchMapping("/users/{id}/status")
    @Operation(summary = "Activate or deactivate a user account")
    public ResponseEntity<UserResponse> updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(adminService.updateUserStatus(id, request, principal.getId()));
    }

    @GetMapping("/events")
    @Operation(summary = "Monitor all events across NGOs")
    public ResponseEntity<Page<OpportunityResponse>> getAllEvents(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(adminService.getAllEvents(pageable));
    }
}
