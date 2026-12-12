package com.happytails.portal.controller;

import com.happytails.portal.dto.application.VolunteerApplicationResponse;
import com.happytails.portal.dto.dashboard.VolunteerDashboardResponse;
import com.happytails.portal.dto.participation.ParticipationRecordResponse;
import com.happytails.portal.security.UserPrincipal;
import com.happytails.portal.service.ApplicationService;
import com.happytails.portal.service.ParticipationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/volunteers/me")
@PreAuthorize("hasRole('VOLUNTEER')")
@RequiredArgsConstructor
@Tag(name = "Volunteer Portal", description = "Authenticated volunteer dashboard, applications, and participation history")
public class VolunteerController {

    private final ApplicationService applicationService;
    private final ParticipationService participationService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get volunteer impact dashboard metrics, category breakdown, 6-month trend, and recent activities")
    public ResponseEntity<VolunteerDashboardResponse> getDashboard(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(participationService.getVolunteerDashboard(principal.getId()));
    }

    @GetMapping("/applications")
    @Operation(summary = "List the authenticated volunteer's submitted applications")
    public ResponseEntity<Page<VolunteerApplicationResponse>> getMyApplications(
        @AuthenticationPrincipal UserPrincipal principal,
        @PageableDefault(size = 20, sort = "appliedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(applicationService.getMyApplications(principal.getId(), pageable));
    }

    @GetMapping("/participations")
    @Operation(summary = "List the authenticated volunteer's participation records and credited hours")
    public ResponseEntity<Page<ParticipationRecordResponse>> getMyParticipations(
        @AuthenticationPrincipal UserPrincipal principal,
        @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(participationService.getVolunteerParticipations(principal.getId(), pageable));
    }
}
