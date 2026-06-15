package com.pulseai.service;

import com.pulseai.dto.CallbackRequestDto;
import com.pulseai.model.Communication;
import com.pulseai.model.Event;
import com.pulseai.repository.CommunicationRepository;
import com.pulseai.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class CallbackService {

    private final CommunicationRepository communicationRepository;
    private final EventRepository eventRepository;

    @Transactional
    public void processCallback(CallbackRequestDto request) {
        log.info("Processing callback: communicationId={}, eventType={}", 
                request.getCommunicationId(), request.getEventType());

        Communication communication = communicationRepository.findById(request.getCommunicationId()).orElse(null);
        if (communication == null) {
            log.warn("Communication not found for ID {}", request.getCommunicationId());
            return;
        }

        String eventType = request.getEventType();
        // Update communication status
        communication.setStatus(eventType);
        if ("SENT".equals(eventType) && communication.getSentAt() == null) {
            communication.setSentAt(LocalDateTime.now());
        }
        communicationRepository.save(communication);

        // Map status to Event types
        String mappedType = null;
        if ("OPENED".equals(eventType)) {
            mappedType = "OPEN";
        } else if ("CLICKED".equals(eventType)) {
            mappedType = "CLICK";
        } else if ("PURCHASED".equals(eventType)) {
            mappedType = "PURCHASE";
        }

        if (mappedType != null) {
            boolean exists = eventRepository.existsByCommunicationIdAndType(communication.getId(), mappedType);
            if (!exists) {
                Event event = Event.builder()
                        .communication(communication)
                        .type(mappedType)
                        .timestamp(LocalDateTime.now())
                        .build();
                eventRepository.save(event);
                log.info("Saved Event {} for communication {}", mappedType, communication.getId());
            }
        }
    }
}
