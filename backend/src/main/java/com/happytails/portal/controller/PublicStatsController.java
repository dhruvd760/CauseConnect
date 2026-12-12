package com.happytails.portal.controller;

import com.happytails.portal.dto.response.PublicStatsResponse;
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
@Tag(name = "Public", description = "Public landing page statistics")
public class PublicStatsController {

    private final PublicStatsService publicStatsService;

    @GetMapping("/stats")
    @Operation(summary = "Get platform-wide public statistics")
    public ResponseEntity<PublicStatsResponse> getStats() {
        return ResponseEntity.ok(publicStatsService.getPublicStats());
    }
}
