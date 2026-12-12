package com.happytails.portal.controller;

import com.happytails.portal.dto.request.UpdateAttendanceRequest;
import com.happytails.portal.dto.request.UpdateHoursRequest;
import com.happytails.portal.dto.response.ParticipationRecordResponse;
import com.happytails.portal.security.UserPrincipal;
import com.happytails.portal.service.ParticipationService;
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
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Participations", description = "Volunteer participation history, hours, and attendance tracking")
public class ParticipationController {

    private final ParticipationService participationService;

    @GetMapping("/volunteers/me/participations")
    @PreAuthorize("hasRole('VOLUNTEER')")
    @Operation(summary = "Get current volunteer's participation records")
    public ResponseEntity<Page<ParticipationRecordResponse>> getMyParticipations(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(participationService.getVolunteerParticipations(principal.getId(), pageable));
    }

    @PatchMapping("/participations/{id}/hours")
    @PreAuthorize("hasAnyRole('NGO_ADMIN', 'ADMIN')")
    @Operation(summary = "Adjust verified hours on a participation record (owning NGO_ADMIN or ADMIN)")
    public ResponseEntity<ParticipationRecordResponse> updateHours(
            @PathVariable Long id,
            @Valid @RequestBody UpdateHoursRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(participationService.updateHours(id, request, principal));
    }

    @PatchMapping("/participations/{id}/attendance")
    @PreAuthorize("hasAnyRole('NGO_ADMIN', 'ADMIN')")
    @Operation(summary = "Update attendance status on a participation record (owning NGO_ADMIN or ADMIN)")
    public ResponseEntity<ParticipationRecordResponse> updateAttendance(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAttendanceRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(participationService.updateAttendance(id, request, principal));
    }

    @PostMapping("/applications/{applicationId}/attendance")
    @PreAuthorize("hasAnyRole('NGO_ADMIN', 'ADMIN')")
    @Operation(summary = "Mark volunteer attendance (PRESENT/ABSENT) for an approved application")
    public ResponseEntity<ParticipationRecordResponse> markAttendanceByApplication(
            @PathVariable Long applicationId,
            @Valid @RequestBody UpdateAttendanceRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(participationService.markAttendanceByApplication(applicationId, request, principal));
    }
}
