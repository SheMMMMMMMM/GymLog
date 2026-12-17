package com.max.gymlog.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;
@AllArgsConstructor
@Getter
public class RequestLoggerResponse {
    private final UUID requestId;
}
