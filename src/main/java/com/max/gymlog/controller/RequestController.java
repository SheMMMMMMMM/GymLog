package com.max.gymlog.controller;

import com.max.gymlog.dto.request.RequestLoggerResponse;
import com.max.gymlog.service.RequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/debug/requests")
@RequiredArgsConstructor
public class RequestController {
    private final RequestService requestService;

    @GetMapping
    public RequestLoggerResponse getRequestId() {
        return new RequestLoggerResponse(requestService.getRequestId());
    }
}
