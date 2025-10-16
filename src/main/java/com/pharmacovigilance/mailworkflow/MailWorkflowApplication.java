package com.pharmacovigilance.mailworkflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MailWorkflowApplication {

    public static void main(String[] args) {
        SpringApplication.run(MailWorkflowApplication.class, args);
    }
}

