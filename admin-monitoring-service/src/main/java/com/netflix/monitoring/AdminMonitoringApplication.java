package com.netflix.monitoring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class AdminMonitoringApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdminMonitoringApplication.class, args);
    }

}
