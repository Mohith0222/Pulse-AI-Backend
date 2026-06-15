package com.pulseai.controller;

import com.pulseai.dto.CampaignCreateDto;
import com.pulseai.dto.CampaignDto;
import com.pulseai.dto.CampaignStatusDto;
import com.pulseai.service.CampaignService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
@RequiredArgsConstructor
public class CampaignController {

    private final CampaignService campaignService;

    @PostMapping
    public ResponseEntity<CampaignDto> createCampaign(@RequestBody CampaignCreateDto request) {
        return ResponseEntity.ok(campaignService.createCampaign(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CampaignDto> updateCampaign(@PathVariable Long id, @RequestBody CampaignDto request) {
        return ResponseEntity.ok(campaignService.updateCampaign(id, request));
    }

    @GetMapping
    public ResponseEntity<List<CampaignDto>> getAllCampaigns() {
        return ResponseEntity.ok(campaignService.getAllCampaigns());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CampaignDto> getCampaign(@PathVariable Long id) {
        return ResponseEntity.ok(campaignService.getCampaign(id));
    }

    @PostMapping("/{id}/launch")
    public ResponseEntity<Void> launchCampaign(@PathVariable Long id) {
        campaignService.launchCampaign(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<CampaignStatusDto> getCampaignStatus(@PathVariable Long id) {
        return ResponseEntity.ok(campaignService.getCampaignStatus(id));
    }
}
