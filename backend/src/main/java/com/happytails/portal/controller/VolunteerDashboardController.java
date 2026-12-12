package com.happytails.portal.controller;

import com.happytails.portal.dto.dashboard.VolunteerDashboardResponse;
import com.happytails.portal.security.UserPrincipal;
import com.happytails.portal.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/volunteers/me")
@RequiredArgsConstructor
@Tag(name = "Volunteer Dashboard", description = "Volunteer contribution metrics, impact tier, and activity trends")
public class VolunteerDashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('VOLUNTEER', 'ADMIN')")
    @Operation(summary = "Get volunteer contribution dashboard metrics")
    public ResponseEntity<VolunteerDashboardResponse> getDashboard(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(dashboardService.getVolunteerDashboard(principal.getId()));
    }
}
