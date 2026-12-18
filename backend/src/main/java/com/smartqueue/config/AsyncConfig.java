package com.smartqueue.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/** Enables @Async so e-mail sending never slows down or fails an API call. */
@Configuration
@EnableAsync
public class AsyncConfig {
}
