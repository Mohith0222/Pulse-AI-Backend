package com.pulseai.service;

import com.pulseai.model.Campaign;
import com.pulseai.model.Communication;
import com.pulseai.repository.CampaignRepository;
import com.pulseai.repository.CommunicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Delegates campaign dispatching to the external pulseai-channel-service.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ChannelService {

    private final CampaignRepository campaignRepository;
    private final CommunicationRepository communicationRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Async("channelExecutor")
    public void executeCampaign(Long campaignId) {
        log.info("Channel service starting external execution for campaign {}", campaignId);
        try {
            Campaign campaign = campaignRepository.findById(campaignId).orElse(null);
            if (campaign == null) {
                log.error("Campaign {} not found", campaignId);
                return;
            }

            List<Communication> comms = communicationRepository.findByCampaignIdAndStatus(campaignId, "QUEUED");
            log.info("Found {} queued communications to dispatch to channel service", comms.size());

            for (Communication comm : comms) {
                Map<String, Object> payload = new HashMap<>();
                payload.put("communicationId", comm.getId());
                payload.put("customerId", comm.getCustomer().getId());
                payload.put("message", campaign.getMessage());
                payload.put("channel", campaign.getChannel());

                try {
                    restTemplate.postForEntity("http://localhost:8081/channel/send", payload, Void.class);
                } catch (Exception e) {
                    log.error("Failed to forward communication {} to channel service: {}", comm.getId(), e.getMessage());
                }
            }

            // Sleep for 25 seconds to let the external channel service finish its simulation lifecycle
            Thread.sleep(25000);

            // Mark campaign COMPLETED
            campaign = campaignRepository.findById(campaignId).orElse(null);
            if (campaign != null) {
                campaign.setStatus("COMPLETED");
                campaignRepository.save(campaign);
            }
            log.info("Campaign {} marked as COMPLETED", campaignId);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Channel service execution interrupted for campaign {}", campaignId);
        } catch (Exception e) {
            log.error("Channel service error for campaign {}: {}", campaignId, e.getMessage());
        }
    }
}
