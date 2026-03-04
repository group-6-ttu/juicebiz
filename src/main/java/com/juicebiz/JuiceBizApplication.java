package com.juicebiz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Entry point of the JuiceBiz application.
 * - @SpringBootApplication: Enables component scanning, auto-configuration, and property support.
 * - @EnableAsync: Allows methods annotated with @Async (e.g. in EmailService) to run in a
 *   background thread so the HTTP response returns immediately instead of waiting for email sends.
 */
@SpringBootApplication
@EnableAsync
public class JuiceBizApplication {

    public static void main(String[] args) {
        SpringApplication.run(JuiceBizApplication.class, args);
    }
}
