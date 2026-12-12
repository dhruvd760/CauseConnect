package com.happytails.portal.controller;

import com.happytails.portal.dto.dashboard.PlatformStatsResponse;
import com.happytails.portal.service.PublicStatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public")
@RequiredArgsConstructor
@Tag(name = "Public Stats", description = "Platform-wide public impact metrics for the landing page")
public class PublicStatsController {

    private final PublicStatsService publicStatsService;

    @GetMapping("/stats")
    @Operation(summary = "Get live platform impact totals (volunteers, NGOs, completed initiatives, hours served)")
    public ResponseEntity<PlatformStatsResponse> getPlatformStats() {
        return ResponseEntity.ok(publicStatsService.getPlatformStats());
    }
}
