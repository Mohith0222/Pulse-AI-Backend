package com.pulseai.controller;

import com.pulseai.dto.InsightsResponseDto;
import com.pulseai.service.InsightsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/campaigns")
@RequiredArgsConstructor
public class InsightsController {

    private final InsightsService insightsService;

    @GetMapping("/{id}/insights")
    public ResponseEntity<InsightsResponseDto> getInsights(@PathVariable Long id) {
        return ResponseEntity.ok(insightsService.getInsights(id));
    }
}
