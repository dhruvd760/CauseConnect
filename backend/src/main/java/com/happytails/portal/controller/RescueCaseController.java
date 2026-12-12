package com.happytails.portal.controller;

import com.happytails.portal.dto.request.RescueCaseRequest;
import com.happytails.portal.dto.request.UpdateCaseStatusRequest;
import com.happytails.portal.dto.response.RescueCaseResponse;
import com.happytails.portal.security.UserPrincipal;
import com.happytails.portal.service.RescueCaseService;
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
@RequestMapping("/api/v1/cases")
@RequiredArgsConstructor
@Tag(name = "Rescue Cases", description = "Emergency animal rescue case reporting and management")
public class RescueCaseController {

    private final RescueCaseService rescueCaseService;

    @PostMapping
    @Operation(summary = "Submit an emergency animal rescue case", description = "Publicly accessible. Protected by Google reCAPTCHA v3 when enabled.")
    public ResponseEntity<RescueCaseResponse> createCase(
            @Valid @RequestBody RescueCaseRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rescueCaseService.createCase(request, principal));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get rescue case details (reporter, NGO_ADMIN, or ADMIN only)")
    public ResponseEntity<RescueCaseResponse> getCaseById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(rescueCaseService.getCaseById(id, principal));
    }

    @GetMapping
    @Operation(summary = "List rescue cases (all for NGO_ADMIN/ADMIN, own cases for others)")
    public ResponseEntity<Page<RescueCaseResponse>> getCases(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(rescueCaseService.getCases(principal, pageable));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('NGO_ADMIN', 'ADMIN')")
    @Operation(summary = "Update rescue case status and optional NGO assignment")
    public ResponseEntity<RescueCaseResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCaseStatusRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(rescueCaseService.updateCaseStatus(id, request, principal));
    }
}
