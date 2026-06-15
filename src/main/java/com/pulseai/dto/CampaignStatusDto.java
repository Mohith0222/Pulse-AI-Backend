package com.pulseai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampaignStatusDto {
    private Long campaignId;
    private String campaignStatus;
    private long queued;
    private long sent;
    private long delivered;
    private long opened;
    private long clicked;
    private long purchased;
    private long total;
}
