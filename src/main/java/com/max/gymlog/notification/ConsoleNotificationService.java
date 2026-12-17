package com.max.gymlog.notification;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class ConsoleNotificationService implements NotificationService {
    @Override
    public void send(String message) {
        System.out.println("DEV: " + message);
    }
}
