package com.happytails.portal.controller;

import com.happytails.portal.dto.participation.ParticipationRecordResponse;
import com.happytails.portal.dto.participation.UpdateParticipationHoursRequest;
import com.happytails.portal.security.UserPrincipal;
import com.happytails.portal.service.ParticipationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/participations")
@RequiredArgsConstructor
@Tag(name = "Participations", description = "Volunteer participation hours, attendance status, and feedback management")
public class ParticipationController {

    private final ParticipationService participationService;

    @PatchMapping({"/{id:\\d+}", "/{id:\\d+}/hours"})
    @PreAuthorize("hasRole('NGO_ADMIN')")
    @Operation(summary = "Adjust logged hours, attendance status, and feedback for a participation record")
    public ResponseEntity<ParticipationRecordResponse> adjustParticipationHours(
        @PathVariable Long id,
        @AuthenticationPrincipal UserPrincipal principal,
        @Valid @RequestBody UpdateParticipationHoursRequest request
    ) {
        return ResponseEntity.ok(
            participationService.adjustParticipationHours(id, principal.getId(), request)
        );
    }
}
