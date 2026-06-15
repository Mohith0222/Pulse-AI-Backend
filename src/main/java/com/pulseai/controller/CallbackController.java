package com.pulseai.controller;

import com.pulseai.dto.CallbackRequestDto;
import com.pulseai.service.CallbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/callback")
@RequiredArgsConstructor
public class CallbackController {

    private final CallbackService callbackService;

    @PostMapping
    public ResponseEntity<Void> handleCallback(@RequestBody CallbackRequestDto request) {
        callbackService.processCallback(request);
        return ResponseEntity.ok().build();
    }
}
