package com.nexustel.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(
        basePackages = {"com.nexustel.gateway", "com.nexustel.common"},
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com\\.nexustel\\.common\\.client\\..*"),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com\\.nexustel\\.common\\.security\\..*"),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com\\.nexustel\\.common\\.ServiceAuthFilter"),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com\\.nexustel\\.common\\.RestExceptionHandler")
        }
)
public class GatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
