package com.max.gymlog.config;


import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class GymLogConfigService {
    private final Environment environment;

    public GymLogConfigService(Environment environment) {
        this.environment = environment;
    }
    public void printSpringConfiguration(){
        System.out.println("GymLogConfigService");
        System.out.println(environment.getProperty("spring.application.name")); // просто отримання властивості в application.properties
        System.out.println(environment.getRequiredProperty("spring.application.name")); // різниця в тому що getRequiredProperty якшо не знайде властивість викине помилку IllegalStateException.
        // уявімо що name має бути обовязково в системі, і якшо його нема програма не запуститься
        System.out.println(Arrays.toString(environment.getActiveProfiles()));
        System.out.println(environment.getProperty("spring.profiles.active"));
    }


}
