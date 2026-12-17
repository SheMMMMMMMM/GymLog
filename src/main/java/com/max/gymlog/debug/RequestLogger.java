package com.max.gymlog.debug;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;


import java.util.UUID;

@Component
@RequestScope
public class RequestLogger{
    private final UUID uuid = UUID.randomUUID();

    public UUID getRequestId(){
        return uuid;
    }
}
