package com.smartqueue;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SmartQueueApplication {

    public static void main(String[] args) {
        // Token business dates and timestamps use one consistent timezone.
        String zone = System.getenv().getOrDefault("APP_TIMEZONE", "Asia/Kolkata");
        TimeZone.setDefault(TimeZone.getTimeZone(zone));
        SpringApplication.run(SmartQueueApplication.class, args);
    }
}
