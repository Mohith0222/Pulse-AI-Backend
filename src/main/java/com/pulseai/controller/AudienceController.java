package com.pulseai.controller;

import com.pulseai.dto.AudienceFilterDto;
import com.pulseai.dto.AudienceResponseDto;
import com.pulseai.service.AudienceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/audience")
@RequiredArgsConstructor
public class AudienceController {

    private final AudienceService audienceService;

    @PostMapping("/ai")
    public ResponseEntity<AudienceResponseDto> buildFromGoal(@RequestBody Map<String, String> body) {
        String goal = body.get("goal");
        if (goal == null || goal.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(audienceService.buildAudienceFromGoal(goal));
    }

    @PostMapping("/filter")
    public ResponseEntity<AudienceResponseDto> buildFromFilter(@RequestBody AudienceFilterDto filters) {
        return ResponseEntity.ok(audienceService.buildAudienceFromFilters(filters));
    }
}
