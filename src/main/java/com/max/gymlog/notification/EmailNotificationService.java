package com.max.gymlog.notification;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class EmailNotificationService implements NotificationService{
    @Override
    public void send(String message) {
        System.out.println("Prod: " + message);
    }
}
