package com.max.gymlog.service;

import com.max.gymlog.debug.RequestLogger;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RequestService {
    private final RequestLogger requestLogger;

    public UUID getRequestId(){
        return requestLogger.getRequestId();
    }
}
