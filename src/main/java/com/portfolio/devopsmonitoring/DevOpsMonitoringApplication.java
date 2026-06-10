package com.portfolio.devopsmonitoring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class DevOpsMonitoringApplication {

    public static void main(String[] args) {
        SpringApplication.run(DevOpsMonitoringApplication.class, args);
    }
}
