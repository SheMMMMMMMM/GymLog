package com.max.gymlog.notification;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("default")
public class DefaultNotificationService implements NotificationService {
    @Override
    public void send(String message) {
        System.out.println("Default: " + message);
    }
}
