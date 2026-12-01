package com.nexustel.usage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.nexustel.usage", "com.nexustel.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.nexustel.common.client")
public class UsageApplication {
    public static void main(String[] args) {
        SpringApplication.run(UsageApplication.class, args);
    }
}
